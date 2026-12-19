# PackagingCheck.java - 703 lines · 19 methods · 5 constants · harnesses

`ham/citybuildersim/PackagingCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The built image carries Temurin's runtime with its notices, Microsoft's terms for the C runtime
> files, the libraries' texts and the complete corresponding source archives, unchanged, and a
> build that lacks any of them stops before the zip (CR1-J).
> 
> WHY THIS EXISTS. The sold exe shipped Oracle's runtime, whose No-Fee Terms bar fees for a product
> bundled with it, and OpenJFX's binaries without the source GPL v2 section 3 asks for. Jerus chose
> (2026-11-17) Temurin and the source archives beside the exe. Build EXE.bat's copy steps fail
> silently, so the build ends in tools.Packaging's check; this harness holds that check to fixture
> images that cause each failure, holds the pins to the binaries the build ships, and holds the
> batch file to the order that makes the check a gate. No network: a fetch is tried only from an
> address that refuses it.
> 
> What it has to prove:
> 
>   1. A COMPLETE IMAGE PASSES. Staged from a cache holding every pinned archive, with Temurin's
>      runtime and notices, the check finds nothing.
>   2. A MISSING OR CHANGED SOURCE ARCHIVE STOPS THE BUILD. Gone from the image, changed in it,
>      absent from or changed in the cache, or unfetchable: each is a problem naming the archive,
>      and a failed fetch leaves no partial file.
>   3. A LOST NOTICE OR TERMS FILE STOPS THE BUILD. Microsoft's notice or terms, a library's
>      licence changed, a data attribution, the runtime's NOTICE, the README, a dangling
>      "Please see" in the runtime's legal folder: each is a problem.
>   4. A RUNTIME THAT IS NOT THE PINNED TEMURIN STOPS THE BUILD. Another vendor or version, Oracle's
>      No-Fee Terms, a non-GPL java.base licence, another OpenJFX build, a Microsoft library the
>      notice does not name.
>   5. THE PACKAGING JDK IS HELD TO THE PINS: vendor, vendor version and Java version, exactly, and
>      the temurin-build commit its release file names (BUILD_SOURCE), whose archive ships too.
>   6. THE PINS ARE THE SHIPPED BINARIES', AND AGREE WITH THEMSELVES. OpenJFX's pinned build is the
>      one in the dependency jars, pom.xml's version; the probes read the vendor from a real
>      runtime; each archive's file and URL name its version, so a version bumped alone fails.
>   7. BUILD EXE.BAT NAMES ITS JDK AND CHECKS THE IMAGE BEFORE THE ZIP. No jpackage from PATH or
>      Program Files; Temurin's own jlink and jpackage; fetch before jpackage, stage and verify
>      after it and before the zip; every stop from the runtime step on removes the image and this
>      version's zip; no "if errorlevel"; the exe's copyright the game's; its jlink line the README's.
>   8. SIGN1 (Jerus, 2026-12-16; Smart App Control blocked the unsigned demo). JavaFX's DLLs are
>      inside the runtime, linked from the pinned jmods, or no build; a signature is read from the
>      PE header, a real one and each way a table can be absent or false; every unsigned exe and
>      dll is named, a stop only once the settings file exists; without it the signing step prints
>      one line and goes on, with it signtool signs the unsigned alone, SHA-256 with a timestamp,
>      and faulty settings or a failed signtool stop the build; the batch file signs after the
>      image is checked and before the zip, its settings read from outside the repository.

**Uses:** [Packaging](Packaging.md) (71), [Credits](Credits.md) (16), [TempDirs](TempDirs.md) (12)

## Sections

| line | section |
|---:|---|
| 443 | SIGN1 (Jerus, 2026-12-16): JavaFX inside the runtime, every exe and dll signed, the unsigned named |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 88 | `PackagingCheck.CREDITS` | `Packaging : : credit` | The jar's credits texts, as Build EXE.bat's java -cp reads them. |
| 119 | `PackagingCheck.FIXTURE_ZIP` | `List.of("javafx-jmods-21/javafx.base.jmod", "javafx-jmods-21/javafx.graphics....` | The entries of a fixture input's zip: two jmods in the folder the real zip has, a text, and a jmod named to climb out. |
| 464 | `PackagingCheck.SIGNED` | `pe(true, 2, true), UNSIGNED = pe(true, 0, true)` |  |
| 467 | `PackagingCheck.FIXED` | `Packaging.signCommand(Map.of("signtool", "s", "timestamp", "t", "dlib", "d", ...` | The arguments of a signtool command before its files, signtool itself first, as Packaging.signCommand makes it. |
| 490 | `PackagingCheck.METADATA` | `"{\n \"Endpoint\": \"https://eus.codesigning.azure.net\",\n \"CodeSigningAcco...` | A fixture metadata json, its endpoint the public example of Microsoft's page, its account and profile no one's. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 70 | `private static int fails` |  |
| 519 | `final List<List<String>> calls` |  |
| 520 | `final int exit` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 68 | 636 | **type** `public class PackagingCheck` | The built image carries Temurin's runtime with its notices, Microsoft's terms for the C runtime files, the libraries' texts and the complete corresponding source archives, unchanged, and a build that lacks any of them... |
| 72 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 78 | 8 | `static boolean names(List<String> problems, String...words)` | True when some problem contains every one of the words. |
| 91 | 26 | `static Properties fixturePins(Path cache) throws IOException` | Pins of two small fixture archives, the rest as the real pins have them. |
| 123 | 4 | `static Packaging.Probes pinnedProbes(Properties pins)` | Probes that say the runtime is the pinned Temurin and the jar's OpenJFX the pinned build. |
| 129 | 33 | `static Path image(Properties pins) throws IOException` | An image as Build EXE.bat leaves it before staging: runtime, notices, legal folder, a jar, the data's credits. |
| 164 | 1 | **type** `record Fixture(Path cache, Path image, Properties pins)` | A complete, staged fixture image and its cache and pins. |
| 166 | 8 | `static Fixture staged() throws IOException` |  |
| 175 | 3 | `static List<String> verify(Fixture f) throws IOException` |  |
| 179 | 263 | `public static void main(String[] args) throws Exception` |  |

### SIGN1 (Jerus, 2026-12-16): JavaFX inside the runtime, every exe and dll signed, the unsigned named (lines 443-703)

| line | len | member | says |
|---:|---:|---|---|
| 450 | 13 | `static byte[] pe(boolean plus, int certType, boolean tableInside)` | A minimal Windows executable: the DOS header pointing at a PE header, a PE32+ or PE32 optional header with 16 data directories, and, unless certType is 0, a certificate table holding one WIN_CERTIFICATE of that type, ... |
| 469 | 5 | `static boolean signedBytes(byte[] bytes) throws IOException` |  |
| 476 | 12 | `static Path signImage(int extraUnsigned) throws IOException` | An image of three exe and dll files, the launcher and JavaFX's glass unsigned, java.dll signed, and two files that are neither. |
| 497 | 19 | `static Path settings(String...override) throws IOException` | A complete settings file beside its three named files (signtool and the dlib x64 PE files, the metadata METADATA), with the lines given in place of or beside the defaults; a bare key drops its line. |
| 518 | 15 | **type** `static final class FakeSigntool implements Function<List<String>, Integer>` | A fake signtool: records each command, and signs the files it names unless told to fail. |
| 521 | 1 | `FakeSigntool(int exit)` _(in PackagingCheck.FakeSigntool)_ |  |
| 522 | 10 | `public Integer apply(List<String> command)` _(in PackagingCheck.FakeSigntool)_ |  |
| 534 | 5 | `static String printed(java.util.function.Consumer<java.io.PrintStream> run)` |  |
| 540 | 7 | `static int signed(Path settings, Path image, FakeSigntool tool, StringBuilder out)` |  |
| 548 | 7 | `static int unsigned(Path settings, Path image, StringBuilder out)` |  |
| 556 | 139 | `static void sign1(Fixture f) throws IOException` |  |
| 696 | 7 | `static void deleteTree(Path root) throws IOException` |  |

