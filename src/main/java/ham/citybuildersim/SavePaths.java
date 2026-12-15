package ham.citybuildersim;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;

/** Physical save paths, including absent targets beneath real parents. */
final class SavePaths {
    private SavePaths() { }

    static Path lexicalRelative(Path root, Path path) { return absolute(root).relativize(absolute(path)); }

    static Path absolute(Path path) { return path.toAbsolutePath().normalize(); }
    static boolean sameAddress(Path first, Path second) { return absolute(first).equals(absolute(second)); }

    /** Required output identity only; optional sources resolve inside their parser boundary. */
    static Path currentOutput(Path path) {
        try { return SaveInputs.resolution(path,
                () -> canonical(path)); }
        catch (IOException failure) { throw new UncheckedIOException(failure); }
    }

    static Path canonical(Path path) {
        try { return SaveInputs.resolution(path, () -> canonicalRead(path)); }
        catch (IOException failure) { throw new UncheckedIOException("Could not resolve the save path: " + path, failure); }
    }

    private static Path canonicalRead(Path path) {
        Path absolute = path.toAbsolutePath();
        try {
            boolean ordered = false;
            for (Path component : absolute) {
                String name = component.toString();
                if (name.equals(".") || name.equals("..")) { ordered = true; break; }
            }
            if (!ordered) return nearestExisting(absolute);
            Path resolved = absolute.getRoot();
            for (Path component : absolute) {
                String name = component.toString();
                if (name.equals(".")) continue;
                if (name.equals("..")) {
                    // Resolve a link before its following parent component, including an absent suffix.
                    resolved = nearestExisting(resolved);
                    if (resolved.getParent() != null) resolved = resolved.getParent();
                    continue;
                }
                resolved = resolved.resolve(component);
            }
            return nearestExisting(resolved);
        } catch (IOException failure) { throw new UncheckedIOException("Could not resolve the save path: " + path, failure); }
    }

    /** Resolve the nearest existing physical ancestor once, without replaying its whole drive-root prefix. */
    private static Path nearestExisting(Path path) throws IOException {
        return SaveInputs.resolution(path, () -> nearestExistingRead(path));
    }

    private static Path nearestExistingRead(Path path) throws IOException {
        Path ancestor = path;
        var suffix = new java.util.ArrayDeque<Path>();
        while (true) {
            try {
                Path physical = SaveInputs.realPath(ancestor);
                for (Path component : suffix) physical = physical.resolve(component);
                return physical;
            } catch (NoSuchFileException missing) {
                // Only a failed NOFOLLOW stat proves absence; a dangling link/junction must still fail.
                try { SaveInputs.readAttributes(ancestor, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS); }
                catch (NoSuchFileException absent) {
                    if (ancestor.getParent() == null) throw missing;
                    suffix.addFirst(ancestor.getFileName());
                    ancestor = ancestor.getParent();
                    continue;
                }
                throw new IOException("The save path contains an unresolved link: " + ancestor, missing);
            }
        }
    }

    static Path within(Path root, Path path) throws IOException {
        Path base = canonical(root), target = canonical(path);
        if (!target.startsWith(base)) throw new IOException("The save target is outside its destination folder: " + path);
        return target;
    }

    static Path relative(Path root, String name) throws IOException {
        Path relative = Path.of(name);
        if (relative.isAbsolute()) throw new IOException("The saved relative path is invalid.");
        return within(root, canonical(root).resolve(relative));
    }

    static Path bounded(Path root, Path path) {
        try { return within(root, path); }
        catch (IOException failure) { throw new UncheckedIOException(failure); }
    }

    static boolean same(Path first, Path second) {
        return first == null || second == null ? first == second : canonical(first).equals(canonical(second));
    }

    static boolean contains(Path root, Path target) {
        return canonical(target).startsWith(canonical(root));
    }

    /** A resolved operand cannot be forged by a caller with an arbitrary lexical Path. */
    static final class Resolved {
        private final Path path;
        private Resolved(Path path) { this.path = path; }
    }
    static Resolved resolved(Path path) { return new Resolved(canonical(path)); }
    static boolean containsResolved(Resolved root, Resolved target) { return target.path.startsWith(root.path); }

    /** Lexical refusal is useful before resolving an optional or disconnected authority. */
    static boolean lexicallyContains(Path root, Path target) {
        return target.toAbsolutePath().normalize().startsWith(root.toAbsolutePath().normalize());
    }

    static String reference(Path root, Path target) throws IOException {
        return canonical(root).relativize(within(root, target)).toString().replace('\\', '/');
    }

    /** Each user-selected namespace keeps its own physical authority, including a redirected saves/ alone. */
    static Path saves(Path app) { return canonical(app.resolve(GameFiles.SAVES_FOLDER)); }

    static Path publication(Path app, Path target) throws IOException {
        Path physical = canonical(target), saves = saves(app);
        if (physical.startsWith(saves)) return physical;
        return within(app.resolve(GameFiles.RECORDINGS_FOLDER), physical);
    }

    static String appReference(Path app, Path target) throws IOException {
        Path physical = publication(app, target), saves = saves(app);
        if (physical.startsWith(saves)) return GameFiles.SAVES_FOLDER + "/" + reference(saves, physical);
        return GameFiles.RECORDINGS_FOLDER + "/" + reference(app.resolve(GameFiles.RECORDINGS_FOLDER), physical);
    }

    static Path appRelative(Path app, String name) throws IOException {
        Path relative = Path.of(name);
        if (relative.isAbsolute() || relative.getNameCount() < 2) throw new IOException("The saved relative path is invalid.");
        String namespace = relative.getName(0).toString();
        if (!namespace.equals(GameFiles.SAVES_FOLDER) && !namespace.equals(GameFiles.RECORDINGS_FOLDER))
            throw new IOException("The saved namespace is invalid.");
        return relative(app.resolve(namespace), relative.subpath(1, relative.getNameCount()).toString());
    }

    /** Inspect only the requested physical target; another slot's broken alias cannot participate in its lock. */
    static int slot(Path saves, Path target) {
        Path physical = canonical(target);
        if (!same(saves, physical.getParent())) return -1;
        String name = physical.getFileName().toString();
        if (name.endsWith(".bak")) name = name.substring(0, name.length() - 4);
        for (String suffix : java.util.List.of("-history.json", "-map.bin", ".json")) {
            if (!name.endsWith(suffix)) continue;
            String stem = name.substring(0, name.length() - suffix.length());
            if (stem.equals("autosave")) return GameFiles.AUTOSAVE_SLOT;
            if (stem.matches("slot-\\d\\d")) {
                int slot = Integer.parseInt(stem.substring(5));
                return GameFiles.isValidSlot(slot) ? slot : -1;
            }
            return -1;
        }
        return -1;
    }
}
