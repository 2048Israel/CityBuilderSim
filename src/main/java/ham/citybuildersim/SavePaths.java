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

    static Path canonical(Path path) {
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
        Path ancestor = path;
        var suffix = new java.util.ArrayDeque<Path>();
        while (true) {
            try {
                Path physical = ancestor.toRealPath();
                for (Path component : suffix) physical = physical.resolve(component);
                return physical;
            } catch (NoSuchFileException missing) {
                // Only a failed NOFOLLOW stat proves absence; a dangling link/junction must still fail.
                try { Files.readAttributes(ancestor, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS); }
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
}
