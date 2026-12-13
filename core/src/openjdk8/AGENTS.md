# AGENTS.md — core/src/openjdk8

This directory is a **selective, pristine import of OpenJDK 8 GA (b132)** —
it is not hand-maintained JNode code. It exists because the classlib builds
`java.lang.invoke` (and its runtime ASM dependency) from OpenJDK 8 while the
rest of the classlib stays at the OpenJDK 7 level.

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

Layout mirrors `core/src/openjdk` (`<root>/<package path>`):

| path | upstream path | files |
|---|---|---|
| `java/java/lang/invoke/` | `jdk/src/share/classes/java/lang/invoke` | 35 |
| `sun/sun/invoke/` | `jdk/src/share/classes/sun/invoke` | 15 |
| `jdk/jdk/internal/org/objectweb/asm/` | `.../jdk/internal/org/objectweb/asm` | 100 + `version.txt` |
| `sun/sun/reflect/CallerSensitive.java` | superset addition (8 API) | 1 |
| `sun/sun/reflect/Reflection.java` | 8 version; the b147 `core/src/openjdk` copy was removed | 1 |
| `sun/sun/reflect/misc/ReflectUtil.java` | 8 version; same story | 1 |

## Rules

- Upstream files stay byte-identical except the four divergences below.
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
3. `sun/reflect/*` — the 7 copies were removed from `core/src/openjdk`; these
   8 files are supersets (Reflection adds no-arg `getCallerClass()` used by
   `MethodHandles.lookup()`).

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

Class loads and the API tier work (MethodType, `MethodHandles.lookup()`,
ClassValue, BootstrapMethodError). Handles/invokedynamic are still backed by
`UnsupportedOperationException` stubs (jnode_ai `NativeMethodHandle*`,
`sun.invoke.anon.NativeAnonymousClassLoader`); `CallSite.<clinit>` fails at
`findVirtual` until `MethodHandleNatives.resolve` and anonymous-class
definition exist.
