# Packaging.java - 717 lines · 34 methods · 13 constants · tools

`ham/citybuildersim/tools/Packaging.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> Build EXE.bat's source archives and its check of the built image (CR1-J): the packaging JDK
> checked against the pins, the complete corresponding sources fetched once into a cache outside
> git and staged beside the exe, and the finished image held to every notice, terms file and
> archive it must carry before anything is zipped.
> 
>     java -cp target\CityBuilderSim-1.0-SNAPSHOT-executable.jar ham.citybuildersim.tools.Packaging jdk    <JDK folder>
>     java -cp ...                                               ham.citybuildersim.tools.Packaging fetch  <cache folder>
>     java -cp ...                                               ham.citybuildersim.tools.Packaging stage  <cache folder> <image folder>
>     java -cp ...                                               ham.citybuildersim.tools.Packaging verify <image folder>
>     java -cp ...                                               ham.citybuildersim.tools.Packaging jmods  <cache folder> <jmods folder>
>     java -cp ...                                               ham.citybuildersim.tools.Packaging sign     <settings file> <image folder>
>     java -cp ...                                               ham.citybuildersim.tools.Packaging unsigned <settings file> <image folder>
> 
> Each exits 0 when all is well and 1, after a plain sentence for each lack, when not. The pins
> are the jar's copy of tools/credits/source-archives.properties, the same the Credits page reads.
> 
> WHY THIS EXISTS. The sold exe carried Oracle's runtime under the No-Fee Terms, which bar fees for
> a product bundled with it, and OpenJFX under the GPL, whose section 3 asks for the complete
> source to go with the binaries; the libraries' notices reached the Credits page (CR1-L) but the
> runtime's, the source and Microsoft's terms for the C runtime files did not (CR1-J). A step in a
> batch file that copies an archive fails silently, so the build ends in this check, which
> PackagingCheck holds on fixtures: a missing archive, a changed one, a lost notice or a runtime
> from another vendor each stop the build before the zip.

**Uses:** [Credits](Credits.md) (28)

**Used by (2):** [CreditsCheck](CreditsCheck.md), [PackagingCheck](PackagingCheck.md)

## Sections

| line | section |
|---:|---|
| 174 | · the packaging JDK |
| 237 | · the archives |
| 325 | · the check of the built image |
| 448 | SIGN1 (Jerus, 2026-12-16): JavaFX inside the image, and every exe and dll signed |
| 667 | · the probes |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 72 | `Packaging.MICROSOFT_DLL` | `Pattern.compile("(?i)(?:msvcp\|vcruntime\|ucrtbase\|api-ms-win-\|concrt\|vccorlib\|...` | A file name that is one of Microsoft's C or C++ runtime libraries, by its family's name. |
| 75 | `Packaging.MICROSOFT_COVERED` | `Pattern.compile("(?i)(?:msvcp140(?:_[12])?\|vcruntime140(?:_1)?\|ucrtbase\|api-m...` | The Microsoft files tools/credits/microsoft/NOTICE.txt names and whose terms were audited; another needs a new audit. |
| 78 | `Packaging.JAVAFX_MODULES` | `List.of("javafx.base", "javafx.graphics", "javafx.controls", "javafx.fxml", "...` | The JavaFX modules the runtime must hold (SIGN1): the three pom.xml names and the two they require. |
| 81 | `Packaging.SIGNING_SETTINGS` | `"%USERPROFILE%\\Tools\\CityBuilderSim-signing\\signing.txt"` | Where Build EXE.bat looks for the signing settings when CBS_SIGNING names no other file (SIGN1): outside the repository. |
| 84 | `Packaging.SIGNING_SKIPPED` | `"signing skipped: no Artifact Signing settings"` | The one line a build without signing settings prints, and goes on (SIGN1). |
| 87 | `Packaging.SIGNING_KEYS` | `List.of("signtool", "dlib", "metadata", "timestamp")` | The settings the signing step needs, each a "key=value" line of the settings file. |
| 90 | `Packaging.SIGN_BATCH` | `20` | Files one signtool call signs, so its command line stays far under Windows' 32,767 characters. |
| 93 | `Packaging.GPL2` | `"Version 2, June 1991"` | The words that open the GNU GPL, version 2, as OpenJDK's legal/java.base/LICENSE carries it. |
| 96 | `Packaging.NFTC` | `"No-Fee Terms and Conditions"` | The words that mark Oracle's No-Fee Terms and Conditions, which bar the sold game; a runtime carrying them is refused. |
| 99 | `Packaging.README` | `"README.txt"` | The README written beside the archives. |
| 105 | `Packaging.REAL` | `new Probes(Packaging : : runtimeStrings, Packaging : : fxVersion)` | The real probes: the runtime's java.base version constants, and the jar's OpenJFX build. |
| 170 | `Packaging.DATA_NOTICES` | `Map.of("data/earth-2-ATTRIBUTION.txt", Credits.EARTH, "data/world-ATTRIBUTION...` | The attribution files beside the data, each with the jar's copy it must equal (Build EXE.bat copies them). |
| 571 | `Packaging.METADATA_FIELDS` | `List.of("Endpoint", "CodeSigningAccountName", "CertificateProfileName")` | The fields Artifact Signing's metadata json must give; CorrelationId and ExcludeCredentials are its own business. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 67 | 651 | **type** `public final class Packaging` | Build EXE.bat's source archives and its check of the built image (CR1-J): the packaging JDK checked against the pins, the complete corresponding sources fetched once into a cache outside git and staged beside the exe,... |
| 69 | 1 | `private Packaging()` |  |
| 102 | 1 | **type** `public record Probes(Function<Path, Set<String>> runtimeStrings, Function<Path, String> fxVersion)` | How a check reads what is inside the built binaries; PackagingCheck's fixtures replace it. |
| 107 | 23 | `public static void main(String[] args) throws Exception` |  |
| 131 | 6 | `private static void need(String[] args, int n)` |  |
| 139 | 8 | `public static Properties pins()` | The jar's pins; the build stops without them. |
| 149 | 7 | `public static String credit(String resource)` | A credits text from this jar, as the Credits page reads it; null when the jar lacks it. |
| 158 | 10 | `public static List<String> legalFiles()` | The classpath texts the folder beside the exe carries, as legal/ followed by their path under credits/. |

### the packaging JDK (lines 174-236)

| line | len | member | says |
|---:|---:|---|---|
| 177 | 11 | `public static Map<String, String> release(Path file) throws IOException` | A release file's KEY="value" lines. |
| 190 | 19 | `public static List<String> checkJdk(Path jdk, Properties pins) throws IOException` | The packaging JDK is the one whose source the pins name: vendor, vendor version and Java version, exactly. |
| 215 | 17 | `public static List<String> pinProblems(Properties pins)` | The pins agree with themselves: each archive's file and URL name its version (a "+" written "_" in a file name, "%2B" in a URL), and the runtime's vendor and Java versions are its version's. |
| 233 | 3 | `private static void expect(List<String> problems, String what, String got, String want)` |  |

### the archives (lines 237-324)

| line | len | member | says |
|---:|---:|---|---|
| 240 | 5 | `public static List<String> pinnedFiles(Properties pins)` | The archives, then the inputs (SIGN1): every file the pins fetch and check. |
| 247 | 10 | `public static String sha256(Path file) throws IOException` | A file's SHA-256 in lower-case hex, read as a stream. |
| 259 | 3 | `public static boolean pinned(Path file, String sha) throws IOException` | True when the file is there and its SHA-256 is the pin's. |
| 264 | 33 | `public static List<String> fetch(Path cache, Properties pins) throws IOException` | Fetches each pinned archive and input the cache lacks or holds changed, through the system's proxy settings; a download whose hash differs is thrown away. |
| 303 | 21 | `public static List<String> stage(Path cache, Path image, Properties pins, Function<String, String> credits) throws IOException` | Copies each pinned archive from the cache into the image's source folder with the README, and the jar's legal texts into its legal folder; an archive missing from the cache or changed there is a problem, and nothing i... |

### the check of the built image (lines 325-447)

| line | len | member | says |
|---:|---:|---|---|
| 333 | 79 | `public static List<String> verify(Path image, Properties pins, Function<String, String> credits, Probes probes) throws IOException` | Everything the image must carry before it is zipped: Temurin's runtime and its notices with every reference inside its legal folder, no Oracle No-Fee Terms, Microsoft's terms for every Microsoft library it carries, th... |
| 414 | 6 | `private static void same(List<String> problems, Path image, Path file, String want, String what) throws IOException` | A file beside the exe holds the jar's text exactly. |
| 422 | 3 | `public static List<String> microsoftLibraries(Path image) throws IOException` | Microsoft's libraries the image carries: in the runtime's bin, and inside the game's jar. |
| 427 | 20 | `public static List<String> microsoftLibraries(Path image, List<String> problems) throws IOException` | The same, a jar that cannot be opened named in {@code problems}: its libraries cannot be seen, so the image is not fit. |

### SIGN1 (Jerus, 2026-12-16): JavaFX inside the image, and every exe and dll signed (lines 448-666)

| line | len | member | says |
|---:|---:|---|---|
| 456 | 23 | `public static List<String> jmods(Path cache, Path folder, Properties pins) throws IOException` | Extracts the pinned jmods archive's .jmod files from the cache into the folder, flat, for jlink's --module-path; a missing or changed archive is a problem. |
| 486 | 21 | `public static boolean signed(Path file) throws IOException` | True when the file is a Windows executable or library whose PE header's certificate table (data directory 4) holds a PKCS #7 Authenticode signature, WIN_CERT_TYPE_PKCS_SIGNED_DATA; false for any other file, a table th... |
| 508 | 6 | `private static ByteBuffer read(FileChannel ch, long at, int n, long size) throws IOException` |  |
| 516 | 8 | `public static List<String> unsignedFiles(Path image) throws IOException` | Every exe and dll under the image with no signature, as paths under it with '/', in order. |
| 525 | 4 | `private static boolean executable(Path p)` |  |
| 540 | 29 | `public static Map<String, String> signing(Path settings, List<String> problems) throws IOException` | The signing settings: one "key=value" line each for SIGNING_KEYS, read as written, so a Windows path needs no escaping; "#" opens a comment line. |
| 574 | 10 | `public static int[] peHeader(Path file) throws IOException` | A PE file's COFF machine and characteristics, or null when the file is not one. |
| 586 | 7 | `private static boolean isFile(String path)` | True when the text names a file that is there; a text that is no path at all (a control character) is not. |
| 599 | 6 | `public static List<String> signCommand(Map<String, String> s, List<String> files)` | The signtool command that signs these files through Artifact Signing, SHA-256 with an RFC 3161 timestamp: the switches of Microsoft's page, learn.microsoft.com/azure/artifact-signing/how-to-signing-integrations (read ... |
| 611 | 25 | `public static int sign(Path settings, Path image, Function<List<String>, Integer> signtool, PrintStream out) throws IOException` | Signs every unsigned exe and dll in the image, SIGN_BATCH to a signtool call; a file that carries a signature (Temurin's, Microsoft's) keeps it, untouched. |
| 638 | 11 | `static int run(List<String> command)` | Runs a command with its output on the console, and returns its exit code. |
| 655 | 11 | `public static int unsigned(Path settings, Path image, PrintStream out) throws IOException` | The check after the signing step: names every exe and dll in the image without a signature, and their count; 1, the image not fit, only when the settings file exists (signing is configured) and a file is left unsigned. |

### the probes (lines 667-717)

| line | len | member | says |
|---:|---:|---|---|
| 675 | 8 | `public static Set<String> runtimeStrings(Path runtime)` | The string constants of java.lang.VersionProps in a runtime image's java.base, read through that image's own jrt file system: its vendor ("Eclipse Adoptium") and vendor version ("Temurin-21.0.13+9") among them. |
| 685 | 21 | `public static Set<String> constants(byte[] classFile) throws IOException` | A class file's UTF-8 constants. |
| 708 | 9 | `public static String fxVersion(Path jar)` | OpenJFX's build in a jar, as its own VersionInfo says ("21+31"); null when the jar has none. |

