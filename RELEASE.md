Release guide — GitHub Releases for classlib_ai
===============================================

This document is a practical, self-contained guide for creating releases for `classlib_ai` using the repository's GitHub-based release workflow. It explains how to perform a release locally and via CI, what artifacts are produced, and how integrity information is published.

Scope
-----
- The GitHub release flow builds the same artifacts the existing Ant build produces and publishes them as GitHub Release assets.
- The legacy FTP upload (Ant `upload`/`deploy`) remains available for now; FTP metadata (`ftp.properties`) is intentionally not attached to GitHub Releases. This keeps the two publishing channels separate while we migrate.
- This document covers the classlib_ai-side publish only. The downstream half - pinning the release in the sibling jnode checkout (`jnode_ai/all/lib/classlib.properties`), validating the download path, boot-testing the built CD and following the jnode CI - is covered by the `classlib-release` skill (`.opencode/skills/classlib-release/SKILL.md`).

Tag format used by the release script
------------------------------------
- The release script auto-generates tags using the format:
  classlib-YYYY.MM.DD_NN
  - example: `classlib-2026.04.11_01`
  - NN is a zero-padded two-digit sequence starting at 01 for each date.
- You can also pass an explicit tag to the script if you prefer a custom tag.

Prerequisites
-------------
- Git and the GitHub CLI (`gh`) installed and authenticated (run `gh auth status`).
- A clean working tree (no uncommitted changes) — the script enforces this.
- If you run CI releases, the workflow uses `${{ secrets.GITHUB_TOKEN }}` so no extra secrets are needed for publishing GitHub Releases. (FTP uploads require separate secrets and are not enabled by default.)

Local release (recommended workflow)
-----------------------------------
1. Make sure your working tree is clean and you are on the branch you want to release (e.g. `master`).
2. Run a dry-run to preview actions (no tag created, no build, no upload):

```bash
./scripts/release.sh --dry-run
```

3. If the dry-run looks good, create a real release (auto-generated tag):

```bash
./scripts/release.sh
```

Or provide an explicit tag:

```bash
./scripts/release.sh classlib-2026.04.11_01
```

What the script does
- Computes a tag (auto or uses the given tag).
- Builds artifacts via the project's Ant build (`./build.sh` with -Djava.runtime.version=1.6 to satisfy the legacy check).
- Verifies the pack200 artifact against the freshly built jar (entry names/counts), so a stale pack cannot ship.
- Generates per-artifact MD5 checksum files (e.g. `classlib.pack.gz.md5`).
- Composes the release notes body (see "Release notes" below).
- Creates an annotated tag and pushes it to `origin` only after the build and verification succeeded (not on `--dry-run`), then creates the GitHub Release locally with the artifacts and the checksum files. The CI workflow includes a pre-check and will skip publishing if a release for the pushed tag already exists; this prevents duplicate releases when you run the local script.

CI-based release
-----------------
- The repository includes a GitHub Actions workflow that runs on tag push. It builds the artifacts and publishes a GitHub Release with the artifacts and their `.md5` checksum files.
- The workflow is triggered on tags matching `classlib-*`.
- The workflow is triggered on tags matching `classlib-*`.
- The workflow first checks whether a GitHub Release already exists for the tag; if it does, the job will skip building and publishing. This allows local release creation (script) to be the authoritative publish step when desired.

Artifacts and integrity data
----------------------------
- Artifacts produced by the build:
  - `all/build/classlib.pack.gz`
  - `all/build/classlib-src.jar.bz2`
- The release process also produces companion checksum files uploaded to the GH Release:
  - `all/build/classlib.pack.gz.md5` (contains the hex MD5 digest)
  - `all/build/classlib-src.jar.bz2.md5`
- FTP metadata (`ftp.properties`) is produced by the Ant `upload` target and remains part of the FTP workflow only; it is not attached to GitHub Releases.

Release notes
-------------
Every release gets a non-empty notes body; the md5 lines are always
appended at the end.
- Default (no options): `Release <tag>` plus an automatically generated
  changelog - the commit subjects since the previous `classlib-*` tag
  reachable from HEAD - plus the md5 lines.
- `--notes-file <file>` (or `--notes-file=<file>`): the given file is
  the body (curated notes - e.g. a main theme line plus the important
  changes of the release); the md5 lines are appended automatically.
  This replaces the default changelog.
- `--dry-run` prints the notes that would be published.
- The CI fallback (`release.yml`) generates the same default changelog
  body, so tag-only publishes are no longer empty.
- Editing after the fact: `gh release edit <tag> --notes-file <file>`.
- Releases before 2026.12.26 vary: `2026.12.24_*` (CI-published) have
  empty bodies, `2026.12.25_01` has the old fixed one-liner.

Dry-run details and network behavior
------------------------------------
- `--dry-run` prints the computed tag and the commands the script would run but does not create or push the tag, does not run the full build, and does not create the GH Release.
- When computing an auto tag the script performs `git fetch --tags origin` to inspect remote tags and choose the next sequence number — so dry-run may perform a network fetch when using auto mode. If you need a fully offline preview, call the script with an explicit tag.

Security and notes
------------------
- The script and CI use MD5 for parity with the existing FTP-based flow. MD5 is suitable for simple integrity checks but is not collision-resistant; consider SHA-256 if you want stronger guarantees (this requires updating jnode consumers).
- FTP credentials (if you enable FTP upload) must be stored in environment or GitHub Secrets — do not commit them into the repository.

Troubleshooting
---------------
- "Working tree not clean" — commit or stash changes before running the script.
- Tag push fails because tag already exists remotely — this can happen if someone else pushed a tag concurrently. Re-run the script (it will compute the next sequence) or provide an explicit tag.
- Tag push fails because tag already exists remotely — this can happen if someone else pushed a tag concurrently. Re-run the script (it will compute the next sequence) or provide an explicit tag.
- CI skipped publishing because a release already exists for the pushed tag — this is expected behavior when the release was created locally before the tag push (the workflow checks for existing releases and avoids duplicate publishes).
- CI didn't run for my tag — ensure your tag matches `classlib-*` or update the workflow triggers if you prefer a different pattern.

Extending or changing the workflow
---------------------------------
- To add signature files or alternative checksum algorithms (SHA-256), update `scripts/release.sh` and the workflow accordingly. (Changelog generation is built in; see "Release notes".)
- To re-enable FTP uploads from the GH workflow (not recommended by default), add a step that creates a `jnode.properties` file from repository secrets and runs the Ant `deploy` target. Be cautious: the Ant upload deletes old directories on the remote FTP server and needs correct credentials.

Questions / next steps
---------------------
  - add an optional `--ftp` flag to the release script to run the Ant `deploy` target (opt-in),
  - switch to SHA-256 checksums for the GH Release assets,
  - or add a retry-on-push loop to handle tag collisions automatically.

Changelog generation in the release notes is implemented (see
"Release notes"); a curated theme/summary remains a `--notes-file`
input, not auto-detected.
