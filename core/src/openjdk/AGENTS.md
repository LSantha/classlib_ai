# AGENTS.md — core/src/openjdk (JDK 8 subset)

The JDK 8 files in this tree are a **selective, pristine import of OpenJDK 8
GA (b132)** — they are not hand-maintained JNode code. They live at the same
paths as the OpenJDK 7 snapshot because the classlib builds `java.lang.invoke`
(and its runtime ASM dependency) from OpenJDK 8 while the rest of the classlib
stays at the OpenJDK 7 level. `oj8-compare` scopes the JDK 8 peer comparison
to exactly these files.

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
- `java.util.function` (JDK 8) is deliberately NOT imported; the classlib
  stays at the Java 7 API level during the migration. Lambdas need a
  SAM interface from somewhere — either your own or a future Java 8 import.
