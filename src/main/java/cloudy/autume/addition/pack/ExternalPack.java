package cloudy.autume.addition.pack;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** A local client pack. Never extend data pack discovery or follow links to other locations. */
public final class ExternalPack {
    private ExternalPack() {}

    public static boolean hasSuffix(String name) {
        String file = name.substring(name.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT);
        return file.length() > 4 && file.endsWith(".qca") || file.length() > 8 && file.endsWith(".qca.zip");
    }

    /** Only mount the fixed qca/ overlay for a selected archive in the local resource pack folder. */
    public static List<String> overlays(Path archive, Path directory, List<String> original) {
        String name = archive.getFileName().toString();
        if (!hasSuffix(name) || !name.toLowerCase(Locale.ROOT).endsWith(".zip")
                || !inPackDirectory(archive, directory) || original.contains("qca")) return original;
        var layers = new ArrayList<>(original);
        layers.add("qca");
        return layers;
    }

    public static boolean inPackDirectory(Path archive, Path directory) {
        return directory != null && directory.toAbsolutePath().normalize().equals(archive.toAbsolutePath().normalize().getParent())
                && !Files.isSymbolicLink(archive);
    }
}
