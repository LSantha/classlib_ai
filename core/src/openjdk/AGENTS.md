# AGENTS.md — core/src/openjdk (OpenJDK 7 snapshot, Java 8 migration)

The tree is the OpenJDK 7 snapshot with **selective, pristine imports of
OpenJDK 8 GA (b132)** merged in at their canonical paths, area by area, as
the Java 8 migration proceeds. They are not hand-maintained JNode code.
`oj8-compare` scopes the JDK 8 peer comparison to the shipped files.

Imported so far:
- `java.lang.invoke`, `sun.invoke`, `jdk.internal.org.objectweb.asm`
- `java.util.function`, `Optional`, `Base64`
- the streams core (`java.util.stream`, `Spliterator(s)`, `StringJoiner`,
  summary statistics, Java 8 `Arrays`/sort helpers, ForkJoin,
  `ThreadLocalRandom`, `Unsafe` 8, `FloatingDecimal` 8, collection defaults,
  `String`/boxing/`AbstractStringBuilder` 8, `ComparableTimSort` ...)
- `java.time` and the locale stack (`sun.util.calendar`, `sun.util.locale`
  with `provider`, `sun.util.spi`, `sun.util.cldr`, the reorganized
  `sun.util.resources`/`sun.text.resources`, locale/calendar/currency/
  formatter callers, `Math`/`StrictMath` exact ops)
- `java.io`, `java.nio`, `sun.nio`, `com.sun.nio.sctp`, `jdk.Exported`
  (Phase D; generated buffer classes and charset mapping data included)
- `java.security`, `javax.crypto`, `javax.net`, `javax.security`,
  `com.sun.security`, `com.sun.crypto`, `com.sun.net`, `com.sun.jarsigner`,
  `org.ietf.jgss`, `sun.security` (Phase E; JSSE/TLS 1.2 and JCE)
- `java.lang.reflect`, `java.lang.annotation`, `sun.reflect` and the
  Java 8 `java.lang.Class` (Phase F; Executable/Parameter, AnnotatedType and
  type annotations)
- management/JMX/JDI/JAXP (`java.lang.management`, `javax.management`,
  `com.sun.management`, `sun.management`, `com.sun.jmx`, `com.sun.jdi`,
  `com.sun.tools.jdi`, `java.lang.instrument`, `javax.xml`, JAXP Xerces/
  Xalan/XML-DSig) — Phase H; SNMP management support is permanently dropped
- Java 8 desktop stack (Phase G): `java.awt`, `javax.swing`, `javax.imageio`,
  `javax.print`, `javax.sound`, `java.beans`, `javax.accessibility`,
  `com.sun.imageio`, `com.sun.beans`, `com.sun.media`, `sun.awt`, `sun.swing`,
  `sun.print`, `com.sun.java.swing` pure-Java LAFs. Native GTK/Windows LAFs
  are intentionally excluded; JNode's font manager, Pisces pipeline and old
  color-management classes stay.
- `langtools` (OpenJDK 8 javac 1.8.0; see the langtools section below)

## Provenance

- Upstream: tag `jdk8-b132` of https://github.com/openjdk/jdk8u, checked out
  as the sibling peer repo (`../openjdk8`, wired via `main.openjdk8.dir` in
  `jnode.properties`; see the root `AGENTS.md`).
- Frozen at GA on purpose: b132 is the newest 8 GA whose `java.lang.invoke`
  compiles at `-source/-target 1.7`. Later 8u snapshots use Java 8 language
  features in these files (lambdas, `java.util.function.Function`,
  `Map.computeIfAbsent`, `Method.isDefault`) and will not build here.
- Do not "sync" or "upgrade" this tree to a newer 8u. That is a deliberate
  port project, not a merge.

Layout is `<root>/<package path>` inside this tree:

| path | upstream path | files |
|---|---|---|
| `java/java/lang/invoke/` | `jdk/src/share/classes/java/lang/invoke` | 35 |
| `sun/sun/invoke/` | `jdk/src/share/classes/sun/invoke` | 15 |
| `jdk/jdk/internal/org/objectweb/asm/` | `.../jdk/internal/org/objectweb/asm` | 100 + `version.txt` |
| `sun/sun/reflect/CallerSensitive.java` | superset addition (8 API) | 1 |
| `sun/sun/reflect/Reflection.java` | 8 version; the b147 `core/src/openjdk` copy was removed | 1 |
| `sun/sun/reflect/misc/ReflectUtil.java` | 8 version; same story | 1 |

## Rules

- Upstream files stay byte-identical except the divergences below.
  Everything else belongs in the Java 7 tree or is a deliberate exclusion —
  never "fix" style here.

## Local divergences (all marked `@vm-specific` at the edit site)

1. `java/lang/invoke/MethodHandleInfo.java` — `interface` → `abstract class`
   (Java 7 cannot express `default`/`static` interface methods);
   `InfoFromMemberName` consequently `implements` → `extends`.
2. `InnerClassLambdaMetafactory.java` and `ProxyClassesDumper.java` — two
   `doPrivileged(action, ctx, Permission...)` call sites collapsed to the
   2-arg form because JNode's AccessController has no permission-narrowed
   overload. Debug/lambda-dump paths only; no authority change on JNode.
3. `sun/reflect/*` — the 7 copies were removed; these 8 files are supersets (Reflection adds no-arg `getCallerClass()` used by
   `MethodHandles.lookup()`).
4. `LambdaForm.java` — `prepare()` and `compileToBytecode()` are no-ops.
   JNode has no runtime bytecode-generation path for LambdaForms yet; the
   interpreter (`interpretWithArguments`) is used for every handle, and
   `InvokerBytecodeGenerator`/`Unsafe.defineAnonymousClass` are never
   reached. `MethodHandleStatics.COMPILE_THRESHOLD` is irrelevant while
   `prepare()` is a no-op.
5. `LambdaForm.java` — `NamedFunction.invokeWithArguments` no longer builds a
   per-signature invoker class via `InvokerBytecodeGenerator` (it would hit
   the unsupported `Unsafe.defineAnonymousClass`). It dispatches straight
   into `resolvedHandle().invokeBasic(arguments)` instead; the interpreter
   always supplies arguments in basic (boxed) form, so no adapter is needed.
   The tracing twin (`invokeWithArgumentsTracing`) does the same.
   `invoker()`/`computeInvoker` are now dead code kept for parity.
6. `MethodHandleImpl.java` — the `BindCaller` (used for `@CallerSensitive`
   method handles) does not inject a caller-trusted invoker through an
   anonymous template class (`Unsafe.defineAnonymousClass` does not exist on
   JNode, and the template's `getResource` read reports no length on this
   VM). Instead it returns `restoreToType(prepareForInvoker(mh), ...)`
   directly; JNode's frame-based `Reflection.getCallerClass()` resolves
   callers correctly for the caller-sensitive methods in `java.lang.Class`,
   `Thread` and `SecurityManager`. The unused `T` template, its `T_BYTES`
   resource reader, `makeInjectedInvoker` and `MH_checkCallerClass` were
   deleted.

Note: as of December 2026 the erased-call-site rewrites (formerly items 4 and
6 here) were all reverted after the VM learned to compile genuine
signature-polymorphic call sites in the x86 JIT (see the "Status / known
limits" section). `CallSite.java`, `MethodHandle.java` and
`BoundMethodHandle.java` are now byte-identical to upstream; `LambdaForm.java`
and `MethodHandleImpl.java` keep only the divergences in items 4, 5 and 6.
`MethodHandle.java` is fully pristine again; call sites in user code may use
full polymorphic descriptors — the VM boxes them at compile time.

Anything else needed for 1.7 lives in the Java 7 tree, not here:
- `java.lang.InternalError` / `VirtualMachineError` gained the
  `(String, Throwable)` / `(Throwable)` ctors;
- `sun.misc.Unsafe` gained `shouldBeInitialized` and `defineAnonymousClass`;
- `sun.misc.VM` gained `isSystemDomainLoader`.

## Divergences of the other JDK 8 imports (all marked `@vm-specific`)

7. `java/time/zone/TzdbZoneRulesProvider.java` and
   `sun/util/calendar/ZoneInfoFile.java` — `java.home/lib/tzdb.dat` does not
   exist on JNode, and the first consumer (log4j's date formatting) runs
   before RAMFS is mounted, so both loaders fall back to the `tzdb.dat`
   resource shipped next to `ZoneInfoFile` (`sun/util/calendar/tzdb.dat`).
8. `sun/util/locale/provider/LocaleDataMetaInfo.java` — JNode-written
   replacement for the class the OpenJDK build generates from the shipped
   locale bundles. It returns a superset of the shipped locales for every
   base name (candidate filtering is a no-op; the JRE provider still gets a
   non-empty tag set).
9. `sun/util/locale/provider/LocaleProviderAdapter.java` — the HOST locale
   provider branch throws `UnsupportedOperationException` (the platform
   `HostLocaleProviderAdapterImpl` is Windows/macOS-only); the
   `HostLocaleProviderAdapter` class is not compiled.
10. `java/util/Currency.java` — classpath fallback to the `currency.data`
    resource shipped in `java/util/` (generated from OpenJDK's
    `CurrencyData.properties`, format v1), and the JDK 7 `PlatformLogger`
    constant (`PlatformLogger.INFO`) because `sun.util.logging` stays at the
    JDK 7 level (`sun.util.logging.PlatformLogger` in 8 made its level
    constants private, which AWT/Swing still use).
11. `java/lang/Math.java`, `java/lang/StrictMath.java` — pristine 8 copies
    (required by `java.time`); no local edits.
12. `sun/nio/fs/DefaultFileSystemProvider.java` — keeps the JNode
    `setJNodeProvider(FileSystemProvider)` hook: the default file system
    provider is supplied by the JNode file system service rather than the
    platform providers.
13. `sun/security/provider/SeedGenerator.java` — `getSystemEntropy()` lists
    the temporary directory with `File.list()` instead of the NIO.2
    `DirectoryStream` (JNode has no default `java.nio.file` filesystem).
14. `javax/crypto/JceSecurity.java` — when the JCE jurisdiction policy jars
    are absent from `java.home/lib/security`, treat the environment as having
    unlimited crypto (`defaultPolicy` implies `CryptoAllPermission`); JNode
    does not ship those jars.
15. `java/lang/Class.java` — keeps the JNode `vmClass` field and the
    `Class(Object vmClass)` constructor used by `VmType.newClass()`.
16. `java/lang/reflect/Field.java`, `Method.java`, `Constructor.java` —
    expose `public int getSlot()` for the JNode VM reflection helpers.
17. Phase H removals: SNMP support (`com.sun.jmx.snmp`,
    `sun.management.snmp`) and the JDK 8 JMX IIOP proxy implementation
    classes (`IIOPProxyImpl`, `ProxyInputStream`) are not shipped; the
    obsolete JNode `com.sun.management.UnixOperatingSystem` / `OSMBeanFactory`
    were dropped in favour of JDK 8's `sun.management.OperatingSystemImpl`.
18. `java/security/Security.java` — the built-in provider list includes
    `sun.security.ec.SunEC` (JNode has no `java.security` properties file).
19. `sun/security/ssl/SSLSocketImpl.java` — `setHost()` propagates the
    server-name list to the already-created handshaker, so
    `HttpsURLConnection` sends SNI.
20. Phase G desktop divergences: `java/awt/Toolkit.java` and
    `GraphicsEnvironment.java` load plugin classes through the thread context
    class loader; `KeyboardFocusManager.java` keeps the JNode fallback focus
    peer; `sun/java2d/SunGraphicsEnvironment.java` adds `isDisplayLocal` and
    `isFlipStrategyPreferred`; `SurfaceData.getDefaultScale` returns 1. The
    native GTK/Windows look-and-feels and `sun.java2d`/`sun.font`/CMM
    pipeline updates are deliberately not imported.
21. JDK 7 leftovers removed when their JDK 8 replacements moved:
    `java/text/{BreakDictionary,DictionaryBasedBreakIterator,
    RuleBasedBreakIterator,CollationRules}.java`,
    `sun/util/{TimeZoneNameUtility,LocaleServiceProviderPool}.java`.
    `sun/util/logging` stays at the JDK 7 level on purpose.

`oj8-compare` therefore reports these files as VM-specific differences;
every edit carries an in-source `@vm-specific` comment.

## Verifying

`sh build.sh oj8-compare` compares this tree against `../openjdk8`, scoped to
the shipped files. There is deliberately **no excludes file**: every
divergence above carries an in-source `@vm-specific` marker and shows up as a
VM-specific difference, and any unmarked edit shows up as a normal diff row.
If you must edit an upstream file, do it minimally, mark it `@vm-specific` at
the edit site, and expect it in the compare output.

## Status / known limits

`java.lang.invoke` is functional on JNode end-to-end (as of Dec 2026):
lookups, direct handles, bound handles (incl. runtime ASM species
generation), bound-method-handle invocation, `MutableCallSite`/`setTarget`,
and the LambdaForm interpreter all work (verified on a booted JNode with
`/jnode/p10/HandleProbe`). The JVM VM-side implementation is in jnode_ai
(`NativeMethodHandle`, `NativeMethodHandleNatives`, `NativeMethodHandleSupport`);
the DMH fast path uses reflective dispatch, everything else interprets
LambdaForms. Signature-polymorphic call sites in user code are now linked
directly by the VM (see below); the classlib itself now compiles with the
upstream call sites and is byte-identical to upstream in
`CallSite.java`, `MethodHandle.java` and `BoundMethodHandle.java`.

`invokedynamic` works end-to-end as well. The JIT (`visit_invokedynamic` in
L1A/L1B) compiles the call site to a call to a per-site trampoline class
generated and defined by `org.jnode.vm.InvokeDynamicSupport` on first compile
(the caller's loader is used so the descriptor's classes resolve; the
trampoline is linked eagerly so its statics slot is armed before the call
runs). At first execution the trampoline calls `InvokeDynamicSupport.link`,
which resolves the bootstrap method and its arguments straight out of the
caller's constant pool (including CONSTANT_MethodType/MethodHandle, and
CONSTANT_InvokeDynamic in the BootstrapMethods attribute), invokes it through
a full-power `Lookup`, and caches the resulting `CallSite` in the trampoline.
Verified on a booted JNode with host-compiled lambda probes (custom
single-abstract-method interfaces, `javap`-confirmed `invokedynamic` sites):
non-capturing and capturing lambdas, static method references, `long`-typed
sites, void SAM sites and repeated invocation through one site all print the
expected results. Lambda proxy classes are spun by
`InnerClassLambdaMetafactory` via `Unsafe.defineClass` (the JNode substitute
for `defineAnonymousClass`).

Signature-polymorphic call sites (`mh.invokeExact(aArg)` etc. in code
compiled at `-source 8`) are linked by the VM too (since Dec 2026): the
JIT recognizes the call-site shape — owner `java.lang.invoke.MethodHandle`,
name `invokeExact`/`invoke`/`invokeBasic`/`linkTo*` — and compiles it to boxing
plus a call to the erased native, unpacking the result per the descriptor.
Exact-type equality is not enforced at the site (consistent with the rest of
JNode's erased dispatch); verified with a `javap`-confirmed poly-site probe
(Int/Long/Double/String/boolean/void descriptors and multi-arg sites).

Both the L2 IR compiler and the L1A/L1B compilers lower `invokedynamic` and
signature-polymorphic sites (L2 does it in `IRGenerator` and generates
stateless poly trampolines where L1 uses the per-site trampoline). Per-site
trampoline classes are also generated during the bootimage build
(`InvokeDynamicSupport.canGenerateSites()` is true while writing the image),
so AOT-compiled classes with lambda sites work; at runtime the class names
are derived from caller + constant-pool index + descriptor (the old global
counter restarted at 0 and collided with the AOT-baked classes).
Interface default methods are dispatched through the IMT in all three
compilers.

Not done / known gaps:
- Lambda bodies are interpreted (LambdaForm interpreter), never compiled to
  bytecode; performance is interpreter-grade.
- `Unsafe.defineAnonymousClass` is unsupported; the caller-sensitive
  `bindCaller` path now works around it (the template-class hack was removed;
  JNode's frame-based `Reflection.getCallerClass()` is used directly).
  `ConstantCallSite` fairness semantics and access control details are not
  yet validated.
- The VM has no `CONSTANT_Dynamic` support and no generic condy bootstrap
  path beyond the invokedynamic one.
- `java.util.function` (JDK 8) is imported (streams core); lambdas and
  method references work end-to-end (`Java8Probe`, `StreamProbe`).
