# AGENTS.md — core/src/openjdk9

This directory holds **early, selective imports from OpenJDK 9 GA (jdk-9+181)**
while the rest of the classlib is still at the mixed OpenJDK 7/8 level. It is
not hand-maintained JNode code; the tree is the landing zone for the eventual
OpenJDK 9 integration and mirrors the source-root layout of
`core/src/openjdk` (one directory per forest root).

## Provenance

- Upstream: tag `jdk-9+181` of https://github.com/openjdk/jdk9, checked out as
  the sibling peer repo (`../openjdk9`, wired via `main.openjdk9.dir` in
  `jnode.properties`; see that tree's `JNODE_UPSTREAM.txt`).
- `oj9-compare` compares this tree against `../openjdk9`, scoped to the
  packages imported so far (the upstream filesets in `all/build.xml` grow as
  new packages land). There is no excludes file: every divergence carries an
  in-source `@vm-specific` marker.

## Imported so far

| path | upstream path | files |
|---|---|---|
| `java/java/util/zip/` | `jdk/src/java.base/share/classes/java/util/zip` | 27 (entire package) |
| `java/javax/net/ssl/` | `jdk/src/java.base/share/classes/javax/net/ssl` | 42 |
| `sun/sun/security/ssl/` | `jdk/src/java.base/share/classes/sun/security/ssl` | 87 |
| `sun/sun/net/RegisteredDomain.java`, `sun/sun/security/{util,validator,provider/certpath,x509}/`, `java/java/security/cert/URICertStoreParameters.java` | corresponding java.base paths | TLS + PKIX validation support closure |
| `jdk/jdk/internal/HotSpotIntrinsicCandidate.java` | `jdk/src/java.base/share/classes/jdk/internal/HotSpotIntrinsicCandidate.java` | 1 |
| `sun/sun/java2d/marlin/` | `jdk/src/java.desktop/share/classes/sun/java2d/marlin` | 26 |
| `sun/sun/java2d/ReentrantContext*.java`, `sun/sun/awt/util/ThreadGroupUtils.java`, `sun/sun/java2d/pipe/RenderingEngine.java` | `java.desktop` equivalents | 6 |
| `jdk/jdk/internal/math/FloatConsts.java` | `jdk/src/java.base/share/classes/jdk/internal/math/FloatConsts.java` | 1 |

The Java 9 `java.util.zip` rewrite replaces the native `ZipFile` (libzip C)
with the pure-Java reader; only `Adler32`/`CRC32` and `Deflater`/`Inflater`
remain native. The native implementations are JNode helpers:

- `core/src/classpath/java/java/util/zip/DeflaterState.java` /
  `InflaterState.java` and the deflate/inflate engine classes (GNU
  Classpath-derived pure-Java zlib) hold the per-stream state behind the
  `long` handle.
- `jnode_ai/core/src/openjdk/vm/java/util/zip/NativeDeflater.java` /
  `NativeInflater.java` / `NativeAdler32.java` / `NativeCRC32.java` are
  stateless native bridges.

## Local divergences (all marked `@vm-specific` at the edit site)

1. `ZipFile.java` — `jdk.internal.misc.{SharedSecrets,JavaUtilZipFileAccess}`
   and `jdk.internal.perf.PerfCounter` are still `sun.misc.*` in this
   classlib. The Windows `JavaIORandomAccessFileAccess` branch is dropped
   (JNode is not Windows and has no such shared secret). The shared
   ZipFile cache key uses `java.io.File` metadata (`lastModified`/`length`)
   instead of NIO.2 `BasicFileAttributes`, because jars are opened during
   boot before the JNode NIO provider is registered.
2. `Deflater.java` / `Inflater.java` — `@Deprecated(since="9")` is reduced
   to `@Deprecated` while the build javac is JDK 8. (The native bridges reach
   the private state fields through `sun.misc.Unsafe` field offsets, so the
   field declarations remain upstream-identical.)
3. `ZipFile.java` — the same `@Deprecated` reduction.
4. `sun.misc.JavaUtilZipFileAccess` (in `core/src/openjdk/sun/sun/misc/`)
   gained `getMetaInfEntryNames`, and `sun.misc.SharedSecrets` gained the
   zip-file access carrier (JDK 8/9 shape) so the JDK 9 `ZipFile` can
   register itself. `sun.security.action.GetPropertyAction` gained the
   JDK 9 `privilegedGetProperty` helpers so `ZipOutputStream.java` stays
   byte-identical to upstream.
5. `CRC32C.java` — imports `sun.misc.Unsafe` instead of
   `jdk.internal.misc.Unsafe` (the constants/methods used are identical).

6. JDK 9 JSSE (ALPN, OCSP stapling, DTLS): `javax.net.ssl` and
   `sun.security.ssl` come from `jdk-9+181`, together with the supporting
   `sun.security.util` / `validator` / `provider.certpath` / `x509` updates.
   Build-8 adaptations: anonymous `PrivilegedAction<>` diamond → explicit type
   argument, `ByteBuffer.position()` casts, `BigInteger.TWO` →
   `BigInteger.valueOf(2)`, `SecurityConstants.PROVIDER_VER` parsed for the
   JDK 8 `Provider` constructor, `@Deprecated(since="9")` → `@Deprecated`,
   `SSLSocketImpl` uses the 3-arg `Thread` constructor and no
   `JavaNetInetAddressAccess` original-host lookup, and `BaseSSLSocketImpl`
   omits the JDK 9 `SocketOption` overrides.
7. `BaseSSLSocketImpl.finalize` — no-op on JNode: calling the synchronized
   SSL/socket close path from the GC finalizer thread panics in
   `MonitorManager`; explicit `close()` remains the cleanup path.
8. `sun.security.util.AnchorCertificates` — local `getFingerprint` helper
   because the JDK 8 `X509CertImpl` lacks the static overload.

9. Marlin (JDK 9 `sun.java2d.marlin`): imported with `sun.java2d.ReentrantContext*`,
   `sun.awt.util.ThreadGroupUtils`, the JDK 9 `RenderingEngine` (Marlin as the
   default), and `jdk.internal.math.FloatConsts`.  JNode-owned
   `core/src/classlib/jdk/internal/misc/Unsafe.java` and
   `core/src/classlib/jdk/internal/ref/CleanerFactory.java` compatibility shims
   delegate JDK 9 internal calls to `sun.misc.Unsafe` / `sun.misc.Cleaner`, so
   the Marlin sources stay unmodified.

Everything else is byte-identical to the upstream `jdk-9+181` sources.
