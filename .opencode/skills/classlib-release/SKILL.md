---
name: Classlib Release
description: Publish a JNode classlib release and validate it - publish via the repo's scripts/release.sh (RELEASE.md), update the jnode_ai pin, validate the download path, boot test the CD in VirtualBox and follow CI. Use when asked to release or publish the classlib (classlib_ai repo).
license: MIT
---

## What this is

Publishes the JNode class library (`classlib_ai`) as a GitHub release and
validates it end to end with the sibling JNode checkout (`jnode_ai`):

```
classlib_ai: scripts/release.sh  (per RELEASE.md: build, pack verification, tag, release)
jnode_ai:    pin -> build downloads the release -> check-plugins -> boot CD -> VBox boot test -> push -> CI
```

The classlib-side publish is owned by the repo's existing tooling -
`RELEASE.md` and `scripts/release.sh` plus the tag-triggered
`release.yml` workflow - documented in `RELEASE.md`. This skill does NOT
re-implement that; it delegates to it and adds the downstream half
(jnode_ai pin, validation, boot test, CI follow-up) that RELEASE.md does
not cover.

All commands assume the `classlib_ai` repo root as the working directory
and the sibling layout from `classlib_ai/AGENTS.md` (`<parent>/classlib_ai`
with `<parent>/jnode_ai` next to it). `gh` must be authenticated against
github.com (repos `LSantha/classlib_ai` and `LSantha/jnode_ai`).

## Ground rules

- Never release a dirty or unpushed tree: `scripts/release.sh` checks
  for a clean tree but NOT that HEAD is pushed - do that here (Step 1).
- Commit and push only when the user explicitly asks.
- The `Assisted-by:` trailer on commits carries the **actual model id of
  the acting assistant** (e.g. `Assisted-by: openrouter/z-ai/glm-5.3:free`),
  never a hard-coded model name.
- Never force-push master.

## Step 1 - sanity in classlib_ai

```
sh build.sh classlib                      # must be BUILD SUCCESSFUL
git status --short                        # must be empty
git rev-parse HEAD origin/master          # must be equal
```

If the change touches compared areas, `sh build.sh oj8-compare` should
stay green for them.

## Step 2 - publish with scripts/release.sh

Write the curated release notes FIRST (the agentic path; the user wants
richer notes every time). Draft them into a file, e.g.
`/tmp/opencode/release-notes.md`:

```
Main theme (one line, if there is one - skip if there isn't)

Important changes:
- <the important points of the release: behavior changes, new APIs,
  fixes users will notice - not a mechanical dump of every commit>
```

Then dry-run and publish, passing the notes file:

```
./scripts/release.sh --dry-run --notes-file /tmp/opencode/release-notes.md
./scripts/release.sh --notes-file /tmp/opencode/release-notes.md
```

The script:
- computes the tag (auto = next `classlib-YYYY.MM.DD_NN` from the remote
  tags; or pass an explicit tag before `--notes-file`)
- builds `classlib-pack` + `classlib-src-bz` (passing
  `-Djava.runtime.version=1.6` to satisfy the legacy ant check on
  modern JDKs; unnecessary on JDK 8-11)
- **verifies the pack200 artifact against the freshly built jar** by
  entry names/counts (the sibling downloads the pack, so a stale pack
  must not ship)
- writes the `.md5` sidecars (bare hex digest, one per artifact)
- composes the body: the notes file (or, without one, a minimal default:
  the changelog of commit subjects since the previous classlib tag),
  with the md5 lines appended
- creates and pushes an **annotated tag**, then creates the GitHub
  release with the four assets (two artifacts + two md5 sidecars)

Notes:
- Without `--notes-file` the body is the default changelog - use that
  only when the user wants an unattended/scripted release. The curated
  path above is the norm for agent-driven releases.
- The pushed tag triggers the `release.yml` workflow; it skips
  publishing when a release for the tag already exists, so the
  local-first publish stays authoritative (observed: run 51996926336
  finished green in 25s on the skip path). The CI fallback also
  generates the default changelog body, so tag-only publishes are no
  longer empty.
- Manual `gh release create` is the fallback only if release.sh cannot
  be used; then mind the gotchas: `--target` must be the FULL commit
  SHA (a short SHA fails with `HTTP 422: Release.target_commitish is
  invalid`), and pass the notes body via `--notes-file`.

Precedents: `classlib-2026.12.25_01`, `classlib-2026.12.26_01`.

## Step 3 - pin the release in jnode_ai

`../jnode_ai/all/lib/classlib.properties`:

```
classlib.url=https://github.com/LSantha/classlib_ai/releases/download/<tag>
classlib.md5=<classlib.pack.gz md5>
classlib-src.md5=<classlib-src.jar.bz2 md5>
```

## Step 4 - validate locally with jnode (download path)

The jnode build downloads the classlib whenever `classlib.properties` is
newer than `all/lib/classlib.pack.gz`, then verifies both md5s and runs
`unpack200`. Updating the pin is enough to trigger it. The gitignored
`jnode.properties` must NOT set `jnode.local.classlib` for this: with
that flag set the build never downloads, and if the local jars are
older than the pin it fails with "classlib is out of date, run copy or
quickdeploy in classlib project" (that mode is for iterating with
`quick-deploy` while developing the classlib).

```
cd ../jnode_ai
sh build.sh assemble-plugins check-plugins
```

Expected: `Plugin dependency check: <N> issue(s), <N> known from the
baseline, 0 new` (13 as of 2026.12.26) and `BUILD SUCCESSFUL`. The log
must show `[get]` lines fetching both artifacts from the release URL. A
checksum failure deletes `classlib.pack.gz` and fails the build -
recheck the md5s, do not retry as-is.

Notes:
- The unpacked `classlib.jar` is a few hundred KB smaller than the
  ant-built jar (pack200 normalization) - expected.
- If the release changed classes that plugins export, the matching
  descriptor updates belong in the same jnode_ai change set (see the
  2026.12.26_01 precedent: the Metro 2.3 export closure in
  `org.classpath.ext.xml.ws{,.tools}.xml`).

## Step 5 - boot test the built CD

Still in the jnode_ai root:

```
sh build.sh cd-x86-lite
```

Boot the persistent validation VM with the jnode-vbox / jnode-serial
skills (they live in `../jnode_ai/.opencode/skills/`, run from the
jnode_ai root). The validation VM is `JNode-Phase1` (instance `p1`,
1024 MB, IDE CD = `all/build/cdroms/jnode-x86-lite.iso`) - keep it
around and reuse it: the next `sh build.sh cd-x86-lite` overwrites the
ISO it has attached, so a `start` boots the freshly built CD.

```
python3 .opencode/skills/jnode-vbox/scripts/jnode_vbox.py start \
  --name JNode-Phase1 --instance p1 --wait-ready 300
python3 .opencode/skills/jnode-serial/scripts/serial_cmd.py \
  --instance p1 --wait 120 'ls /' 'memory'
```

(If the VM is missing, recreate it exactly once:
`jnode_vbox.py config --name JNode-Phase1 --instance p1
--iso all/build/cdroms/jnode-x86-lite.iso --memory 1024`.)

Acceptance: shell answers, `ls /` lists `devices jifs jnode`, and
`/tmp/jnode/p1/boot.log` has no `LinkageError` / `NoClassDefFoundError`
/ plugin load failures (the only acceptable hits are ones caused by
your own test commands after boot).

Stop the VM after the check with `jnode_vbox.py stop --name
JNode-Phase1 --instance p1` - but do NOT delete it; never touch the
user's other long-lived VMs (e.g. `JNode-Nano`).

## Step 6 - commit, push, follow CI

Group the jnode_ai changes logically (the pin update and any descriptor
closure travel together). Push, then follow the GitHub Actions run:

```
git push origin master
gh run list --limit 1
gh run watch <run-id> --exit-status --interval 120
```

Job matrix: `build`, `boot32`, `boot32-L2`, `boot64`, `test`, `mauve32`,
plus a PR-only `heal` job (agent-driven CI healing of the maintainer's
failing PRs - it never runs for master pushes, so it shows up as
skipped here).

Known flaky jobs (state after the 2026.12.27 CI fixes):
- `boot32`: the L1A boot oom-livelocked at 1024MB at shutdown (run
  52020873021: the serial-agent input pump queueing bytes against a
  full heap; its earlier flake was an OOM in the JIT compile phase,
  run 51835334554). Fixed in jnode_ai (37e463be4e): a 2048MB guest
  plus the panic fast-fail.
- `boot32-L2`: the L2 boot oom-livelocked at 2048MB, both while
  L2-compiling and at shutdown (reproduced locally with TCG and the
  exact CI flags: 2048MB still livelocked after 40min, 3072MB completed
  in ~12min). Fixed in jnode_ai (dba3c28e6c): a 3072MB guest plus the
  panic fast-fail. Memory alone was not enough: on a slow CI runner the
  3072MB boot still livelocked at shutdown (run 52026331955, stuck after
  "stop jifs"), which motivated the serial input pump queue bound +
  pump stop-on-close (8796992cfd) that removes the livelock's growth
  term.
- One residual `boot32-L2` flake: a GC mark race (`GCMarkError: NPE`,
  a null-TIB object visited while marking thread roots) can hit the
  oom-GC at shutdown on a heap-edge boot (seen once, run 52072700931;
  the re-run of the same commit passed). The fast-fail makes such an
  attempt cost minutes and the boot log carries the signature - re-run
  the job before investigating.
