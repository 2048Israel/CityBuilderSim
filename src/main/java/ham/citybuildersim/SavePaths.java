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
            try { return absolute.toRealPath(); }
            catch (NoSuchFileException missing) { /* Resolve the real existing prefix component by component. */ }
            Path resolved = absolute.getRoot().toRealPath();
            for (Path component : absolute) {
                String name = component.toString();
                if (name.equals(".")) continue;
                if (name.equals("..")) {
                    if (resolved.getParent() != null) resolved = resolved.getParent();
                    continue;
                }
                Path next = resolved.resolve(component);
                try { resolved = next.toRealPath(); }
                catch (NoSuchFileException missing) {
                    // A dangling link or junction is not an ordinary missing suffix.
                    try {
                        Files.readAttributes(next, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                        throw new IOException("The save path contains an unresolved link: " + next, missing);
                    } catch (NoSuchFileException absent) { resolved = next; }
                }
            }
            return resolved;
        } catch (IOException failure) { throw new UncheckedIOException("Could not resolve the save path: " + path, failure); }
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
