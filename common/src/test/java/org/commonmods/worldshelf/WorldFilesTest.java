package org.commonmods.worldshelf;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.List;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.commonmods.worldshelf.ShelfIndex.World;

class WorldFilesTest {
    @TempDir Path root;
    Path saves, backups, dir;

    @BeforeEach
    void createFixture() throws IOException {
        saves = root.resolve("saves");
        backups = root.resolve("backups");
        dir = Files.createDirectories(saves.resolve("海"));
        Files.writeString(dir.resolve("level.dat"), "level");
        Files.writeString(dir.resolve("session.lock"), "lock");
        Files.writeString(Files.createDirectories(dir.resolve("dimensions/mod")).resolve("custom"), "extra");
    }

    @Test
    void backupIncludesCustomFilesAndLeavesOriginalAlone() throws IOException {
        assertEquals(10, WorldFiles.size(saves, "海"));
        Path archive = WorldFiles.backup(saves, backups, "海");
        try (var zip = new ZipFile(archive.toFile())) {
            assertNotNull(zip.getEntry("海/level.dat"));
            assertEquals(5, zip.getEntry("海/dimensions/mod/custom").getSize());
            assertNull(zip.getEntry("海/session.lock"));
        }
        assertEquals("level", Files.readString(dir.resolve("level.dat")));
        assertEquals("lock", Files.readString(dir.resolve("session.lock")));
        Files.write(archive, new byte[]{0, 1});
        assertThrows(IOException.class, () -> WorldFiles.verify(archive, "海"));
    }

    @Test
    void lockedSaveRefusedUntilReleased() throws IOException {
        try (var stream = FileChannel.open(dir.resolve("session.lock"), StandardOpenOption.WRITE);
             var lock = stream.lock()) {
            assertThrows(IOException.class, () -> WorldFiles.backup(saves, backups, "海"));
        }
        assertTrue(Files.exists(WorldFiles.backup(saves, backups, "海")));
    }

    @Test
    void refusesUnknownSaveAndNestedOutput() {
        assertThrows(IOException.class, () -> WorldFiles.world(saves, "../other"));
        assertThrows(IOException.class, () -> WorldFiles.world(saves, "海/../海"));
        assertThrows(IOException.class, () -> WorldFiles.backup(saves, dir.resolve("backup"), "海"));
    }

    @Test
    void refusesLinksAndRemovesPartialArchives() throws IOException {
        try {
            Files.createSymbolicLink(dir.resolve("alias"), dir.resolve("level.dat"));
        } catch (FileSystemException | UnsupportedOperationException unavailable) {
            Assumptions.abort("Symlinks unavailable");
        }
        assertThrows(IOException.class, () -> WorldFiles.backup(saves, backups, "海"));
        try (var files = Files.list(backups)) { assertEquals(0, files.count()); }
        assertEquals("level", Files.readString(dir.resolve("level.dat")));
    }

    @Test
    void metadataSurvivesRestartAndPinsSortBeforeRecency() throws IOException {
        Path file = root.resolve("config/shelf.properties");
        var index = new ShelfIndex(file);
        var worlds = List.of(new World("a", "New", "26.4", 2, false),
                new World("b", "Old", "1.20.1", 1, false));
        index.update("b", true, "建築", "2026-12-12");
        var reloaded = new ShelfIndex(file);
        assertEquals(worlds.get(1), reloaded.search(worlds, "", false).get(0));
        assertEquals(List.of(worlds.get(1)), reloaded.search(worlds, "建築", true));
        assertEquals(List.of(worlds.get(0)), reloaded.search(worlds, "26.4", false));
        assertEquals("2026-12-12", reloaded.lastBackup("b"));
    }
}
