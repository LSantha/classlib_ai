#!/bin/sh
set -eu

# Local release helper: create tag, build artifacts, and publish a GitHub Release with artifacts.
# Usage: ./scripts/release.sh [<tag>|auto] [--dry-run] [--notes-file <file>]
# If no tag is provided or 'auto' is given, the script will create a date-based tag of the form
#   YYYY.MM.DD.N
# where N is a sequence number starting at 1 for each date.
#
# Release notes: with --notes-file the given file is the body (curated
# notes; the md5 lines are appended automatically). Without it the body
# is a minimal default: "Release <tag>" plus the changelog of commit
# subjects since the previous classlib-* tag, plus the md5 lines.

# Parse arguments: optional tag (or 'auto'), optional --dry-run, optional
# --notes-file <file> (curated release notes; md5 lines are appended).
TAG=""
DRY_RUN=false
NOTES_FILE=""
while [ "$#" -gt 0 ]; do
  case "$1" in
    --dry-run) DRY_RUN=true ;;
    --notes-file)
      if [ "$#" -lt 2 ]; then
        echo "error: --notes-file requires an argument" >&2
        exit 1
      fi
      NOTES_FILE="$2"
      shift
      ;;
    --notes-file=*) NOTES_FILE="${1#--notes-file=}" ;;
    auto) TAG="" ;;  # auto tag
    *) TAG="$1" ;;
  esac
  shift
done

# A curated notes file replaces the default changelog; validate early.
if [ -n "$NOTES_FILE" ] && [ ! -f "$NOTES_FILE" ]; then
  echo "Notes file '$NOTES_FILE' does not exist." >&2
  exit 1
fi

# If tag is empty or 'auto', compute date-based tag in the form
#   classlib-YYYY.MM.DD_NN  (NN is zero-padded two-digit sequence)
if [ -z "$TAG" ] || [ "$TAG" = "auto" ]; then
  DATE_PREFIX=$(date +%Y.%m.%d)
  prefix="classlib-${DATE_PREFIX}_"
  # fetch tags from origin to ensure we consider remote tags
  git fetch --tags origin >/dev/null 2>&1 || true
  max=0
  # list matching tags (remote, via ls-remote) and compute numeric suffix max
  # (use remote tags so a fresh clone with no local tags cannot collide)
  for t in $(git ls-remote --tags origin 2>/dev/null | sed 's|.*refs/tags/||' | grep "^${prefix}"); do
    # extract numeric suffix after last underscore
    n=$(echo "$t" | awk -F'_' '{print $NF}' | sed 's/^0*//')
    [ -z "$n" ] && n=0
    case "$n" in
      ''|*[!0-9]*) ;;
      *)
        if [ "$n" -gt "$max" ] 2>/dev/null; then
          max=$n
        fi
        ;;
    esac
  done
  next=$((max + 1))
  seq=$(printf "%02d" "$next")
  TAG="${prefix}${seq}"
fi

if [ "$DRY_RUN" = true ]; then
  echo "Release helper: tag=$TAG (auto) dry_run=$DRY_RUN"
else
  echo "Release helper: tag=$TAG dry_run=$DRY_RUN"
fi

command -v gh >/dev/null 2>&1 || { echo "gh (GitHub CLI) is required. Install: https://cli.github.com/"; exit 1; }
command -v git >/dev/null 2>&1 || { echo "git required"; exit 1; }

# Detect repository from git remote (supports both SSH and HTTPS URLs)
REPO_REMOTE=""
GH_REPO_FLAG=""
for remote in origin upstream; do
  remote_url=$(git remote get-url "$remote" 2>/dev/null) || continue
  # Strip .git suffix and extract owner/repo from SSH (git@github.com:owner/repo.git) or HTTPS (https://github.com/owner/repo.git) URLs
  case "$remote_url" in
    git@github.com:*)
      repo_path=$(echo "$remote_url" | sed 's|git@github.com:||' | sed 's|\.git$||')
      ;;
    https://github.com/*)
      repo_path=$(echo "$remote_url" | sed 's|https://github.com/||' | sed 's|\.git$||')
      ;;
    http://github.com/*)
      repo_path=$(echo "$remote_url" | sed 's|http://github.com/||' | sed 's|\.git$||')
      ;;
    *) continue ;;
  esac
  # Validate format (owner/repo)
  if echo "$repo_path" | grep -qE '^[a-zA-Z0-9_-]+/[a-zA-Z0-9_.-]+$'; then
    REPO_REMOTE="$repo_path"
    GH_REPO_FLAG="-R $REPO_REMOTE"
    echo "Detected repository: $REPO_REMOTE"
    break
  fi
done

if [ -z "$REPO_REMOTE" ]; then
  echo "Warning: Could not detect repository from git remote; gh will use default or require -R flag"
fi

# ensure clean working tree
if [ -n "$(git status --porcelain)" ]; then
  echo "Working tree not clean. Commit or stash changes first.";
  git status --porcelain
  exit 1
fi

# ensure on an expected branch
BRANCH=$(git rev-parse --abbrev-ref HEAD)
echo "On branch $BRANCH"

if [ "$DRY_RUN" = true ]; then
  echo "DRY RUN: would create tag $TAG and push it"
fi

# Build artifacts using the existing build script. The Ant build expects java.runtime.version contains 1.6;
# we pass -Djava.runtime.version=1.6 to avoid failing on modern JDKs.
# NOTE: the tag is only created after a successful build so a failed build
# cannot leave a pushed tag with no release.
echo "Building artifacts (Ant targets: classlib-pack, classlib-src-bz)"
if [ "$DRY_RUN" = true ]; then
  echo "DRY RUN: ./build.sh -Djava.runtime.version=1.6 classlib-pack classlib-src-bz"
else
  echo "WARNING: bypassing the java.runtime.version=1.6 check (legacy Ant requirement)" >&2
  ./build.sh -Djava.runtime.version=1.6 classlib-pack classlib-src-bz
fi

ART_DIR="all/build"
# Only upload the actual build artifacts to GitHub Releases. FTP metadata (`ftp.properties`) is
# internal to the legacy FTP deployment and should not be attached to GH releases.
ARTS="${ART_DIR}/classlib.pack.gz ${ART_DIR}/classlib-src.jar.bz2"

# Verify the pack200 artifact matches the freshly built jar: the sibling
# (jnode_ai) downloads and unpacks classlib.pack.gz, so a stale or
# mismatched pack would boot with a classlib that does not match the jar.
# Note: pack200 is lossy on zip metadata (recompresses), so compare the
# class entry names + counts, not byte-level md5.
echo "Verifying classlib.pack.gz against classlib.jar"
PACK_OK=true
if [ "$DRY_RUN" = true ]; then
  echo "DRY RUN: would verify pack200 artifact vs classlib.jar"
elif [ ! -f "${ART_DIR}/classlib.pack.gz" ] || [ ! -f "${ART_DIR}/classlib.jar" ]; then
  echo "ERROR: classlib.pack.gz or classlib.jar missing; aborting release" >&2
  PACK_OK=false
elif command -v unpack200 >/dev/null 2>&1; then
  rm -rf /tmp/classlib-pack-verify && mkdir -p /tmp/classlib-pack-verify
  unpack200 "${ART_DIR}/classlib.pack.gz" /tmp/classlib-pack-verify/classlib.jar
  # compare entry names + counts
  unzip -l "${ART_DIR}/classlib.jar" | awk '{print $4}' | grep -v '^$' | sort > /tmp/cb-jar-entries.txt
  unzip -l /tmp/classlib-pack-verify/classlib.jar | awk '{print $4}' | grep -v '^$' | sort > /tmp/cb-pack-entries.txt
  JAR_N=$(wc -l < /tmp/cb-jar-entries.txt); PACK_N=$(wc -l < /tmp/cb-pack-entries.txt)
  if [ "$JAR_N" = "$PACK_N" ] && diff -q /tmp/cb-jar-entries.txt /tmp/cb-pack-entries.txt >/dev/null; then
    echo " - OK: unpacked pack matches classlib.jar ($JAR_N entries)"
    rm -rf /tmp/classlib-pack-verify /tmp/cb-jar-entries.txt /tmp/cb-pack-entries.txt
  else
    echo "ERROR: unpacked pack ($PACK_N entries) != classlib.jar ($JAR_N entries) or names differ" >&2
    PACK_OK=false
  fi
else
  echo " - warning: unpack200 not available; skipping pack-vs-jar verification" >&2
fi
if [ "$PACK_OK" = false ]; then
  echo "Release aborted: artifact verification failed" >&2
  exit 1
fi

# Generate MD5 checksum files for artifacts so GH releases can include integrity data.
echo "Generating MD5 checksums (if md5sum available)"
for f in ${ARTS}; do
  if [ -f "$f" ]; then
    if command -v md5sum >/dev/null 2>&1; then
      md5sum "$f" | awk '{print $1}' > "${f}.md5"
      echo " - generated ${f}.md5"
    elif command -v md5 >/dev/null 2>&1; then
      md5 -q "$f" > "${f}.md5"
      echo " - generated ${f}.md5"
    else
      echo " - warning: no md5 tool found; skipping checksum for $f" >&2
    fi
  fi
done

echo "Preparing to publish release $TAG with assets:"
for f in ${ARTS}; do
  [ -f "$f" ] && echo " - $f" || echo " - MISSING: $f"
  [ -f "${f}.md5" ] && echo " - ${f}.md5" || true
done

# Compose the release notes body: the curated --notes-file when given,
# else the default changelog (commit subjects since the previous
# classlib-* tag reachable from HEAD). The md5 lines are always
# appended; in dry-run they are placeholders because no build ran.
NOTES_FULL=$(mktemp)
trap 'rm -f "$NOTES_FULL"' EXIT
git fetch --tags origin >/dev/null 2>&1 || true
PREV_TAG=$(git describe --tags --match 'classlib-*' --abbrev=0 2>/dev/null || true)
{
  echo "Release $TAG"
  echo
  if [ -n "$NOTES_FILE" ]; then
    cat "$NOTES_FILE"
    echo
  elif [ -n "$PREV_TAG" ]; then
    if [ -n "$(git log --format=%s "$PREV_TAG"..HEAD 2>/dev/null)" ]; then
      echo "Changes since $PREV_TAG:"
      echo
      git log --format=' - %s' "$PREV_TAG"..HEAD
      echo
    else
      echo "No new commits since $PREV_TAG."
      echo
    fi
  fi
  if [ "$DRY_RUN" = true ]; then
    echo "md5 classlib.pack.gz: (appended from the sidecar asset)"
    echo "md5 classlib-src.jar.bz2: (appended from the sidecar asset)"
  else
    echo "md5 classlib.pack.gz: $(cat ${ART_DIR}/classlib.pack.gz.md5)"
    echo "md5 classlib-src.jar.bz2: $(cat ${ART_DIR}/classlib-src.jar.bz2.md5)"
  fi
} > "$NOTES_FULL"

if [ "$DRY_RUN" = true ]; then
  echo ""
  echo "DRY RUN: would create tag $TAG, push it, and create the release with:"
  echo "  gh release create $GH_REPO_FLAG $TAG --title $TAG --notes-file <notes> ${ARTS} + .md5 sidecars"
  echo ""
  echo "--- release notes that would be published ---"
  cat "$NOTES_FULL"
  echo "--- end of notes ---"
  exit 0
fi

# Create and push the annotated tag only now that the build and
# verification succeeded.
echo "Creating annotated tag $TAG"
git tag -a "$TAG" -m "Release $TAG"
git push origin "$TAG"

echo "Creating GitHub release and uploading assets"
# Create release and upload artifacts (gh will fail if an asset file does not exist; we upload only existing files)
UPLOAD_ARGS=""
for f in ${ARTS}; do
  if [ -f "$f" ]; then
    UPLOAD_ARGS="$UPLOAD_ARGS $f"
  fi
  if [ -f "${f}.md5" ]; then
    UPLOAD_ARGS="$UPLOAD_ARGS ${f}.md5"
  fi
done

if [ -z "$UPLOAD_ARGS" ]; then
  echo "No artifacts found to upload; aborting release creation.";
  exit 1
fi

gh release create $GH_REPO_FLAG "$TAG" --title "$TAG" --notes-file "$NOTES_FULL" $UPLOAD_ARGS

echo "Release $TAG published."
