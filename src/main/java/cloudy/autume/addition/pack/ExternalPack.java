package cloudy.autume.addition.pack;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/** A local client pack. Never extend data pack discovery or follow links to other locations. */
public final class ExternalPack {
    private ExternalPack() {}

    public static boolean hasSuffix(String name) {
        return name.length() > 4 && name.toLowerCase(Locale.ROOT).endsWith(".qca");
    }

    public static boolean inPackDirectory(Path archive, Path directory) {
        return directory != null && directory.toAbsolutePath().normalize().equals(archive.toAbsolutePath().normalize().getParent())
                && !Files.isSymbolicLink(archive);
    }
}
