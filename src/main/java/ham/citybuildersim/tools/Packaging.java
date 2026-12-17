package ham.citybuildersim.tools;

import ham.citybuildersim.Credits;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.net.ProxySelector;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.function.Function;
import java.util.jar.JarFile;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.stream.Stream;

/**
 * Build EXE.bat's source archives and its check of the built image (CR1-J): the packaging JDK
 * checked against the pins, the complete corresponding sources fetched once into a cache outside
 * git and staged beside the exe, and the finished image held to every notice, terms file and
 * archive it must carry before anything is zipped.
 *
 *     java -cp target\CityBuilderSim-1.0-SNAPSHOT-executable.jar ham.citybuildersim.tools.Packaging jdk    <JDK folder>
 *     java -cp ...                                               ham.citybuildersim.tools.Packaging fetch  <cache folder>
 *     java -cp ...                                               ham.citybuildersim.tools.Packaging stage  <cache folder> <image folder>
 *     java -cp ...                                               ham.citybuildersim.tools.Packaging verify <image folder>
 *     java -cp ...                                               ham.citybuildersim.tools.Packaging jmods  <cache folder> <jmods folder>
 *     java -cp ...                                               ham.citybuildersim.tools.Packaging sign     <settings file> <image folder>
 *     java -cp ...                                               ham.citybuildersim.tools.Packaging unsigned <settings file> <image folder>
 *
 * Each exits 0 when all is well and 1, after a plain sentence for each lack, when not. The pins
 * are the jar's copy of tools/credits/source-archives.properties, the same the Credits page reads.
 *
 * WHY THIS EXISTS. The sold exe carried Oracle's runtime under the No-Fee Terms, which bar fees for
 * a product bundled with it, and OpenJFX under the GPL, whose section 3 asks for the complete
 * source to go with the binaries; the libraries' notices reached the Credits page (CR1-L) but the
 * runtime's, the source and Microsoft's terms for the C runtime files did not (CR1-J). A step in a
 * batch file that copies an archive fails silently, so the build ends in this check, which
 * PackagingCheck holds on fixtures: a missing archive, a changed one, a lost notice or a runtime
 * from another vendor each stop the build before the zip.
 */
public final class Packaging {

    private Packaging() { }

    /** A file name that is one of Microsoft's C or C++ runtime libraries, by its family's name. */
    public static final Pattern MICROSOFT_DLL = Pattern.compile("(?i)(?:msvcp|vcruntime|ucrtbase|api-ms-win-|concrt|vccorlib|vcomp|mfc)[^/\\\\]*\\.dll");

    /** The Microsoft files tools/credits/microsoft/NOTICE.txt names and whose terms were audited; another needs a new audit. */
    public static final Pattern MICROSOFT_COVERED = Pattern.compile("(?i)(?:msvcp140(?:_[12])?|vcruntime140(?:_1)?|ucrtbase|api-ms-win-[a-z0-9-]+)\\.dll");

    /** The JavaFX modules the runtime must hold (SIGN1): the three pom.xml names and the two they require. */
    public static final List<String> JAVAFX_MODULES = List.of("javafx.base", "javafx.graphics", "javafx.controls", "javafx.fxml", "javafx.media");

    /** Where Build EXE.bat looks for the signing settings when CBS_SIGNING names no other file (SIGN1): outside the repository. */
    public static final String SIGNING_SETTINGS = "%USERPROFILE%\\Tools\\CityBuilderSim-signing\\signing.txt";

    /** The one line a build without signing settings prints, and goes on (SIGN1). */
    public static final String SIGNING_SKIPPED = "signing skipped: no Artifact Signing settings";

    /** The settings the signing step needs, each a "key=value" line of the settings file. */
    public static final List<String> SIGNING_KEYS = List.of("signtool", "dlib", "metadata", "timestamp");

    /** Files one signtool call signs, so its command line stays far under Windows' 32,767 characters. */
    public static final int SIGN_BATCH = 20;

    /** The words that open the GNU GPL, version 2, as OpenJDK's legal/java.base/LICENSE carries it. */
    public static final String GPL2 = "Version 2, June 1991";

    /** The words that mark Oracle's No-Fee Terms and Conditions, which bar the sold game; a runtime carrying them is refused. */
    public static final String NFTC = "No-Fee Terms and Conditions";

    /** The README written beside the archives. */
    public static final String README = "README.txt";

    /** How a check reads what is inside the built binaries; PackagingCheck's fixtures replace it. */
    public record Probes(Function<Path, Set<String>> runtimeStrings, Function<Path, String> fxVersion) { }

    /** The real probes: the runtime's java.base version constants, and the jar's OpenJFX build. */
    public static final Probes REAL = new Probes(Packaging::runtimeStrings, Packaging::fxVersion);

    public static void main(String[] args) throws Exception {
        String command = args.length == 0 ? "" : args[0];
        Properties pins = pins();
        List<String> problems = new ArrayList<>();
        switch (command) {
            case "jdk" -> { need(args, 2); problems = checkJdk(Path.of(args[1]), pins); }
            case "fetch" -> { need(args, 2); problems = fetch(Path.of(args[1]), pins); }
            case "stage" -> { need(args, 3); problems = stage(Path.of(args[1]), Path.of(args[2]), pins, Packaging::credit); }
            case "verify" -> { need(args, 2); problems = verify(Path.of(args[1]), pins, Packaging::credit, REAL); }
            case "jmods" -> { need(args, 3); problems = jmods(Path.of(args[1]), Path.of(args[2]), pins); }
            case "sign" -> { need(args, 3); System.exit(sign(Path.of(args[1]), Path.of(args[2]), Packaging::run, System.out)); }
            case "unsigned" -> { need(args, 3); System.exit(unsigned(Path.of(args[1]), Path.of(args[2]), System.out)); }
            default -> {
                System.out.println("usage: Packaging jdk <JDK> | fetch <cache> | stage <cache> <image> | verify <image>"
                        + " | jmods <cache> <folder> | sign <settings> <image> | unsigned <settings> <image>");
                System.exit(2);
            }
        }
        for (String p : problems) System.out.println("  " + p);
        if (!problems.isEmpty()) System.out.println("Packaging " + command + ": " + problems.size() + " problem" + (problems.size() == 1 ? "" : "s") + ".");
        else System.out.println("Packaging " + command + ": all in place.");
        System.exit(problems.isEmpty() ? 0 : 1);
    }

    private static void need(String[] args, int n) {
        if (args.length < n) {
            System.out.println("Packaging " + args[0] + ": missing an argument");
            System.exit(2);
        }
    }

    /** The jar's pins; the build stops without them. */
    public static Properties pins() {
        String text = credit(Credits.SOURCE_PINS);
        if (text == null) {
            System.out.println("Packaging: the jar carries no " + Credits.SOURCE_PINS + " - rebuild the project.");
            System.exit(1);
        }
        return Credits.properties(text);
    }

    /** A credits text from this jar, as the Credits page reads it; null when the jar lacks it. */
    public static String credit(String resource) {
        try (InputStream in = Packaging.class.getResourceAsStream(resource)) {
            return in == null ? null : new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return null;
        }
    }

    /** The classpath texts the folder beside the exe carries, as legal/ followed by their path under credits/. */
    public static List<String> legalFiles() {
        List<String> out = new ArrayList<>();
        out.add(Credits.LUCIDE);
        out.add(Credits.GSON);
        out.add(Credits.EJML);
        out.add(Credits.SCIPY);
        out.addAll(Credits.OPENJFX_FILES);
        out.addAll(Credits.MICROSOFT_FILES);
        out.add("/credits/sources.properties");
        out.add(Credits.SOURCE_PINS);
        return out;
    }

    /** The attribution files beside the data, each with the jar's copy it must equal (Build EXE.bat copies them). */
    public static final Map<String, String> DATA_NOTICES = Map.of(
            "data/earth-2-ATTRIBUTION.txt", Credits.EARTH,
            "data/world-ATTRIBUTION.txt", Credits.NATIONS);

    /* ----- the packaging JDK ----- */

    /** A release file's KEY="value" lines. */
    public static Map<String, String> release(Path file) throws IOException {
        Map<String, String> out = new LinkedHashMap<>();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            int eq = line.indexOf('=');
            if (eq <= 0) continue;
            String value = line.substring(eq + 1).trim();
            if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) value = value.substring(1, value.length() - 1);
            out.put(line.substring(0, eq).trim(), value);
        }
        return out;
    }

    /** The packaging JDK is the one whose source the pins name: vendor, vendor version and Java version, exactly. */
    public static List<String> checkJdk(Path jdk, Properties pins) throws IOException {
        List<String> problems = new ArrayList<>();
        Path file = jdk.resolve("release");
        if (!Files.isRegularFile(file)) {
            problems.add(jdk + " has no release file, so it is not a JDK this build can name.");
            return problems;
        }
        Map<String, String> release = release(file);
        expect(problems, "its IMPLEMENTOR", release.get("IMPLEMENTOR"), pins.getProperty("runtime.implementor"));
        expect(problems, "its IMPLEMENTOR_VERSION", release.get("IMPLEMENTOR_VERSION"), pins.getProperty("runtime.vendorVersion"));
        expect(problems, "its JAVA_VERSION", release.get("JAVA_VERSION"), pins.getProperty("runtime.javaVersion"));
        // The scripts that built it (the CR1-J review): the temurin-build commit its release file names.
        expect(problems, "its BUILD_SOURCE", release.get("BUILD_SOURCE"), "git:" + pins.getProperty("build.version"));
        expect(problems, "its BUILD_SOURCE_REPO", release.get("BUILD_SOURCE_REPO"), pins.getProperty("build.repo"));
        if (!problems.isEmpty()) problems.add("The source archives pinned in tools/credits/source-archives.properties are for "
                + pins.getProperty("runtime.vendorVersion") + ": package with that JDK, or pin the source archives of this one.");
        problems.addAll(pinProblems(pins));
        return problems;
    }

    /**
     * The pins agree with themselves: each archive's file and URL name its version (a "+" written
     * "_" in a file name, "%2B" in a URL), and the runtime's vendor and Java versions are its
     * version's. A version bumped alone, the file and URL left behind, is a problem (the CR1-J review).
     */
    public static List<String> pinProblems(Properties pins) {
        List<String> problems = new ArrayList<>();
        for (String a : pinnedFiles(pins)) {
            String v = pins.getProperty(a + ".version", ""), file = pins.getProperty(a + ".file", ""), url = pins.getProperty(a + ".url", "");
            if (v.isBlank()) { problems.add("the pins give " + a + " no version."); continue; }
            if (!file.contains(v) && !file.contains(v.replace('+', '_')))
                problems.add("the pinned " + a + ".file, " + file + ", does not name its version " + v + ".");
            if (!url.contains(v.replace("+", "%2B")))
                problems.add("the pinned " + a + ".url, " + url + ", does not name its version " + v + ".");
        }
        String version = pins.getProperty("runtime.version", "");
        if (!pins.getProperty("runtime.vendorVersion", "").endsWith("-" + version))
            problems.add("the pinned runtime.vendorVersion, " + pins.getProperty("runtime.vendorVersion") + ", is not runtime.version " + version + "'s.");
        if (!version.startsWith(pins.getProperty("runtime.javaVersion", "?") + "+"))
            problems.add("the pinned runtime.javaVersion, " + pins.getProperty("runtime.javaVersion") + ", is not runtime.version " + version + "'s.");
        return problems;
    }

    private static void expect(List<String> problems, String what, String got, String want) {
        if (want == null || !want.equals(got)) problems.add(what + " is " + (got == null ? "absent" : "\"" + got + "\"") + ", not \"" + want + "\".");
    }

    /* ----- the archives ----- */

    /** The archives, then the inputs (SIGN1): every file the pins fetch and check. */
    public static List<String> pinnedFiles(Properties pins) {
        List<String> out = new ArrayList<>(Credits.archives(pins));
        out.addAll(Credits.inputs(pins));
        return out;
    }

    /** A file's SHA-256 in lower-case hex, read as a stream. */
    public static String sha256(Path file) throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[1 << 16];
            for (int n; (n = in.read(buffer)) > 0; ) md.update(buffer, 0, n);
            return HexFormat.of().formatHex(md.digest());
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** True when the file is there and its SHA-256 is the pin's. */
    public static boolean pinned(Path file, String sha) throws IOException {
        return Files.isRegularFile(file) && sha256(file).equalsIgnoreCase(sha);
    }

    /** Fetches each pinned archive and input the cache lacks or holds changed, through the system's proxy settings; a download whose hash differs is thrown away. */
    public static List<String> fetch(Path cache, Properties pins) throws IOException {
        List<String> problems = new ArrayList<>();
        Files.createDirectories(cache);
        HttpClient http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.ALWAYS)
                .proxy(ProxySelector.getDefault()).connectTimeout(Duration.ofSeconds(30)).build();
        for (String a : pinnedFiles(pins)) {
            String name = pins.getProperty(a + ".file"), sha = pins.getProperty(a + ".sha256"), url = pins.getProperty(a + ".url");
            Path file = cache.resolve(name);
            if (pinned(file, sha)) {
                System.out.println("  " + name + " is in place in " + cache + ".");
                continue;
            }
            Path part = cache.resolve(name + ".download");
            System.out.println("  " + name + (Files.exists(file) ? " differs from its pin, so it is fetched again" : " is fetched") + " from " + url + " ...");
            try {
                HttpResponse<Path> response = http.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofMinutes(30)).build(),
                        HttpResponse.BodyHandlers.ofFile(part));
                if (response.statusCode() != 200) {
                    problems.add(name + " could not be fetched: the server answered " + response.statusCode() + ".");
                } else if (!pinned(part, sha)) {
                    problems.add(name + " was fetched but its SHA-256 is " + sha256(part) + ", not the pinned " + sha + ", so it was thrown away.");
                } else {
                    Files.move(part, file, StandardCopyOption.REPLACE_EXISTING);
                    System.out.println("  " + name + " is in place, " + Files.size(file) / 1_000_000 + " MB.");
                }
            } catch (IOException | InterruptedException e) {
                problems.add(name + " could not be fetched (" + e + "); put it in " + cache + " by hand from " + url + ".");
            } finally {
                Files.deleteIfExists(part);
            }
        }
        return problems;
    }

    /**
     * Copies each pinned archive from the cache into the image's source folder with the README, and
     * the jar's legal texts into its legal folder; an archive missing from the cache or changed there
     * is a problem, and nothing is copied for it.
     */
    public static List<String> stage(Path cache, Path image, Properties pins, Function<String, String> credits) throws IOException {
        List<String> problems = new ArrayList<>();
        Path source = image.resolve(Credits.SOURCE_FOLDER);
        Files.createDirectories(source);
        for (String a : Credits.archives(pins)) {
            String name = pins.getProperty(a + ".file");
            Path file = cache.resolve(name);
            if (!Files.isRegularFile(file)) { problems.add(name + " is not in " + cache + ": run Packaging fetch first."); continue; }
            if (!pinned(file, pins.getProperty(a + ".sha256"))) { problems.add(name + " in " + cache + " differs from its pin."); continue; }
            Files.copy(file, source.resolve(name), StandardCopyOption.REPLACE_EXISTING);
        }
        Files.writeString(source.resolve(README), Credits.sourceReadme(pins), StandardCharsets.UTF_8);
        for (String resource : legalFiles()) {
            String text = credits.apply(resource);
            if (text == null) { problems.add("the jar lacks " + resource + "."); continue; }
            Path to = image.resolve(Credits.LEGAL_FOLDER).resolve(resource.substring("/credits/".length()));
            Files.createDirectories(to.getParent());
            Files.writeString(to, text, StandardCharsets.UTF_8);
        }
        return problems;
    }

    /* ----- the check of the built image ----- */

    /**
     * Everything the image must carry before it is zipped: Temurin's runtime and its notices with
     * every reference inside its legal folder, no Oracle No-Fee Terms, Microsoft's terms for every
     * Microsoft library it carries, the libraries' and data's texts beside the exe as the jar holds
     * them, each pinned source archive unchanged with its README, and OpenJFX's build the archive's.
     */
    public static List<String> verify(Path image, Properties pins, Function<String, String> credits, Probes probes) throws IOException {
        List<String> problems = new ArrayList<>(pinProblems(pins));
        Path runtime = image.resolve("runtime");

        // The runtime: Temurin, the pinned version.
        Path releaseFile = runtime.resolve("release");
        if (!Files.isRegularFile(releaseFile)) {
            problems.add("runtime/release is not there.");
        } else {
            String version = release(releaseFile).get("JAVA_VERSION");
            if (!pins.getProperty("runtime.javaVersion", "").equals(version))
                problems.add("runtime/release says JAVA_VERSION " + version + ", not the pinned " + pins.getProperty("runtime.javaVersion") + ".");
        }
        Set<String> strings = probes.runtimeStrings().apply(runtime);
        for (String key : List.of("runtime.implementor", "runtime.vendorVersion")) {
            String want = pins.getProperty(key);
            if (strings == null || !strings.contains(want))
                problems.add("the runtime's java.base does not name \"" + want + "\" (" + key + "): it is not the runtime whose source is pinned.");
        }
        if (!Files.isRegularFile(runtime.resolve("NOTICE"))) problems.add("runtime/NOTICE, the runtime distribution's notice, is not there.");

        // SIGN1: JavaFX linked into the runtime, its DLLs in runtime/bin/javafx, where its loader looks first; else it
        // unpacks them from the jar into the player's .openjfx\cache at start-up, unsigned, and Smart App Control blocks them.
        String modules = Files.isRegularFile(releaseFile) ? release(releaseFile).getOrDefault("MODULES", "") : "";
        for (String m : JAVAFX_MODULES) if (!List.of(modules.split(" ")).contains(m))
            problems.add("runtime/release's MODULES lacks " + m + ": jlink the pinned jmods, or JavaFX unpacks its DLLs into the player's folder.");
        if (!Files.isRegularFile(runtime.resolve("bin").resolve("javafx").resolve("glass.dll")))
            problems.add("runtime/bin/javafx/glass.dll is not there: JavaFX's DLLs are not inside the image.");

        // Its legal folder, whole, every reference inside it, under the GPL.
        List<String> legalProblems = new ArrayList<>();
        List<Credits.LegalFile> legal = Credits.runtimeLegal(runtime, legalProblems);
        for (String p : legalProblems) problems.add("runtime notices: " + p);
        if (legal != null) {
            Credits.LegalFile licence = legal.stream().filter(f -> f.name().equals("legal/java.base/LICENSE")).findFirst().orElse(null);
            if (licence == null) problems.add("runtime/legal/java.base/LICENSE is not there.");
            else if (!licence.text().contains(GPL2)) problems.add("runtime/legal/java.base/LICENSE is not the GNU GPL, version 2.");
            for (Credits.LegalFile f : legal) if (f.text().contains(NFTC)) problems.add("runtime/" + f.name() + " carries Oracle's " + NFTC + ", which bar a sold game.");
        }

        // Microsoft's libraries: each one carried is one the notice names.
        List<String> microsoft = microsoftLibraries(image, problems);
        for (String dll : microsoft) {
            String name = dll.substring(dll.lastIndexOf('/') + 1);
            if (!MICROSOFT_COVERED.matcher(name).matches())
                problems.add(dll + " is a Microsoft library the notice does not name: audit its terms and add it to tools/credits/microsoft.");
        }

        // The texts beside the exe, each as the jar holds it.
        for (String resource : legalFiles()) {
            String want = credits.apply(resource);
            Path file = image.resolve(Credits.LEGAL_FOLDER).resolve(resource.substring("/credits/".length()));
            same(problems, image, file, want, resource);
        }
        for (Map.Entry<String, String> e : DATA_NOTICES.entrySet()) same(problems, image, image.resolve(e.getKey()), credits.apply(e.getValue()), e.getValue());

        // The source archives, unchanged, and their README.
        Path source = image.resolve(Credits.SOURCE_FOLDER);
        for (String a : Credits.archives(pins)) {
            String name = pins.getProperty(a + ".file");
            Path file = source.resolve(name);
            if (!Files.isRegularFile(file)) problems.add(Credits.SOURCE_FOLDER + "/" + name + " is not there: no build ships without its source.");
            else if (!pinned(file, pins.getProperty(a + ".sha256"))) problems.add(Credits.SOURCE_FOLDER + "/" + name + " differs from its pinned SHA-256.");
        }
        if (Credits.archives(pins).isEmpty()) problems.add("the pins name no source archive.");
        same(problems, image, source.resolve(README), Credits.sourceReadme(pins), "the README the pins make");

        // OpenJFX's build in the jar is the one whose source is pinned.
        List<Path> jars = new ArrayList<>();
        Path app = image.resolve("app");
        if (Files.isDirectory(app)) try (Stream<Path> s = Files.list(app)) { s.filter(p -> p.toString().endsWith(".jar")).forEach(jars::add); }
        if (jars.size() != 1) problems.add("app/ holds " + jars.size() + " jars, not the game's one.");
        else {
            String fx = probes.fxVersion().apply(jars.get(0));
            if (!pins.getProperty("openjfx.version", "").equals(fx))
                problems.add("the jar's OpenJFX is build " + fx + ", not the pinned " + pins.getProperty("openjfx.version") + " whose source ships.");
        }
        return problems;
    }

    /** A file beside the exe holds the jar's text exactly. */
    private static void same(List<String> problems, Path image, Path file, String want, String what) throws IOException {
        String name = image.relativize(file).toString().replace('\\', '/');
        if (want == null) problems.add("the jar lacks " + what + ", so " + name + " cannot be checked.");
        else if (!Files.isRegularFile(file)) problems.add(name + " is not there.");
        else if (!Files.readString(file, StandardCharsets.UTF_8).equals(want)) problems.add(name + " differs from " + what + ".");
    }

    /** Microsoft's libraries the image carries: in the runtime's bin, and inside the game's jar. */
    public static List<String> microsoftLibraries(Path image) throws IOException {
        return microsoftLibraries(image, new ArrayList<>());
    }

    /** The same, a jar that cannot be opened named in {@code problems}: its libraries cannot be seen, so the image is not fit. */
    public static List<String> microsoftLibraries(Path image, List<String> problems) throws IOException {
        List<String> out = new ArrayList<>();
        Path bin = image.resolve("runtime").resolve("bin");
        if (Files.isDirectory(bin)) try (Stream<Path> s = Files.walk(bin)) {
            s.filter(Files::isRegularFile).filter(p -> MICROSOFT_DLL.matcher(p.getFileName().toString()).matches())
                    .forEach(p -> out.add("runtime/" + image.resolve("runtime").relativize(p).toString().replace('\\', '/')));
        }
        Path app = image.resolve("app");
        if (Files.isDirectory(app)) try (Stream<Path> s = Files.list(app)) {
            for (Path jar : s.filter(p -> p.toString().endsWith(".jar")).toList()) {
                try (JarFile j = new JarFile(jar.toFile())) {
                    j.stream().map(e -> e.getName()).filter(n -> MICROSOFT_DLL.matcher(n.substring(n.lastIndexOf('/') + 1)).matches())
                            .forEach(n -> out.add("app/" + jar.getFileName() + "!/" + n));
                } catch (IOException e) {
                    problems.add("app/" + jar.getFileName() + " cannot be opened (" + e.getMessage() + "), so the Microsoft libraries in it cannot be checked.");
                }
            }
        }
        return out;
    }

    /* ===== SIGN1 (Jerus, 2026-12-16): JavaFX inside the image, and every exe and dll signed =====
     * Smart App Control blocked the demo on a Windows 11 PC (0x11C7): it blocks exe and dll files that
     * carry no signature it trusts. The launcher was the image's one unsigned file, and JavaFX unpacked
     * its own DLLs, unsigned, into the player's .openjfx\cache at every start-up. Now its jmods are
     * linked into the runtime, the build signs what is unsigned through Azure Artifact Signing once its
     * settings exist, and the check after it names every file still unsigned. */

    /** Extracts the pinned jmods archive's .jmod files from the cache into the folder, flat, for jlink's --module-path; a missing or changed archive is a problem. */
    public static List<String> jmods(Path cache, Path folder, Properties pins) throws IOException {
        List<String> problems = new ArrayList<>();
        if (!Credits.inputs(pins).contains("jmods")) return List.of("the pins name no jmods input.");
        String name = pins.getProperty("jmods.file");
        Path zip = cache.resolve(name);
        if (!Files.isRegularFile(zip)) return List.of(name + " is not in " + cache + ": run Packaging fetch first.");
        if (!pinned(zip, pins.getProperty("jmods.sha256"))) return List.of(name + " in " + cache + " differs from its pin.");
        Files.createDirectories(folder);
        int n = 0;
        try (ZipFile z = new ZipFile(zip.toFile())) {
            for (ZipEntry e : java.util.Collections.list(z.entries())) {
                if (e.isDirectory() || !e.getName().endsWith(".jmod")) continue;
                // The base name alone, so no entry writes outside the folder.
                try (InputStream in = z.getInputStream(e)) {
                    Files.copy(in, folder.resolve(e.getName().substring(e.getName().lastIndexOf('/') + 1)), StandardCopyOption.REPLACE_EXISTING);
                }
                n++;
            }
        }
        if (n == 0) problems.add(name + " holds no jmod.");
        else System.out.println("  " + n + " jmods from " + name + " in " + folder + ".");
        return problems;
    }

    /**
     * True when the file is a Windows executable or library whose PE header's certificate table (data
     * directory 4) holds a PKCS #7 Authenticode signature, WIN_CERT_TYPE_PKCS_SIGNED_DATA; false for any
     * other file, a table that is empty or runs past the file's end. Whether the signature is still
     * good is signtool's and Windows' to say; nothing here edits a file after it is signed.
     */
    public static boolean signed(Path file) throws IOException {
        try (FileChannel ch = FileChannel.open(file)) {
            long size = ch.size();
            ByteBuffer dos = read(ch, 0, 64, size);
            if (dos == null || dos.getShort(0) != 0x5A4D) return false;                     // "MZ"
            long pe = Integer.toUnsignedLong(dos.getInt(0x3C));
            ByteBuffer coff = read(ch, pe, 24, size);
            if (coff == null || coff.getInt(0) != 0x00004550) return false;                 // "PE\0\0"
            int optional = Short.toUnsignedInt(coff.getShort(20));
            ByteBuffer opt = read(ch, pe + 24, optional, size);
            if (opt == null || optional < 2) return false;
            int magic = Short.toUnsignedInt(opt.getShort(0));
            int dirs = magic == 0x20B ? 112 : magic == 0x10B ? 96 : -1;                    // PE32+ or PE32
            if (dirs < 0 || dirs + 5 * 8 > optional || opt.getInt(dirs - 4) <= 4) return false;
            long at = Integer.toUnsignedLong(opt.getInt(dirs + 32)), length = Integer.toUnsignedLong(opt.getInt(dirs + 36));
            if (at == 0 || length < 8 || at + length > size) return false;
            ByteBuffer cert = read(ch, at, 8, size);
            long certLength = Integer.toUnsignedLong(cert.getInt(0));
            return certLength >= 8 && certLength <= length && cert.getShort(6) == 0x0002;
        }
    }

    private static ByteBuffer read(FileChannel ch, long at, int n, long size) throws IOException {
        if (at < 0 || at + n > size) return null;
        ByteBuffer b = ByteBuffer.allocate(n).order(ByteOrder.LITTLE_ENDIAN);
        while (b.hasRemaining()) if (ch.read(b, at + b.position()) < 0) return null;
        return b;
    }

    /** Every exe and dll under the image with no signature, as paths under it with '/', in order. */
    public static List<String> unsignedFiles(Path image) throws IOException {
        List<String> out = new ArrayList<>();
        try (Stream<Path> s = Files.walk(image)) {
            for (Path p : s.filter(Files::isRegularFile).filter(Packaging::executable).sorted().toList())
                if (!signed(p)) out.add(image.relativize(p).toString().replace('\\', '/'));
        }
        return out;
    }

    private static boolean executable(Path p) {
        String n = p.getFileName().toString().toLowerCase(java.util.Locale.ROOT);
        return n.endsWith(".exe") || n.endsWith(".dll");
    }

    /**
     * The signing settings: one "key=value" line each for SIGNING_KEYS, read as written, so a Windows
     * path needs no escaping; "#" opens a comment line. Null when the file is not there, which is a
     * build before Jerus's Artifact Signing account exists. A file that is there but lacks a key, names
     * a file that is not there or a timestamp that is not an http address adds a problem: once the file
     * exists, signing is configured, and a build that cannot sign stops. So does a dlib that is not a
     * DLL for signtool's own machine, or metadata without its three fields: signtool, its dlib not
     * loaded, falls back to the Windows certificate store, and with one code-signing certificate there
     * would sign the game with it (SIGN1, a real signtool and a text file for a dlib: it went to the store).
     */
    public static Map<String, String> signing(Path settings, List<String> problems) throws IOException {
        if (!Files.isRegularFile(settings)) return null;
        Map<String, String> out = new LinkedHashMap<>();
        for (String line : Files.readAllLines(settings, StandardCharsets.UTF_8)) {
            String t = line.strip();
            int eq = t.indexOf('=');
            if (t.isEmpty() || t.startsWith("#") || eq <= 0) continue;
            String value = t.substring(eq + 1).strip();
            if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) value = value.substring(1, value.length() - 1);
            out.put(t.substring(0, eq).strip(), value);
        }
        for (String key : SIGNING_KEYS) {
            String v = out.get(key);
            if (v == null || v.isBlank()) problems.add(settings + " gives no " + key + ".");
            else if (!key.equals("timestamp") && !isFile(v)) problems.add(settings + "'s " + key + ", " + v + ", is not there.");
            else if (key.equals("timestamp") && !v.matches("https?://\\S+")) problems.add(settings + "'s timestamp, " + v + ", is not an http address.");
        }
        if (problems.isEmpty()) {
            int[] tool = peHeader(Path.of(out.get("signtool"))), dlib = peHeader(Path.of(out.get("dlib")));
            if (tool == null) problems.add(settings + "'s signtool, " + out.get("signtool") + ", is not a Windows program.");
            else if (dlib == null || (dlib[1] & 0x2000) == 0 || dlib[0] != tool[0])
                problems.add(settings + "'s dlib, " + out.get("dlib") + ", is not a DLL for signtool's machine: take the x64 dlib with the x64 signtool.");
            String metadata = Files.readString(Path.of(out.get("metadata")), StandardCharsets.UTF_8);
            for (String field : METADATA_FIELDS)
                if (!Pattern.compile("\"" + field + "\"\\s*:\\s*\"[^\"]+\"").matcher(metadata).find())
                    problems.add(settings + "'s metadata, " + out.get("metadata") + ", gives no \"" + field + "\".");
        }
        return out;
    }

    /** The fields Artifact Signing's metadata json must give; CorrelationId and ExcludeCredentials are its own business. */
    public static final List<String> METADATA_FIELDS = List.of("Endpoint", "CodeSigningAccountName", "CertificateProfileName");

    /** A PE file's COFF machine and characteristics, or null when the file is not one. */
    public static int[] peHeader(Path file) throws IOException {
        try (FileChannel ch = FileChannel.open(file)) {
            long size = ch.size();
            ByteBuffer dos = read(ch, 0, 64, size);
            if (dos == null || dos.getShort(0) != 0x5A4D) return null;
            ByteBuffer coff = read(ch, Integer.toUnsignedLong(dos.getInt(0x3C)), 24, size);
            if (coff == null || coff.getInt(0) != 0x00004550) return null;
            return new int[] {Short.toUnsignedInt(coff.getShort(4)), Short.toUnsignedInt(coff.getShort(22))};
        }
    }

    /** True when the text names a file that is there; a text that is no path at all (a control character) is not. */
    private static boolean isFile(String path) {
        try {
            return Files.isRegularFile(Path.of(path));
        } catch (java.nio.file.InvalidPathException e) {
            return false;
        }
    }

    /**
     * The signtool command that signs these files through Artifact Signing, SHA-256 with an RFC 3161
     * timestamp: the switches of Microsoft's page, learn.microsoft.com/azure/artifact-signing/how-to-signing-integrations
     * (read 2026-12-16), /debug among them, so a refused signing says why in the build's output.
     */
    public static List<String> signCommand(Map<String, String> s, List<String> files) {
        List<String> cmd = new ArrayList<>(List.of(s.get("signtool"), "sign", "/v", "/debug", "/fd", "SHA256", "/tr", s.get("timestamp"), "/td", "SHA256",
                "/dlib", s.get("dlib"), "/dmdf", s.get("metadata")));
        cmd.addAll(files);
        return cmd;
    }

    /**
     * Signs every unsigned exe and dll in the image, SIGN_BATCH to a signtool call; a file that carries
     * a signature (Temurin's, Microsoft's) keeps it, untouched. Without settings it prints SIGNING_SKIPPED
     * and returns 0, so the build goes on unsigned. 1 when the settings are faulty or signtool fails.
     */
    public static int sign(Path settings, Path image, Function<List<String>, Integer> signtool, PrintStream out) throws IOException {
        List<String> problems = new ArrayList<>();
        Map<String, String> s = signing(settings, problems);
        if (s == null) {
            out.println(SIGNING_SKIPPED + " in " + settings);
            return 0;
        }
        for (String p : problems) out.println("  " + p);
        if (!problems.isEmpty()) {
            out.println("Packaging sign: the settings cannot sign, so no build.");
            return 1;
        }
        List<String> files = unsignedFiles(image);
        out.println("  signing " + files.size() + " unsigned exe and dll file" + (files.size() == 1 ? "" : "s") + " through Artifact Signing...");
        for (int i = 0; i < files.size(); i += SIGN_BATCH) {
            List<String> batch = files.subList(i, Math.min(files.size(), i + SIGN_BATCH)).stream().map(f -> image.resolve(f).toString()).toList();
            int exit = signtool.apply(signCommand(s, batch));
            if (exit != 0) {
                out.println("Packaging sign: signtool failed (exit " + exit + ") on " + batch.size() + " files from " + files.get(i) + ", so no build.");
                return 1;
            }
        }
        out.println("Packaging sign: " + files.size() + " signed.");
        return 0;
    }

    /** Runs a command with its output on the console, and returns its exit code. */
    static int run(List<String> command) {
        try {
            return new ProcessBuilder(command).inheritIO().start().waitFor();
        } catch (IOException e) {
            System.out.println("  " + command.get(0) + " could not be started: " + e.getMessage());
            return -1;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return -1;
        }
    }

    /**
     * The check after the signing step: names every exe and dll in the image without a signature, and
     * their count; 1, the image not fit, only when the settings file exists (signing is configured)
     * and a file is left unsigned. Without it the list is the build's report, and the build goes on.
     */
    public static int unsigned(Path settings, Path image, PrintStream out) throws IOException {
        List<String> files = unsignedFiles(image);
        long all;
        try (Stream<Path> s = Files.walk(image)) { all = s.filter(Files::isRegularFile).filter(Packaging::executable).count(); }
        for (String f : files) out.println("  unsigned: " + f);
        boolean configured = Files.isRegularFile(settings);
        if (files.isEmpty()) out.println("Packaging unsigned: all " + all + " exe and dll files are signed.");
        else out.println("Packaging unsigned: " + files.size() + " of " + all + " exe and dll files carry no signature; "
                + (configured ? "signing is configured, so the image is not fit." : "signing is not configured, so the build goes on."));
        return configured && !files.isEmpty() ? 1 : 0;
    }

    /* ----- the probes ----- */

    /**
     * The string constants of java.lang.VersionProps in a runtime image's java.base, read through
     * that image's own jrt file system: its vendor ("Eclipse Adoptium") and vendor version
     * ("Temurin-21.0.13+9") among them. The image's release file names neither, since jlink writes
     * only JAVA_VERSION and MODULES there. Null when the image cannot be read.
     */
    public static Set<String> runtimeStrings(Path runtime) {
        try (FileSystem fs = FileSystems.newFileSystem(URI.create("jrt:/"), Map.of("java.home", runtime.toAbsolutePath().toString()))) {
            return constants(Files.readAllBytes(fs.getPath("/modules/java.base/java/lang/VersionProps.class")));
        } catch (Exception e) {
            System.out.println("  the runtime at " + runtime + " could not be read: " + e);
            return null;
        }
    }

    /** A class file's UTF-8 constants. */
    public static Set<String> constants(byte[] classFile) throws IOException {
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(classFile));
        if (in.readInt() != 0xCAFEBABE) throw new IOException("not a class file");
        in.readUnsignedShort();
        in.readUnsignedShort();
        int count = in.readUnsignedShort();
        Set<String> out = new LinkedHashSet<>();
        for (int i = 1; i < count; i++) {
            int tag = in.readUnsignedByte();
            switch (tag) {
                case 1 -> out.add(in.readUTF());
                case 3, 4 -> in.readInt();
                case 5, 6 -> { in.readLong(); i++; }
                case 7, 8, 16, 19, 20 -> in.readUnsignedShort();
                case 9, 10, 11, 12, 17, 18 -> in.readInt();
                case 15 -> { in.readUnsignedByte(); in.readUnsignedShort(); }
                default -> throw new IOException("constant tag " + tag);
            }
        }
        return out;
    }

    /** OpenJFX's build in a jar, as its own VersionInfo says ("21+31"); null when the jar has none. */
    public static String fxVersion(Path jar) {
        try (URLClassLoader loader = new URLClassLoader(new URL[] {jar.toUri().toURL()}, null)) {
            Class<?> c = Class.forName("com.sun.javafx.runtime.VersionInfo", true, loader);
            return (String) c.getMethod("getRuntimeVersion").invoke(null);
        } catch (Exception | LinkageError e) {
            System.out.println("  OpenJFX's build in " + jar + " could not be read: " + e);
            return null;
        }
    }
}
