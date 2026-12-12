package org.commonmods.worldshelf;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public final class ShelfIndex {
    public record World(String id, String name, String version, long played, boolean locked) {}
    private final Path path;
    private final Properties settings = new Properties();

    public ShelfIndex(Path path) throws IOException {
        this.path = path;
        if (Files.exists(path, LinkOption.NOFOLLOW_LINKS)) {
            try (var stream = Files.newInputStream(path, LinkOption.NOFOLLOW_LINKS)) {
                settings.load(stream);
            } catch (IllegalArgumentException invalid) {
                throw new IOException("Invalid World Shelf settings", invalid);
            }
        }
    }

    public boolean pinned(String id) { return settings.containsKey("pin." + id); }
    public String group(String id) { return settings.getProperty("group." + id, ""); }
    public String lastBackup(String id) { return settings.getProperty("backup." + id, ""); }

    public void update(String id, boolean pinned, String group, String backup) throws IOException {
        var next = new Properties();
        next.putAll(settings);
        if (pinned) next.setProperty("pin." + id, "true");
        else next.remove("pin." + id);
        next.setProperty("group." + id, group.strip());
        next.setProperty("backup." + id, backup);
        Files.createDirectories(path.getParent());
        Path tmp = Files.createTempFile(path.getParent(), ".shelf-", ".tmp");
        try {
            try (var stream = Files.newOutputStream(tmp)) { next.store(stream, "World Shelf"); }
            try {
                Files.move(tmp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
            }
            settings.clear();
            settings.putAll(next);
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    public List<World> search(List<World> worlds, String query, boolean byName) {
        String key = query.strip().toLowerCase(Locale.ROOT);
        Comparator<World> sort = byName ? Comparator.comparing(World::name, String.CASE_INSENSITIVE_ORDER)
                : Comparator.comparingLong(World::played).reversed();
        return worlds.stream().filter(w -> String.join(" ", w.id, w.name, w.version, group(w.id))
                        .toLowerCase(Locale.ROOT).contains(key))
                .sorted(Comparator.<World, Boolean>comparing(w -> !pinned(w.id)).thenComparing(sort)
                        .thenComparing(World::id)).toList();
    }
}
