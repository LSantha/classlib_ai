# Agent Instructions for JNode Classlib

## Project Context

This repo builds the JNode **class library** (`classlib.jar`): the `java.*`/`javax.*`
runtime the JNode OS runs on. It is the library half of a two-repo split:

| Repo | Role | Rule |
|------|------|------|
| `classlib_ai` (here) | Full upstream imports (OpenJDK 7, GNU Classpath, IcedTea) compiled as-is into one monolithic `classlib.jar`, plus tiny JNode-owned additions | Upstream trees stay pristine; every intentional divergence is tagged (see Sync Philosophy) |
| `jnode_ai` (sibling OS checkout, `../jnode_ai`) | Kernel, drivers, plugins, and the **overlay trees** (`core/src/openjdk/vm`, `core/src/classpath/vm`) whose classes shadow `classlib.jar` at boot/plugin load | Houses plugin descriptors that re-export `classlib.jar` packages |

Philosophy: the classlib never forks upstream files silently. Divergence is either
mechanical (build-time annotation injection via `all/conf/openjdk-annotations.properties`)
or marked in-source so the compare reports file it correctly.

## Workspace Layout

The build expects this sibling layout under one parent dir (all local-only):

```
<parent>/classlib_ai   this repo
<parent>/jnode_ai      OS checkout (a plain clone; wired via jnode.properties)
<parent>/openjdk7      upstream OpenJDK 7 sources (THE compare base, never built here)
<parent>/openjdk8      upstream OpenJDK 8 peer (tag jdk8-b132; compare base for core/src/openjdk8)
<parent>/openjdk       upstream OpenJDK 6 sources (legacy baseline, compare only)
<parent>/classpath     upstream GNU Classpath sources (compare only)
```

- `jnode.properties` is **gitignored, local-only**. It must set
  `main.jnode.dir=${root.dir}/../jnode_ai` (deploy target),
  `main.openjdk7.dir=${root.dir}/../openjdk7` (**the live compare target**),
  `main.openjdk8.dir=${root.dir}/../openjdk8` (the JDK 8 (jdk8-b132) compare target),
  `main.openjdk.dir=${root.dir}/../openjdk` (legacy 6 baseline) and
  `main.classpath.dir=${root.dir}/../classpath` (compare target).
- Upstream versions and provenance are recorded in
  `<parent>/openjdk7/JNODE_UPSTREAM.txt` (b147 = JDK 7 GA, 28 Jul 2011, from
  `github.com/openjdk/jdk7` tag `jdk7-b147` — the base the tree was lifted to),
  `<parent>/openjdk/JNODE_UPSTREAM.txt` (b27 bundle, 26 Oct 2012 — the base of
  the *old* 6-era integration, kept only as that baseline),
  `<parent>/openjdk8/JNODE_UPSTREAM.txt` (jdk8-b132, JDK 8 GA — the peer for
  the OpenJDK 8 subset published under `core/src/openjdk`, e.g.
  java.lang.invoke/ASM; 8u tip is intentionally not used: it raises the source
  level past 1.7) and
  `<parent>/classpath/JNODE_UPSTREAM.txt` (0.99, Mar 2012; authoritative markers
  are its own `NEWS`/`configure.ac`).
  Live OpenJDK 7 history is at `github.com/openjdk/jdk7`; Classpath is dormant
  since Mar 2016 (112 post-0.99 commits: warnings + API stubs, 3 real fixes).

## Key Directories

| Path | Purpose |
|------|---------|
| `core/src/openjdk/` | Full OpenJDK 7 snapshot at the per-root layout (`java`, `javax`, `com`, `sun`, `org`, `jdk`, `jaxws`, `langtools`, `svm`, `tools`, ~13.2k files) with selective OpenJDK 8 imports under the same roots. `svm/` holds the imported OpenJDK platform/VM sources (old solaris/tools copies and a few JNode replacements) and is included in the oj7/oj8 compares. No overlay dir exists here by design |
| `core/src/openjdk9/` | Early OpenJDK 9 GA (jdk-9+181) imports in the same source-root layout (`java/`, `jdk/`, `sun/`): `java.util.zip`, JSSE/TLS, Marlin plus `jdk.internal.HotSpotIntrinsicCandidate`; see its `AGENTS.md` |
| `core/src/classpath/{gnu,java,javax,tools}` | GNU Classpath subset (legacy gap-fillers; most has been replaced by OpenJDK 8) |
| `core/src/classlib/` | JNode-owned only: `org.jnode.annotation.*`, `org.jnode.java.*`, `java/lang/ProcessImpl.java`, plus JNode runtime/support shims (e.g. the JDWP protocol runtime support in `org.jnode.jdwp.protocol`) |
| `core/src/tools/` | JNode-owned build-time generator sources kept out of the upstream `openjdk/` tree. Currently `jdwpgen-server/` (the `build.tools.jdwpgen.ServerMain` server-side JDWP glue generator, compiled alongside the upstream jdwpgen) |
| `builder/src/builder/.../taskdefs/classpath/` | Build tooling incl. `CompareTask.java` |
| `all/conf/` | `openjdk-annotations.properties`, `oj7-compare-excludes.txt` (live) + `oj-compare-excludes.txt` (legacy 6 baseline), plugin lists |
| `all/build.xml`, `core/build.xml` | Master + core build files |

## Build System

- **Command**: `sh build.sh <target>` from root. **Java 1.7** (or 1.8) required —
  the compile settings are `java.source`/`java.target` = 1.7 in `all/build.xml`.
- **Main targets**: `classlib`, `classlib-src`, `copy`, `quick-deploy`
  (= `classlib` + `classlib-src` + `copy`), `clean`, `oj7-compare`, `oj-compare`
  (legacy 6 baseline), `cp-compare`.
- **Downstream flow**: `sh build.sh quick-deploy` copies both jars to
  `../jnode_ai/all/lib/`; the sibling must have `jnode.local.classlib=true`
  in its (also gitignored) `jnode.properties`, otherwise it downloads
  classlib from the net and overwrites them.

## Upstream Sync Philosophy

Syncing is **manual, selective merge** — the compare targets are report-only
worklists, never auto-merge (`CompareTask` only writes `all/build/*-compare/`).
A 6-era integration (`5a802ec3`, "Integrating OpenJDK 6 build 27") touched just
28 files; the **7-level lift** is one mechanical merge commit plus 89 closure
batches (logged in `OPENJDK7-UPGRADE-REPORT.md`, kept in this repo root).
Workflow for any re-sync:

1. `sh build.sh oj7-compare` (OpenJDK 7 — **the live target**) / `cp-compare`
   (Classpath) / `sh build.sh oj8-compare` (OpenJDK 8 — covers the whole main
   tree, including the jaxp/jaxws/jaf repos whose classes live under
   `core/src/openjdk/{com,javax,org,jaxws}`; this report is the 7→8 update
   worklist). Use `oj-compare` only to inspect the legacy 6 baseline; it now
   reports ~3,076 rows of pure 6→7 drift, so **do not work it**.
2. Work the `NEEDS_MERGE` rows; **skip green `vm-specific` rows**; treat yellow
   `openjdk7-only` rows as deletion candidates, not auto-imports.
3. Keep large removals + their tracking config in reviewable commits
   (precedent: mechanism commit, then modified-files commit, then deletions commit).

Divergence tracking, in order of preference:
- `@vm-specific` javadoc tag on intentionally diverged classes (compare files
  them green; e.g. JRMP-only JMX after the CORBA removal, `sun.font.FontManager`
  after the fontconfig fallback). The tag can also ride in an inline comment at
  the diverging code when the class delta should stay in the worklist.
- `@classpath-bugfix[-<bugzilla-id>]` for fixes also sent upstream.
- `all/conf/oj7-compare-excludes.txt`: Ant path patterns (`pkg/**` for packages,
  exact paths for single classes) hiding **upstream-missing** rows of
  intentionally removed APIs. Files present in the tree are always still
  compared, so a resurrected file surfaces immediately. Its header records which
  new-in-7 APIs are still open decisions (`java/nio/file/**`,
  `java/lang/invoke/**`, `java/util/Objects.java`, the `java.util.concurrent`
  additions, …) — those must stay visible as work rows until someone decides.
- For `core/src/openjdk8` there is **no excludes file on purpose**: `oj8-compare`
  is scoped to exactly the shipped files (`java/lang/invoke`, `sun/invoke`,
  `sun/reflect` Reflection/ReflectUtil/CallerSensitive,
  `jdk/internal/org/objectweb/asm`), so nothing can be silently dropped. Every
  intentional divergence lives at the edit site as an inline `@vm-specific`
  marker (see `MethodHandleInfo.java`, `InfoFromMemberName.java`,
  `InnerClassLambdaMetafactory.java`, `ProxyClassesDumper.java`). Never add a
  global exclude list for the 8 tree; widen or narrow the filesets in
  `all/build.xml` (`oj8-compare`) instead.
- `oj7-compare` covers upstream `jdk/`, `corba/` and `langtools/` repos
  (the `corba/` fileset exists precisely so deletions stay visible).
  `jaxws`/`jaxp` remain out of scope (commented out), as before.

**Known residual after the lift** (see `JAVA6-LEFTOVERS.md` in this repo root):
64 classlib files are still byte-identical to OpenJDK 6 (22 deliberate, 42 silent
skips), 350 new-in-7 files are absent, and `java.nio.file` ships but is dead —
no `sun.nio.fs` provider and no descriptor exports it, which is why
`sun/security/provider/SeedGenerator.java` carries a `@vm-specific` diversion.

## Downstream Integration Notes (learned removing CORBA, JEP-320 style)

- `javax.rmi.CORBA` + `PortableRemoteObject` are CORBA (delete); `javax.rmi.ssl`
  is JRMP (keep). `javax.activity` is CORBA (delete); `javax.transaction/xa`
  is JTA (keep). `java.rmi`/`sun.rmi` never depended on CORBA — the arrow
  points `CORBA → RMI`, so plain RMI survives untouched.
- JAX-WS does **not** use CORBA (only `{@link com.sun.pept...}` doc references;
  `com.sun.pept` shipped inside the corba repo).
- The only true external users were optional IIOP transports: JMX
  (`RMIConnector`/`RMIConnectorServer` → JRMP-only; `RMIIIOPServerImpl` and
  `ProxyInputStream` deleted; `com.sun.jmx.remote.protocol.iiop` provider
  classes stay — they load fine and fail only at use time), CosNaming JNDI
  provider + `corbaname`/`iiop`/`iiopname` URL contexts, `idlj`, rmic-IIOP.
- Stale references live in the **sibling**: JNode plugin descriptors
  (`core/descriptors/org.classpath.ext.*.xml`, `all/conf/*plugin-list.xml`)
  export `classlib.jar` packages — remove dead fragments/exports there
  (precedent: `org.classpath.ext.corba` fragment + 72 dangling exports).
- Boot validation: VirtualBox headless + serial agent is the validated loop
  (see sibling skills). QEMU is misleading here: KVM faults very early and
  `-vga none` under TCG stalls the shell spinning on the serial port
  (shows as `OutOfMemoryError` in `CommandShellReader`) — both environmental.

## Known Platform Limits (verified, do not re-investigate)

- **TLS 1.2: supported, not default — and untested on JNode** (this entry was
  rewritten 2026-12-12; the old "no TLS 1.2 anywhere, `MAX = TLS10`" was a 6-era
  fact that the 7 lift invalidated). The 7 `SSLContextImpl` has no `MAX` constant
  at all: `supportedSSLParams` lists `SSLv2Hello, SSLv3, TLS10, TLS11, TLS12`,
  and both `TLS10Context` and `TLS12Context` ship. The **default client**
  protocols are still `SSLv3, TLS10`, so nothing changes silently — a caller must
  ask for TLS12 via `setEnabledProtocols`. JSSE is pure Java, so the code should
  run on JNode, but **no handshake has been tried**: whether a TLS12 client
  connection completes against a real server is an open experiment, not a known
  limit. If it works, LLM HTTPS endpoints (TLS ≥ 1.2 mandatory) become reachable
  without BouncyCastle or a proxy — worth testing before assuming otherwise.
- Upstream post-freeze movement (for context, not action): against the old
  b27 base, OpenJDK 6 b27→b49 was ≈ 1,900 files (2013–16 CPU security backports),
  of which one hunk applied to our tree (`ReflectUtil.checkPackageAccess` in
  `RMIConnector`'s `ObjectInputStreamWithLoader` — intentionally left for a
  security pass). Against the current **b147 (7 GA)** base, 7u-era movement is
  out of scope; if a later 7u sync is ever wanted, expect the same shape.

## Constraints

- Never commit unless explicitly requested. Never push force to main/master.
- Don't commit secrets or credentials. `jnode.properties` stays untracked.
- Verify by execution: `classlib` must build, `oj7-compare` must stay green
  (and `oj-compare` must not regress), and any runtime-affecting change needs a
  sibling boot (`cd-x86-lite` + shell responsive over serial) before calling it done.
- **In-source upstream comments are not ours to fix.** The tree carries ~15
  `Mustang` / "JDK 6" / "J2SE 1.6.0" comments inside otherwise-pristine upstream
  files. Upstream trees stay pristine, so they stay as upstream wrote them; only
  JNode-authored divergences get marked, and only in JNode-owned words.
