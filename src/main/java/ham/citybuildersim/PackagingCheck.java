package ham.citybuildersim;

import ham.citybuildersim.tools.Packaging;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.function.Function;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPathFactory;

/**
 * The built image carries Temurin's runtime with its notices, Microsoft's terms for the C runtime
 * files, the libraries' texts and the complete corresponding source archives, unchanged, and a
 * build that lacks any of them stops before the zip (CR1-J).
 *
 * WHY THIS EXISTS. The sold exe shipped Oracle's runtime, whose No-Fee Terms bar fees for a product
 * bundled with it, and OpenJFX's binaries without the source GPL v2 section 3 asks for. Jerus chose
 * (2026-11-17) Temurin and the source archives beside the exe. Build EXE.bat's copy steps fail
 * silently, so the build ends in tools.Packaging's check; this harness holds that check to fixture
 * images that cause each failure, holds the pins to the binaries the build ships, and holds the
 * batch file to the order that makes the check a gate. No network: a fetch is tried only from an
 * address that refuses it.
 *
 * What it has to prove:
 *
 *   1. A COMPLETE IMAGE PASSES. Staged from a cache holding every pinned archive, with Temurin's
 *      runtime and notices, the check finds nothing.
 *   2. A MISSING OR CHANGED SOURCE ARCHIVE STOPS THE BUILD. Gone from the image, changed in it,
 *      absent from or changed in the cache, or unfetchable: each is a problem naming the archive,
 *      and a failed fetch leaves no partial file.
 *   3. A LOST NOTICE OR TERMS FILE STOPS THE BUILD. Microsoft's notice or terms, a library's
 *      licence changed, a data attribution, the runtime's NOTICE, the README, a dangling
 *      "Please see" in the runtime's legal folder: each is a problem.
 *   4. A RUNTIME THAT IS NOT THE PINNED TEMURIN STOPS THE BUILD. Another vendor or version, Oracle's
 *      No-Fee Terms, a non-GPL java.base licence, another OpenJFX build, a Microsoft library the
 *      notice does not name.
 *   5. THE PACKAGING JDK IS HELD TO THE PINS: vendor, vendor version and Java version, exactly, and
 *      the temurin-build commit its release file names (BUILD_SOURCE), whose archive ships too.
 *   6. THE PINS ARE THE SHIPPED BINARIES', AND AGREE WITH THEMSELVES. OpenJFX's pinned build is the
 *      one in the dependency jars, pom.xml's version; the probes read the vendor from a real
 *      runtime; each archive's file and URL name its version, so a version bumped alone fails.
 *   7. BUILD EXE.BAT NAMES ITS JDK AND CHECKS THE IMAGE BEFORE THE ZIP. No jpackage from PATH or
 *      Program Files; Temurin's own jlink and jpackage; fetch before jpackage, stage and verify
 *      after it and before the zip; every stop from the runtime step on removes the image and this
 *      version's zip; no "if errorlevel"; the exe's copyright the game's; its jlink line the README's.
 *   8. SIGN1 (Jerus, 2026-12-16; Smart App Control blocked the unsigned demo). JavaFX's DLLs are
 *      inside the runtime, linked from the pinned jmods, or no build; a signature is read from the
 *      PE header, a real one and each way a table can be absent or false; every unsigned exe and
 *      dll is named, a stop only once the settings file exists; without it the signing step prints
 *      one line and goes on, with it signtool signs the unsigned alone, SHA-256 with a timestamp,
 *      and faulty settings or a failed signtool stop the build; the batch file signs after the
 *      image is checked and before the zip, its settings read from outside the repository.
 */
public class PackagingCheck {

    private static int fails;

    static void check(String label, boolean ok, String detail) {
        System.out.println((ok ? "  ok   " : "  FAIL ") + label + (detail == null || detail.isEmpty() ? "" : " - " + detail));
        if (!ok) fails++;
    }

    /** True when some problem contains every one of the words. */
    static boolean names(List<String> problems, String... words) {
        for (String p : problems) {
            boolean all = true;
            for (String w : words) if (!p.contains(w)) all = false;
            if (all) return true;
        }
        return false;
    }

    /** The jar's credits texts, as Build EXE.bat's java -cp reads them. */
    static final Function<String, String> CREDITS = Packaging::credit;

    /** Pins of two small fixture archives, the rest as the real pins have them. */
    static Properties fixturePins(Path cache) throws IOException {
        Properties real = Packaging.pins();
        Properties pins = new Properties();
        pins.putAll(real);
        for (String a : Credits.archives(real)) {
            Path file = cache.resolve(real.getProperty(a + ".file"));
            Files.writeString(file, "the " + a + " source, a fixture\n", StandardCharsets.UTF_8);
            pins.setProperty(a + ".sha256", Packaging.sha256(file));
            // An address that refuses the fetch, the real URL's path kept, so the URL still names its version.
            pins.setProperty(a + ".url", "http://127.0.0.1:9" + java.net.URI.create(real.getProperty(a + ".url")).getRawPath());
        }
        // SIGN1: the inputs too, each a zip of two jmods in a folder, a file that is not one, and an entry that climbs out.
        for (String a : Credits.inputs(real)) {
            Path file = cache.resolve(real.getProperty(a + ".file"));
            try (OutputStream out = Files.newOutputStream(file); java.util.zip.ZipOutputStream zip = new java.util.zip.ZipOutputStream(out)) {
                for (String entry : FIXTURE_ZIP) {
                    zip.putNextEntry(new java.util.zip.ZipEntry(entry));
                    zip.write(("the " + entry + " of " + a + ", a fixture\n").getBytes(StandardCharsets.UTF_8));
                    zip.closeEntry();
                }
            }
            pins.setProperty(a + ".sha256", Packaging.sha256(file));
            pins.setProperty(a + ".url", "http://127.0.0.1:9" + java.net.URI.create(real.getProperty(a + ".url")).getRawPath());
        }
        return pins;
    }

    /** The entries of a fixture input's zip: two jmods in the folder the real zip has, a text, and a jmod named to climb out. */
    static final List<String> FIXTURE_ZIP = List.of("javafx-jmods-21/javafx.base.jmod", "javafx-jmods-21/javafx.graphics.jmod",
            "javafx-jmods-21/README.txt", "../outside.jmod");

    /** Probes that say the runtime is the pinned Temurin and the jar's OpenJFX the pinned build. */
    static Packaging.Probes pinnedProbes(Properties pins) {
        return new Packaging.Probes(rt -> Set.of(pins.getProperty("runtime.implementor"), pins.getProperty("runtime.vendorVersion")),
                jar -> pins.getProperty("openjfx.version"));
    }

    /** An image as Build EXE.bat leaves it before staging: runtime, notices, legal folder, a jar, the data's credits. */
    static Path image(Properties pins) throws IOException {
        Path image = TempDirs.create("packaging-image");
        Path runtime = image.resolve("runtime");
        Files.createDirectories(runtime.resolve("bin"));
        Files.writeString(runtime.resolve("release"), "JAVA_VERSION=\"" + pins.getProperty("runtime.javaVersion") + "\"\nMODULES=\"java.base java.desktop "
                + String.join(" ", Packaging.JAVAFX_MODULES) + "\"\n");
        Files.createDirectories(runtime.resolve("bin").resolve("javafx"));
        Files.write(runtime.resolve("bin").resolve("javafx").resolve("glass.dll"), new byte[] {'M', 'Z'});
        Files.writeString(runtime.resolve("NOTICE"), "# Notices for Eclipse Temurin\n");
        Path base = runtime.resolve("legal").resolve("java.base");
        Path desktop = runtime.resolve("legal").resolve("java.desktop");
        Files.createDirectories(base);
        Files.createDirectories(desktop);
        Files.writeString(base.resolve("LICENSE"), CREDITS.apply(Credits.OPENJFX));
        Files.writeString(base.resolve("zlib.md"), "## zlib\n\nthe zlib licence\n");
        Files.writeString(desktop.resolve("LICENSE"), "Please see ..\\java.base\\LICENSE\r\n");
        Files.writeString(desktop.resolve("freetype.md"), "## FreeType\n");
        for (String dll : List.of("vcruntime140.dll", "vcruntime140_1.dll", "msvcp140.dll", "ucrtbase.dll", "api-ms-win-crt-runtime-l1-1-0.dll", "java.dll"))
            Files.write(runtime.resolve("bin").resolve(dll), new byte[] {'M', 'Z'});
        Files.createDirectories(image.resolve("app"));
        try (OutputStream out = Files.newOutputStream(image.resolve("app").resolve("CityBuilderSim-1.0-SNAPSHOT-executable.jar"));
                JarOutputStream jar = new JarOutputStream(out)) {
            for (String entry : List.of("msvcp140_2.dll", "glass.dll", "api-ms-win-core-file-l1-1-0.dll")) {
                jar.putNextEntry(new JarEntry(entry));
                jar.write(new byte[] {'M', 'Z'});
                jar.closeEntry();
            }
        }
        Files.createDirectories(image.resolve("data"));
        Files.writeString(image.resolve("data").resolve("earth-2-ATTRIBUTION.txt"), CREDITS.apply(Credits.EARTH), StandardCharsets.UTF_8);
        Files.writeString(image.resolve("data").resolve("world-ATTRIBUTION.txt"), CREDITS.apply(Credits.NATIONS), StandardCharsets.UTF_8);
        return image;
    }

    /** A complete, staged fixture image and its cache and pins. */
    record Fixture(Path cache, Path image, Properties pins) { }

    static Fixture staged() throws IOException {
        Path cache = TempDirs.create("packaging-cache");
        Properties pins = fixturePins(cache);
        Path image = image(pins);
        List<String> staged = Packaging.stage(cache, image, pins, CREDITS);
        if (!staged.isEmpty()) throw new IllegalStateException("staging the fixture: " + staged);
        return new Fixture(cache, image, pins);
    }

    static List<String> verify(Fixture f) throws IOException {
        return Packaging.verify(f.image(), f.pins(), CREDITS, pinnedProbes(f.pins()));
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== PackagingCheck: the image ships Temurin, every notice and terms file and the source archives, or no build (CR1-J) ===");

        System.out.println("--- a complete image passes ---");
        Fixture f = staged();
        List<String> clean = verify(f);
        check("a complete image has no problem", clean.isEmpty(), clean.toString());
        Properties pins = f.pins();
        for (String a : Credits.archives(pins)) {
            String name = pins.getProperty(a + ".file");
            check("source/" + name + " is staged unchanged", Packaging.pinned(f.image().resolve(Credits.SOURCE_FOLDER).resolve(name), pins.getProperty(a + ".sha256")), null);
        }
        check("source/README.txt is the pins' README", Files.readString(f.image().resolve("source").resolve("README.txt")).equals(Credits.sourceReadme(pins)), null);
        for (String resource : Packaging.legalFiles())
            check("legal/" + resource.substring("/credits/".length()) + " is the jar's text", CREDITS.apply(resource) != null
                    && CREDITS.apply(resource).equals(Files.readString(f.image().resolve("legal").resolve(resource.substring("/credits/".length())))), null);
        check("the image's Microsoft libraries are found in runtime/bin and in the jar", Packaging.microsoftLibraries(f.image()).size() == 7
                && Packaging.microsoftLibraries(f.image()).contains("app/CityBuilderSim-1.0-SNAPSHOT-executable.jar!/msvcp140_2.dll"),
                Packaging.microsoftLibraries(f.image()).toString());

        System.out.println("--- a missing or changed source archive stops the build ---");
        for (String a : Credits.archives(pins)) {
            String name = pins.getProperty(a + ".file");
            Fixture g = staged();
            Files.delete(g.image().resolve("source").resolve(name));
            check("without source/" + name + " the image fails, naming it", names(verify(g), name, "not there"), verify(g).toString());
            g = staged();
            Files.writeString(g.image().resolve("source").resolve(name), "changed\n");
            check("a changed source/" + name + " fails its SHA-256", names(verify(g), name, "differs"), verify(g).toString());
            Fixture h = staged();
            Files.delete(h.cache().resolve(name));
            Path other = TempDirs.create("packaging-image");
            List<String> stage = Packaging.stage(h.cache(), other, h.pins(), CREDITS);
            check("staging from a cache without " + name + " fails", names(stage, name, "is not in"), stage.toString());
            check("and the image it left fails the check", names(Packaging.verify(other, h.pins(), CREDITS, pinnedProbes(h.pins())), name, "not there"), null);
            Files.writeString(h.cache().resolve(name), "changed\n");
            stage = Packaging.stage(h.cache(), TempDirs.create("packaging-image"), h.pins(), CREDITS);
            check("staging from a cache holding a changed " + name + " fails", names(stage, name, "differs from its pin"), stage.toString());
            Files.delete(h.cache().resolve(name));
            List<String> fetched = Packaging.fetch(h.cache(), h.pins());
            check("an archive that cannot be fetched is a problem naming it", names(fetched, name, "could not be fetched"), fetched.toString());
            check("and no partial download is left in the cache", !Files.exists(h.cache().resolve(name + ".download")) && !Files.exists(h.cache().resolve(name)), null);
        }
        List<String> inPlace = Packaging.fetch(f.cache(), f.pins());
        check("a cache holding every pinned archive fetches nothing and passes", inPlace.isEmpty(), inPlace.toString());

        sign1(f);

        System.out.println("--- a lost notice or terms file stops the build ---");
        for (String lost : List.of("legal/microsoft/NOTICE.txt", "legal/microsoft/LICENSE-vc-runtime-2015-2022.txt", "legal/microsoft/LICENSE-windows-sdk.txt", "legal/openjfx/LICENSE", "legal/lucide/LICENSE",
                "data/world-ATTRIBUTION.txt", "data/earth-2-ATTRIBUTION.txt", "runtime/NOTICE", "source/README.txt", "legal/source-archives.properties")) {
            Fixture g = staged();
            Files.delete(g.image().resolve(lost));
            List<String> p = verify(g);
            check("without " + lost + " the image fails", names(p, lost.equals("runtime/NOTICE") ? "runtime/NOTICE" : lost), p.toString());
        }
        Fixture changed = staged();
        Files.writeString(changed.image().resolve("legal/gson/LICENSE"), "a shorter licence\n");
        check("a changed library licence fails", names(verify(changed), "legal/gson/LICENSE", "differs"), null);
        Fixture dangling = staged();
        Files.writeString(dangling.image().resolve("runtime/legal/java.desktop/ASSEMBLY_EXCEPTION"), "Please see ..\\java.base\\ASSEMBLY_EXCEPTION\r\n");
        check("a \"Please see\" naming a file the legal folder lacks fails", names(verify(dangling), "java.desktop/ASSEMBLY_EXCEPTION", "lacks"), verify(dangling).toString());
        Fixture outside = staged();
        Files.writeString(outside.image().resolve("runtime/legal/java.desktop/LICENSE"), "Please see ..\\..\\release\r\n");
        check("a \"Please see\" naming a file outside the legal folder fails", names(verify(outside), "outside the legal folder"), null);
        Fixture noLegal = staged();
        deleteTree(noLegal.image().resolve("runtime/legal"));
        check("an image without runtime/legal fails", names(verify(noLegal), "legal", "not there"), verify(noLegal).toString());

        System.out.println("--- a runtime that is not the pinned Temurin stops the build ---");
        Fixture oracle = staged();
        List<String> p = Packaging.verify(oracle.image(), oracle.pins(), CREDITS,
                new Packaging.Probes(rt -> Set.of("Oracle Corporation", "21.0.4+8-LTS-274"), jar -> oracle.pins().getProperty("openjfx.version")));
        check("a runtime whose java.base names another vendor fails", names(p, oracle.pins().getProperty("runtime.implementor")), p.toString());
        check("and one without the pinned vendor version fails", names(p, oracle.pins().getProperty("runtime.vendorVersion")), null);
        p = Packaging.verify(oracle.image(), oracle.pins(), CREDITS, new Packaging.Probes(rt -> null, jar -> oracle.pins().getProperty("openjfx.version")));
        check("a runtime that cannot be read fails", names(p, "runtime.implementor"), null);
        Fixture old = staged();
        Files.writeString(old.image().resolve("runtime/release"), "JAVA_VERSION=\"21.0.4\"\n");
        check("a runtime/release of another Java version fails", names(verify(old), "JAVA_VERSION 21.0.4"), verify(old).toString());
        Fixture nftc = staged();
        Files.writeString(nftc.image().resolve("runtime/legal/java.base/LICENSE"), "Java SE Development Kit 21 - Oracle " + Packaging.NFTC + " (NFTC)\n");
        p = verify(nftc);
        check("Oracle's No-Fee Terms in the runtime's legal folder fail", names(p, Packaging.NFTC), p.toString());
        check("and a java.base licence that is not GPL v2 fails", names(p, "not the GNU GPL"), null);
        Fixture fx = staged();
        p = Packaging.verify(fx.image(), fx.pins(), CREDITS, new Packaging.Probes(pinnedProbes(fx.pins()).runtimeStrings(), jar -> "22+30"));
        check("an OpenJFX build other than the pinned one fails", names(p, "22+30", fx.pins().getProperty("openjfx.version")), p.toString());
        Fixture concrt = staged();
        Files.write(concrt.image().resolve("runtime/bin/concrt140.dll"), new byte[] {'M', 'Z'});
        check("a Microsoft library the notice does not name fails", names(verify(concrt), "concrt140.dll", "audit"), verify(concrt).toString());
        Fixture twoJars = staged();
        Files.write(twoJars.image().resolve("app/other.jar"), new byte[0]);
        check("an app folder of more than the game's jar fails", names(verify(twoJars), "2 jars"), null);
        check("a jar that cannot be opened is named, its libraries not skipped unseen", names(verify(twoJars), "app/other.jar cannot be opened"), null);
        Fixture bumped = staged();
        Properties ahead = new Properties();
        ahead.putAll(bumped.pins());
        ahead.setProperty("runtime.version", "21.0.14+7");
        ahead.setProperty("runtime.vendorVersion", "Temurin-21.0.14+7");
        ahead.setProperty("runtime.javaVersion", "21.0.14");
        p = Packaging.verify(bumped.image(), ahead, CREDITS, pinnedProbes(ahead));
        check("a runtime version bumped in the pins alone, its archive's file and URL left behind, fails", names(p, "runtime.file", "21.0.14+7")
                && names(p, "runtime.url", "21.0.14+7"), p.toString());
        ahead.setProperty("runtime.vendorVersion", "Temurin-21.0.13+9");
        check("and a vendor version that is not the runtime version's fails", names(Packaging.pinProblems(ahead), "runtime.vendorVersion"), null);
        check("the real pins agree with themselves", Packaging.pinProblems(Packaging.pins()).isEmpty(), Packaging.pinProblems(Packaging.pins()).toString());

        System.out.println("--- the packaging JDK is held to the pins ---");
        Path jdk = TempDirs.create("packaging-jdk");
        String pinnedRelease = "IMPLEMENTOR=\"" + pins.getProperty("runtime.implementor") + "\"\nIMPLEMENTOR_VERSION=\""
                + pins.getProperty("runtime.vendorVersion") + "\"\nJAVA_VERSION=\"" + pins.getProperty("runtime.javaVersion") + "\"\n";
        String buildLines = "BUILD_SOURCE=\"git:" + pins.getProperty("build.version") + "\"\nBUILD_SOURCE_REPO=\"" + pins.getProperty("build.repo") + "\"\n";
        Files.writeString(jdk.resolve("release"), pinnedRelease + buildLines);
        check("the pinned Temurin passes", Packaging.checkJdk(jdk, pins).isEmpty(), Packaging.checkJdk(jdk, pins).toString());
        Files.writeString(jdk.resolve("release"), pinnedRelease + "BUILD_SOURCE=\"git:0000000000000000000000000000000000000000\"\nBUILD_SOURCE_REPO=\""
                + pins.getProperty("build.repo") + "\"\n");
        p = Packaging.checkJdk(jdk, pins);
        check("a JDK built by other scripts than the pinned temurin-build commit fails", names(p, "BUILD_SOURCE is \"git:0000"), p.toString());
        Files.writeString(jdk.resolve("release"), pinnedRelease);
        check("and one whose release file names no build scripts fails", names(Packaging.checkJdk(jdk, pins), "BUILD_SOURCE is absent"), null);
        Files.writeString(jdk.resolve("release"), "IMPLEMENTOR=\"Oracle Corporation\"\nJAVA_VERSION=\"21.0.4\"\n");
        p = Packaging.checkJdk(jdk, pins);
        check("Oracle's JDK fails on its IMPLEMENTOR", names(p, "IMPLEMENTOR is \"Oracle Corporation\""), p.toString());
        check("and its version", names(p, "JAVA_VERSION is \"21.0.4\""), null);
        Files.writeString(jdk.resolve("release"), "IMPLEMENTOR=\"Eclipse Adoptium\"\nIMPLEMENTOR_VERSION=\"Temurin-21.0.14+7\"\nJAVA_VERSION=\"21.0.14\"\n");
        p = Packaging.checkJdk(jdk, pins);
        check("another Temurin fails, since its source is not the pinned one", names(p, "Temurin-21.0.14+7") && names(p, "pin the source archive"), p.toString());
        Files.delete(jdk.resolve("release"));
        check("a folder with no release file fails", names(Packaging.checkJdk(jdk, pins), "no release file"), null);
        String named = System.getenv("CBS_PACKAGING_JDK");
        Path pc = Path.of(named != null ? named : System.getProperty("user.home") + "/Tools/jdk-21-temurin");
        if (Files.isRegularFile(pc.resolve("release"))) {
            p = Packaging.checkJdk(pc, Packaging.pins());
            check("this PC's packaging JDK, " + pc + ", is the pinned Temurin", p.isEmpty(), p.toString());
        } else {
            System.out.println("  (no packaging JDK at " + pc + ": skipped)");
        }

        System.out.println("--- the pins are the shipped binaries' ---");
        Properties real = Packaging.pins();
        check("the pins name OpenJFX's archive, the runtime's and its build scripts', in that order", Credits.archives(real).equals(List.of("openjfx", "runtime", "build")), Credits.archives(real).toString());
        for (String a : Credits.archives(real)) {
            check(a + "'s SHA-256 is 64 hex digits", real.getProperty(a + ".sha256", "").matches("[0-9a-f]{64}"), real.getProperty(a + ".sha256"));
            check(a + "'s origin is an https URL", real.getProperty(a + ".url", "").startsWith("https://"), real.getProperty(a + ".url"));
            check(a + "'s file, version and description are given", !real.getProperty(a + ".file", "").isBlank()
                    && !real.getProperty(a + ".version", "").isBlank() && !real.getProperty(a + ".what", "").isBlank(), null);
        }
        check("the runtime's archive is the vendor version's", real.getProperty("runtime.vendorVersion").endsWith("-" + real.getProperty("runtime.version"))
                && real.getProperty("runtime.version").startsWith(real.getProperty("runtime.javaVersion") + "+"), real.getProperty("runtime.vendorVersion"));
        check("OpenJFX's archive is the openjdk/jfx tag of its version", real.getProperty("openjfx.url").contains("/openjdk/jfx/")
                && real.getProperty("openjfx.url").contains(real.getProperty("openjfx.version").replace("+", "%2B")), real.getProperty("openjfx.url"));
        check("the build scripts' archive is the pinned repository at its commit", real.getProperty("build.version", "").matches("[0-9a-f]{40}")
                && real.getProperty("build.url", "").startsWith(real.getProperty("build.repo", "?").replaceAll("\\.git$", "") + "/archive/" + real.getProperty("build.version")),
                real.getProperty("build.url"));
        String readme = Credits.sourceReadme(real);
        check("the README gives the jlink command the runtime is made with", real.getProperty("runtime.jlink") != null
                && readme.contains(real.getProperty("runtime.jlink")), null);
        // SIGN1: OpenJFX's jmods, Gluon's Windows build of the version whose source ships, linked into the runtime.
        check("the pins' one input is the JavaFX jmods (SIGN1)", Credits.inputs(real).equals(List.of("jmods")), Credits.inputs(real).toString());
        check("the jmods' SHA-256 is 64 hex digits", real.getProperty("jmods.sha256", "").matches("[0-9a-f]{64}"), null);
        check("they are Gluon's Windows x64 jmods of the pinned OpenJFX's release, over https", real.getProperty("openjfx.version").startsWith(real.getProperty("jmods.version", "?") + "+")
                && real.getProperty("jmods.url", "").startsWith("https://download2.gluonhq.com/openjfx/" + real.getProperty("jmods.version") + "/")
                && real.getProperty("jmods.file", "").matches("openjfx-" + Pattern.quote(real.getProperty("jmods.version", "?")) + "_windows-x64_bin-jmods\\.zip")
                && real.getProperty("jmods.url").endsWith("/" + real.getProperty("jmods.file")), real.getProperty("jmods.url"));
        String jlink = real.getProperty("runtime.jlink", "");
        check("the runtime's jlink takes them from javafx-jmods and adds every module pom.xml names", jlink.startsWith("jlink --module-path javafx-jmods --add-modules ")
                && List.of(jlink.split(" ")[4].split(",")).containsAll(List.of("javafx.controls", "javafx.fxml", "javafx.media")), jlink);
        check("the README names the jmods' file and SHA-256", readme.contains(real.getProperty("jmods.file", "?")) && readme.contains(real.getProperty("jmods.sha256", "?")), null);
        Path pom = Path.of("pom.xml");
        if (Files.exists(pom)) {
            String javafx = XPathFactory.newInstance().newXPath().evaluate("/project/properties/javafx.version",
                    DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(pom.toFile()));
            check("OpenJFX's pinned build is pom.xml's version " + javafx, real.getProperty("openjfx.version").startsWith(javafx + "+"), real.getProperty("openjfx.version"));
        } else {
            System.out.println("  (no pom.xml here: skipped)");
        }
        Path fxJar = null;
        for (String entry : System.getProperty("java.class.path").split(Pattern.quote(File.pathSeparator)))
            if (Path.of(entry).getFileName().toString().matches("javafx-base-.*-(?:win|linux|mac)\\.jar")) fxJar = Path.of(entry);
        check("the classpath carries OpenJFX's base jar", fxJar != null, null);
        if (fxJar != null) {
            String build = Packaging.fxVersion(fxJar);
            check("its build is the pinned " + real.getProperty("openjfx.version") + ", whose source ships", real.getProperty("openjfx.version").equals(build), build);
        }
        Set<String> strings = Packaging.runtimeStrings(Path.of(System.getProperty("java.home")));
        check("the probe reads this JVM's vendor, " + System.getProperty("java.vendor") + ", from its java.base", strings != null
                && strings.contains(System.getProperty("java.vendor")), null);
        String vendorVersion = System.getProperty("java.vendor.version");
        if (vendorVersion != null) check("and its vendor version, " + vendorVersion, strings != null && strings.contains(vendorVersion), null);

        System.out.println("--- Build EXE.bat names its JDK and checks the image before the zip ---");
        Path batFile = Path.of("Build EXE.bat");
        if (Files.exists(batFile)) {
            String bat = Files.readString(batFile).replace("\r", "");
            check("it never asks PATH for jpackage", !bat.matches("(?is).*\\bwhere\\s+jpackage\\b.*"), null);
            check("it never falls back to Program Files' JDK", !bat.contains("Program Files\\Java"), null);
            check("it checks the JDK's release file for Eclipse Adoptium", bat.contains("findstr /b /c:\"IMPLEMENTOR=\\\"Eclipse Adoptium\\\"\" \"%JDK%\\release\""), null);
            check("and for Java 21", bat.contains("findstr /b /r /c:\"JAVA_VERSION=.21\\.\" \"%JDK%\\release\""), null);
            check("it runs the named JDK's own jlink and jpackage", bat.contains("\"%JDK%\\bin\\jlink.exe\"") && bat.contains("\"%JDK%\\bin\\jpackage.exe\"")
                    && bat.contains("--runtime-image \"build\\runtime\""), null);
            int jdkCheck = bat.indexOf("Packaging jdk"), fetch = bat.indexOf("Packaging fetch"), jpackage = bat.indexOf("\"%JDK%\\bin\\jpackage.exe\""),
                    stage = bat.indexOf("Packaging stage"), verify = bat.indexOf("Packaging verify"), zip = bat.indexOf("\"%SystemRoot%\\System32\\tar.exe\" -a -c -f \"%ZIP%\""),
                    unfit = bat.indexOf(":unfit");
            check("the JDK is held to the pins and the archives fetched before jpackage", jdkCheck > 0 && fetch > jdkCheck && jpackage > fetch, null);
            check("the image is staged and checked after jpackage and before the zip", stage > jpackage && verify > stage && zip > verify, null);
            check("the zip is made by Windows' own tar, never a tar found on PATH (BX1)", zip > 0 && !bat.matches("(?ms).*^tar\\s.*"), null);
            // CAP1: the image's folder is %DIST% and the zip's tag %ZIPTAG%: dist\ and none for the paid build, dist-demo\ and -demo
            // for the demo's alone, so the paid zip is dist\%APPNAME%-%APPVER%.zip as before (REV-CAP1). The laws below are the same of either.
            int demoReset = bat.indexOf("set \"DEMO=\"\n"), demoAsked = bat.indexOf("for %%a in (%*) do if /i \"%%~a\"==\"demo\" set \"DEMO=1\"\n"),
                    paidDist = bat.indexOf("set \"DIST=dist\"\n"), paidTag = bat.indexOf("set \"ZIPTAG=\"\n"),
                    demoIf = bat.indexOf("if defined DEMO (\n"), demoEnd = demoIf < 0 ? -1 : bat.indexOf("\n)\n", demoIf),
                    demoDist = bat.indexOf("    set \"DIST=dist-demo\"\n"), demoTag = bat.indexOf("    set \"ZIPTAG=-demo\"\n");
            check("the image goes to dist\\ and the zip has no tag unless the demo build is asked for; dist-demo\\ and -demo only then (CAP1)",
                    demoReset >= 0 && demoAsked > demoReset && bat.split("set \"DEMO=", -1).length == 3
                    && paidDist > demoAsked && paidTag > demoAsked && demoIf > paidDist && demoIf > paidTag
                    && bat.split("set \"DIST=", -1).length == 3 && bat.split("set \"ZIPTAG=", -1).length == 3
                    && demoDist > demoIf && demoDist < demoEnd && demoTag > demoIf && demoTag < demoEnd
                    && bat.contains("--dest \"%DIST%\" ^"), null);
            check("a failed stage or check goes to the removal of the image", bat.contains("Packaging stage \"%SOURCES%\" \"%DIST%\\%APPNAME%\"\nif not \"%ERRORLEVEL%\"==\"0\" goto unfit")
                    && bat.contains("Packaging verify \"%DIST%\\%APPNAME%\"\nif not \"%ERRORLEVEL%\"==\"0\" goto unfit")
                    && unfit > zip && bat.indexOf("rmdir /s /q \"%DIST%\\%APPNAME%\"", unfit) > unfit, null);
            check("and of this version's zip, an earlier build's left by none", bat.indexOf("del /q \"%DIST%\\%APPNAME%-%APPVER%%ZIPTAG%.zip\"", unfit) > unfit
                    && bat.contains("set \"ZIP=%DIST%\\%APPNAME%-%APPVER%%ZIPTAG%.zip\"")
                    && bat.indexOf("exit /b 1", unfit) > bat.indexOf("del /q \"%DIST%\\%APPNAME%-%APPVER%%ZIPTAG%.zip\"", unfit), null);
            check("a failed fetch stops the build", bat.substring(fetch).startsWith("Packaging fetch \"%SOURCES%\"\nif not \"%ERRORLEVEL%\"==\"0\" (")
                    && bat.indexOf("exit /b 1", fetch) < jpackage, null);
            // The CR1-J review: "if errorlevel 1" passes a negative code (a crash's 0xC0000005), and a stop
            // after the previous build is cleared left an exe without its source or notices.
            check("no exit code is read with \"if errorlevel\", which a negative code passes", !bat.matches("(?is).*\\bif\\s+(not\\s+)?errorlevel\\b.*"), null);
            int runtimeStep = bat.indexOf("rem ------------------------------ the runtime");
            check("from the runtime step on, every stop goes through :unfit", runtimeStep > bat.indexOf("does not look like a previous build")
                    && !bat.substring(runtimeStep, unfit).contains("exit /b 1"), null);
            check("jpackage, jlink and the NOTICE copy each go to :unfit when they fail", bat.substring(runtimeStep, unfit).split("goto unfit", -1).length - 1 >= 7, null);
            check("the exe carries the game's copyright, Credits.COPYRIGHT", bat.contains("--copyright \"" + Credits.COPYRIGHT + "\""), null);
            java.util.regex.Matcher modules = Pattern.compile("set \"MODULES=([^\"]+)\"").matcher(bat);
            java.util.regex.Matcher jlinkLine = Pattern.compile("\"%JDK%\\\\bin\\\\jlink\\.exe\" ([^\n]+)").matcher(bat);
            String asRun = modules.find() && jlinkLine.find()
                    ? "jlink " + jlinkLine.group(1).replace("%MODULES%", modules.group(1)).replace("\"build\\runtime\"", "runtime")
                            .replace("\"build\\javafx-jmods\"", "javafx-jmods") : null;
            check("its jlink line is the pins' runtime.jlink, which the README gives", asRun != null && asRun.equals(real.getProperty("runtime.jlink")), asRun);
            // SIGN1: the jmods unpacked from the checked cache before jlink; the signatures after the check of the image, before the zip.
            String jmodsStep = "Packaging jmods \"%SOURCES%\" \"build\\javafx-jmods\"\nif not \"%ERRORLEVEL%\"==\"0\" goto unfit\n";
            int jmodsAt = bat.indexOf(jmodsStep), jlinkAt = bat.indexOf("\"%JDK%\\bin\\jlink.exe\" --module-path \"build\\javafx-jmods\" ");
            check("the pinned jmods are unpacked after the fetch and before jlink links them, a failure to :unfit (SIGN1)",
                    jmodsAt > fetch && jlinkAt > jmodsAt && jmodsAt > runtimeStep, null);
            String signStep = "Packaging sign \"%SIGNING%\" \"%DIST%\\%APPNAME%\"\nif not \"%ERRORLEVEL%\"==\"0\" goto unfit\n",
                    checkStep = "Packaging unsigned \"%SIGNING%\" \"%DIST%\\%APPNAME%\"\nif not \"%ERRORLEVEL%\"==\"0\" goto unfit\n";
            int signAt = bat.indexOf(signStep), checkAt = bat.indexOf(checkStep);
            check("every unsigned exe and dll is signed after the image is checked, then the unsigned named, both before the zip, a stop to :unfit (SIGN1)",
                    signAt > verify && checkAt > signAt && zip > checkAt, null);
            check("the signing settings are read from outside the repository, CBS_SIGNING naming another file (SIGN1)",
                    bat.contains("set \"SIGNING=" + Packaging.SIGNING_SETTINGS + "\"\nif defined CBS_SIGNING set \"SIGNING=%CBS_SIGNING%\"\n"), null);
            check("nopause neither pauses nor starts the game", bat.contains("if /i \"%~1\"==\"nopause\" (\n    set \"PAUSE=rem\"\n    set \"LAUNCH=\"")
                    && bat.contains("if not defined LAUNCH exit /b 0") && bat.indexOf("if not defined LAUNCH exit /b 0") < bat.indexOf("start \"\" /D"), null);
            check("every other pause is %PAUSE%", bat.split("\n\\s*pause\\s*\n", -1).length == 2, null);
        } else {
            System.out.println("  (no Build EXE.bat here: skipped)");
        }

        System.out.println(fails == 0 ? "PackagingCheck: all ok" : "PackagingCheck: " + fails + " FAILED");
        System.exit(fails);
    }

    /* ===== SIGN1 (Jerus, 2026-12-16): JavaFX inside the runtime, every exe and dll signed, the unsigned named ===== */

    /**
     * A minimal Windows executable: the DOS header pointing at a PE header, a PE32+ or PE32 optional
     * header with 16 data directories, and, unless certType is 0, a certificate table holding one
     * WIN_CERTIFICATE of that type, inside the file or pointing past its end.
     */
    static byte[] pe(boolean plus, int certType, boolean tableInside) {
        int peAt = 0x80, optional = plus ? 240 : 224, dirs = plus ? 112 : 96, opt = peAt + 24;
        int certAt = opt + optional + 16, certLength = 24;
        ByteBuffer b = ByteBuffer.allocate(certAt + certLength).order(ByteOrder.LITTLE_ENDIAN);
        b.put(0, (byte) 'M').put(1, (byte) 'Z').putInt(0x3C, peAt);
        b.putInt(peAt, 0x00004550).putShort(peAt + 4, (short) (plus ? 0x8664 : 0x14C)).putShort(peAt + 20, (short) optional).putShort(peAt + 22, (short) 0x2022);
        b.putShort(opt, (short) (plus ? 0x20B : 0x10B)).putInt(opt + dirs - 4, 16);
        if (certType != 0) {
            b.putInt(opt + dirs + 32, tableInside ? certAt : certAt + 4096).putInt(opt + dirs + 36, certLength);
            b.putInt(certAt, certLength).putShort(certAt + 4, (short) 0x0200).putShort(certAt + 6, (short) certType);
        }
        return b.array();
    }

    static final byte[] SIGNED = pe(true, 2, true), UNSIGNED = pe(true, 0, true);

    /** The arguments of a signtool command before its files, signtool itself first, as Packaging.signCommand makes it. */
    static final int FIXED = Packaging.signCommand(Map.of("signtool", "s", "timestamp", "t", "dlib", "d", "metadata", "m"), List.of()).size();

    static boolean signedBytes(byte[] bytes) throws IOException {
        Path file = TempDirs.create("packaging-pe").resolve("x.dll");
        Files.write(file, bytes);
        return Packaging.signed(file);
    }

    /** An image of three exe and dll files, the launcher and JavaFX's glass unsigned, java.dll signed, and two files that are neither. */
    static Path signImage(int extraUnsigned) throws IOException {
        Path image = TempDirs.create("packaging-sign");
        Files.createDirectories(image.resolve("runtime").resolve("bin").resolve("javafx"));
        Files.createDirectories(image.resolve("app"));
        Files.write(image.resolve("CityBuilderSim.exe"), UNSIGNED);
        Files.write(image.resolve("runtime").resolve("bin").resolve("java.dll"), SIGNED);
        Files.write(image.resolve("runtime").resolve("bin").resolve("javafx").resolve("glass.dll"), UNSIGNED);
        for (int i = 0; i < extraUnsigned; i++) Files.write(image.resolve("runtime").resolve("bin").resolve("javafx").resolve("extra" + i + ".dll"), UNSIGNED);
        Files.writeString(image.resolve("app").resolve("CityBuilderSim.cfg"), "[Application]\n");
        Files.write(image.resolve("app").resolve("notes.txt"), UNSIGNED);
        return image;
    }

    /** A fixture metadata json, its endpoint the public example of Microsoft's page, its account and profile no one's. */
    static final String METADATA = "{\n  \"Endpoint\": \"https://eus.codesigning.azure.net\",\n  \"CodeSigningAccountName\": \"fixture-account\",\n"
            + "  \"CertificateProfileName\": \"fixture-profile\"\n}\n";

    /**
     * A complete settings file beside its three named files (signtool and the dlib x64 PE files, the
     * metadata METADATA), with the lines given in place of or beside the defaults; a bare key drops its line.
     */
    static Path settings(String... override) throws IOException {
        Path dir = TempDirs.create("packaging-signing");
        Map<String, String> lines = new java.util.LinkedHashMap<>();
        for (String file : List.of("signtool:signtool.exe", "dlib:Azure.CodeSigning.Dlib.dll", "metadata:metadata.json")) {
            String[] kv = file.split(":");
            Files.write(dir.resolve(kv[1]), kv[0].equals("metadata") ? METADATA.getBytes(StandardCharsets.UTF_8) : UNSIGNED);
            lines.put(kv[0], dir.resolve(kv[1]).toString());
        }
        lines.put("timestamp", "http://timestamp.acs.microsoft.com");
        for (String o : override) {
            int eq = o.indexOf('=');
            if (eq < 0) lines.remove(o); else lines.put(o.substring(0, eq), o.substring(eq + 1));
        }
        StringBuilder text = new StringBuilder("# Artifact Signing, a fixture\n\n");
        for (Map.Entry<String, String> e : lines.entrySet()) text.append(e.getKey()).append('=').append(e.getValue()).append('\n');
        Path file = dir.resolve("signing.txt");
        Files.writeString(file, text, StandardCharsets.UTF_8);
        return file;
    }

    /** A fake signtool: records each command, and signs the files it names unless told to fail. */
    static final class FakeSigntool implements Function<List<String>, Integer> {
        final List<List<String>> calls = new ArrayList<>();
        final int exit;
        FakeSigntool(int exit) { this.exit = exit; }
        @Override public Integer apply(List<String> command) {
            calls.add(command);
            if (exit != 0) return exit;
            try {
                for (String file : command.subList(FIXED, command.size())) Files.write(Path.of(file), SIGNED);
            } catch (IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
            return 0;
        }
    }

    static String printed(java.util.function.Consumer<java.io.PrintStream> run) {
        java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
        run.accept(new java.io.PrintStream(bytes, true, StandardCharsets.UTF_8));
        return bytes.toString(StandardCharsets.UTF_8).replace("\r", "");
    }

    static int signed(Path settings, Path image, FakeSigntool tool, StringBuilder out) {
        int[] exit = new int[1];
        out.append(printed(ps -> {
            try { exit[0] = Packaging.sign(settings, image, tool, ps); } catch (IOException e) { throw new java.io.UncheckedIOException(e); }
        }));
        return exit[0];
    }

    static int unsigned(Path settings, Path image, StringBuilder out) {
        int[] exit = new int[1];
        out.append(printed(ps -> {
            try { exit[0] = Packaging.unsigned(settings, image, ps); } catch (IOException e) { throw new java.io.UncheckedIOException(e); }
        }));
        return exit[0];
    }

    static void sign1(Fixture f) throws IOException {
        System.out.println("--- JavaFX's DLLs are inside the runtime, or no build (SIGN1) ---");
        Fixture g = staged();
        Path release = g.image().resolve("runtime").resolve("release");
        Files.writeString(release, Files.readString(release).replace(" javafx.media", ""));
        check("a runtime whose release lacks javafx.media fails, naming it", names(verify(g), "MODULES lacks javafx.media"), verify(g).toString());
        g = staged();
        Files.delete(g.image().resolve("runtime").resolve("bin").resolve("javafx").resolve("glass.dll"));
        check("a runtime without bin/javafx/glass.dll fails, naming it", names(verify(g), "runtime/bin/javafx/glass.dll", "not there"), verify(g).toString());

        System.out.println("--- the jmods come from the pinned archive in the cache (SIGN1) ---");
        Path folder = TempDirs.create("packaging-jmods").resolve("javafx-jmods");
        List<String> jmods = Packaging.jmods(f.cache(), folder, f.pins());
        List<String> got = new ArrayList<>();
        try (Stream<Path> s = Files.list(folder)) { s.forEach(p -> got.add(p.getFileName().toString())); }
        java.util.Collections.sort(got);
        check("the pinned archive's jmods are unpacked flat, and nothing else", jmods.isEmpty()
                && got.equals(List.of("javafx.base.jmod", "javafx.graphics.jmod", "outside.jmod")), jmods + " " + got);
        check("an entry named to climb out lands inside the folder", !Files.exists(folder.getParent().resolve("outside.jmod")), null);
        Fixture h = staged();
        Path zip = h.cache().resolve(h.pins().getProperty("jmods.file"));
        Files.writeString(zip, "changed\n");
        jmods = Packaging.jmods(h.cache(), TempDirs.create("packaging-jmods"), h.pins());
        check("a changed jmods archive in the cache is refused", names(jmods, "differs from its pin"), jmods.toString());
        Files.delete(zip);
        List<String> fetched = Packaging.fetch(h.cache(), h.pins());
        check("a cache without it fetches it, a refused fetch naming it", names(fetched, h.pins().getProperty("jmods.file"), "could not be fetched"), fetched.toString());
        jmods = Packaging.jmods(h.cache(), TempDirs.create("packaging-jmods"), h.pins());
        check("without it no jmods are unpacked", names(jmods, "is not in", "Packaging fetch"), jmods.toString());
        Properties bumped = new Properties();
        bumped.putAll(f.pins());
        bumped.setProperty("jmods.version", "99");
        check("a jmods version bumped alone is a pin problem", names(Packaging.pinProblems(bumped), "jmods.file", "99"), null);

        System.out.println("--- a signature is read from the file's PE header (SIGN1) ---");
        check("a PE32+ library carrying an Authenticode signature reads as signed", signedBytes(SIGNED), null);
        check("and a PE32 one", signedBytes(pe(false, 2, true)), null);
        check("an empty certificate table reads as unsigned", !signedBytes(UNSIGNED), null);
        check("a table holding an X.509 certificate, not Authenticode's PKCS #7, reads as unsigned", !signedBytes(pe(true, 1, true)), null);
        check("a table running past the file's end reads as unsigned", !signedBytes(pe(true, 2, false)), null);
        byte[] fewDirs = pe(true, 2, true);
        ByteBuffer.wrap(fewDirs).order(ByteOrder.LITTLE_ENDIAN).putInt(0x80 + 24 + 108, 4);
        check("a header with no certificate directory reads as unsigned", !signedBytes(fewDirs), null);
        check("a file that is not a PE reads as unsigned", !signedBytes(new byte[] {'M', 'Z'}) && !signedBytes("text\n".getBytes(StandardCharsets.UTF_8)), null);
        Path javaExe = Path.of(System.getProperty("java.home"), "bin", "java.exe");
        if (Files.isRegularFile(javaExe)) check("this JVM's java.exe, signed by its vendor, reads as signed", Packaging.signed(javaExe), javaExe.toString());
        else System.out.println("  (no java.exe in this JVM, not Windows': the real signed file skipped)");

        System.out.println("--- every unsigned exe and dll is named; a stop only once signing is configured (SIGN1) ---");
        Path image = signImage(0);
        check("the unsigned are the launcher and glass.dll, nothing that is not an exe or dll", Packaging.unsignedFiles(image)
                .equals(List.of("CityBuilderSim.exe", "runtime/bin/javafx/glass.dll")), Packaging.unsignedFiles(image).toString());
        Path none = TempDirs.create("packaging-signing").resolve("signing.txt");
        StringBuilder out = new StringBuilder();
        int exit = unsigned(none, image, out);
        check("without settings the check lists each with its path and the count, and passes", exit == 0
                && out.toString().contains("  unsigned: CityBuilderSim.exe\n") && out.toString().contains("  unsigned: runtime/bin/javafx/glass.dll\n")
                && out.toString().contains("2 of 3 exe and dll files carry no signature; signing is not configured"), out.toString());
        out.setLength(0);
        exit = unsigned(settings(), image, out);
        check("with settings the same image is not fit", exit == 1 && out.toString().contains("signing is configured, so the image is not fit"), out.toString());

        System.out.println("--- the signing step: skipped in one line without settings, signs only the unsigned with them (SIGN1) ---");
        FakeSigntool tool = new FakeSigntool(0);
        out.setLength(0);
        exit = signed(none, image, tool, out);
        check("without settings it prints the one line and goes on, signtool never run", exit == 0 && tool.calls.isEmpty()
                && out.toString().equals(Packaging.SIGNING_SKIPPED + " in " + none + "\n"), out.toString());
        Path s = settings();
        out.setLength(0);
        exit = signed(s, image, tool, out);
        Map<String, String> read = Packaging.signing(s, new ArrayList<>());
        List<String> want = Packaging.signCommand(read, List.of(image.resolve("CityBuilderSim.exe").toString(),
                image.resolve("runtime").resolve("bin").resolve("javafx").resolve("glass.dll").toString()));
        check("with settings one signtool call signs the two unsigned, java.dll left as it is", exit == 0 && tool.calls.equals(List.of(want)), tool.calls.toString());
        check("SHA-256 through the dlib and its metadata, with an RFC 3161 timestamp", want.subList(1, FIXED).equals(List.of("sign", "/v", "/debug", "/fd", "SHA256",
                "/tr", "http://timestamp.acs.microsoft.com", "/td", "SHA256", "/dlib", read.get("dlib"), "/dmdf", read.get("metadata"))), want.toString());
        out.setLength(0);
        exit = unsigned(s, image, out);
        check("then the check passes, signing configured", exit == 0 && out.toString().contains("all 3 exe and dll files are signed"), out.toString());
        Path many = signImage(Packaging.SIGN_BATCH - 1);
        FakeSigntool batches = new FakeSigntool(0);
        exit = signed(s, many, batches, new StringBuilder());
        check("SIGN_BATCH + 1 unsigned files take two signtool calls, SIGN_BATCH and one", exit == 0 && batches.calls.size() == 2
                && batches.calls.get(0).size() == FIXED + Packaging.SIGN_BATCH && batches.calls.get(1).size() == FIXED + 1, null);
        out.setLength(0);
        exit = signed(s, signImage(0), new FakeSigntool(1), out);
        check("a signtool that fails stops the build", exit == 1 && out.toString().contains("signtool failed (exit 1)"), out.toString());
        out.setLength(0);
        FakeSigntool unused = new FakeSigntool(0);
        exit = signed(settings("dlib"), signImage(0), unused, out);
        check("settings without a dlib stop the build, naming it, signtool never run", exit == 1 && unused.calls.isEmpty()
                && out.toString().contains("gives no dlib"), out.toString());
        out.setLength(0);
        exit = signed(settings("dlib=C:\\Tools\\no-such\\Azure.CodeSigning.Dlib.dll"), signImage(0), unused, out);
        check("a Windows path is read as written, and a dlib that is not there stops the build",
                exit == 1 && out.toString().contains("C:\\Tools\\no-such\\Azure.CodeSigning.Dlib.dll, is not there"), out.toString());
        out.setLength(0);
        exit = signed(settings("metadata=C:\\Tools\\bad\u0000name.json"), signImage(0), unused, out);
        check("a value that is no path at all stops the build in a sentence, not a stack trace", exit == 1 && out.toString().contains("bad\u0000name.json, is not there"), out.toString());
        out.setLength(0);
        exit = signed(settings("timestamp=timestamp.acs.microsoft.com"), signImage(0), unused, out);
        check("a timestamp that is not an http address stops the build", exit == 1 && out.toString().contains("not an http address"), out.toString());
        Path quoted = settings();
        String q = Packaging.signing(quoted, new ArrayList<>()).get("metadata");
        Files.writeString(quoted, Files.readString(quoted).replace("metadata=" + q, "metadata=\"" + q + "\""));
        List<String> problems = new ArrayList<>();
        check("a quoted path is read without its quotes", q.equals(Packaging.signing(quoted, problems).get("metadata")) && problems.isEmpty(), problems.toString());
        // A dlib signtool cannot load sends it to the Windows certificate store, where one code-signing
        // certificate would sign the game: each such dlib stops the build before signtool runs.
        Map<String, byte[]> badDlibs = new java.util.LinkedHashMap<>();
        badDlibs.put("a text file", "not a dll\n".getBytes(StandardCharsets.UTF_8));
        badDlibs.put("a 32-bit DLL beside the x64 signtool", pe(false, 0, true));
        byte[] program = pe(true, 0, true);
        ByteBuffer.wrap(program).order(ByteOrder.LITTLE_ENDIAN).putShort(0x80 + 22, (short) 0x0022);
        badDlibs.put("a program, not a DLL", program);
        for (Map.Entry<String, byte[]> bad : badDlibs.entrySet()) {
            Path s2 = settings();
            Files.write(Path.of(Packaging.signing(s2, new ArrayList<>()).get("dlib")), bad.getValue());
            FakeSigntool never = new FakeSigntool(0);
            out.setLength(0);
            exit = signed(s2, signImage(0), never, out);
            check(bad.getKey() + " for the dlib stops the build, signtool never run", exit == 1 && never.calls.isEmpty()
                    && out.toString().contains("is not a DLL for signtool's machine"), out.toString());
        }
        Path s3 = settings();
        Files.writeString(Path.of(Packaging.signing(s3, new ArrayList<>()).get("signtool")), "not a program\n");
        problems = new ArrayList<>();
        Packaging.signing(s3, problems);
        check("a signtool that is not a Windows program stops the build", names(problems, "signtool", "is not a Windows program"), problems.toString());
        for (String field : Packaging.METADATA_FIELDS) {
            Path s4 = settings();
            Path json = Path.of(Packaging.signing(s4, new ArrayList<>()).get("metadata"));
            Files.writeString(json, METADATA.replace("\"" + field + "\"", "\"Other\""));
            problems = new ArrayList<>();
            Packaging.signing(s4, problems);
            check("metadata without \"" + field + "\" stops the build, naming it", names(problems, "gives no \"" + field + "\""), problems.toString());
        }
    }

    static void deleteTree(Path root) throws IOException {
        try (Stream<Path> walk = Files.walk(root)) {
            List<Path> all = new ArrayList<>(walk.toList());
            java.util.Collections.reverse(all);
            for (Path p : all) Files.delete(p);
        }
    }
}
