package org.commonmods.worldshelf;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import static java.nio.file.LinkOption.NOFOLLOW_LINKS;

/** Handles closed saves only. No file in a save is changed by a backup. */
public final class WorldFiles {
    private WorldFiles() {}

    public static Path world(Path saves, String id) throws IOException {
        Path root = saves.toAbsolutePath().normalize();
        Path dir = root.resolve(id).normalize();
        if (!root.equals(dir.getParent()) || !dir.getFileName().toString().equals(id)
                || !Files.isDirectory(dir, NOFOLLOW_LINKS)
                || !Files.isRegularFile(dir.resolve("level.dat"), NOFOLLOW_LINKS)) {
            throw new IOException("Not a local world");
        }
        return dir;
    }

    public static long size(Path saves, String id) throws IOException {
        long[] bytes = {0};
        walk(world(saves, id), (path, attrs) -> bytes[0] += attrs.size());
        return bytes[0];
    }

    private interface FileAction {
        void accept(Path path, BasicFileAttributes attrs) throws IOException;
    }

    private static void walk(Path dir, FileAction action) throws IOException {
        Files.walkFileTree(dir, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                if (!attrs.isRegularFile()) throw new IOException("Unsupported link or special file");
                if (!file.equals(dir.resolve("session.lock"))) action.accept(file, attrs);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    public static Path backup(Path saves, Path backups, String id) throws IOException {
        Path dir = world(saves, id);
        Path output = backups.toAbsolutePath().normalize();
        if (output.startsWith(saves.toAbsolutePath().normalize()) || Files.isSymbolicLink(output)) {
            throw new IOException("Unsafe backup folder");
        }
        Files.createDirectories(output);
        if (output.toRealPath().startsWith(saves.toRealPath())) throw new IOException("Nested backup folder");
        // Never create or replace a world's lock file. Imported saves must be opened and closed once.
        try (var channel = FileChannel.open(dir.resolve("session.lock"), StandardOpenOption.WRITE, NOFOLLOW_LINKS);
             var lock = channel.tryLock()) {
            if (lock == null) throw new IOException("World is in use");
            Path tmp = Files.createTempFile(output, ".world-shelf-", ".part");
            try {
                write(dir, tmp);
                verify(tmp, id);
                String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("uuuu-MM-dd_HH-mm-ss-SSS"));
                return Files.move(tmp, output.resolve(stamp + "_" + id + ".zip"));
            } finally {
                Files.deleteIfExists(tmp);
            }
        } catch (OverlappingFileLockException busy) {
            throw new IOException("World is in use", busy);
        }
    }

    private static void write(Path dir, Path tmp) throws IOException {
        try (var zip = new ZipOutputStream(Files.newOutputStream(tmp))) {
            walk(dir, (path, attrs) -> {
                String entry = dir.getParent().relativize(path).toString().replace(java.io.File.separatorChar, '/');
                if (entry.contains("\\") || entry.contains(":")) throw new IOException("Unsafe archive name");
                ZipEntry file = new ZipEntry(entry);
                file.setTime(attrs.lastModifiedTime().toMillis());
                zip.putNextEntry(file);
                try (var stream = Files.newInputStream(path, NOFOLLOW_LINKS)) {
                    if (stream.transferTo(zip) != attrs.size()) throw new IOException("File changed during backup");
                }
                zip.closeEntry();
            });
        }
    }

    static void verify(Path path, String id) throws IOException {
        try (var archive = new java.util.zip.ZipFile(path.toFile());
             var zip = new ZipInputStream(Files.newInputStream(path))) {
            int entries = 0;
            for (ZipEntry entry; (entry = zip.getNextEntry()) != null; ) {
                zip.transferTo(OutputStream.nullOutputStream()); // Read to EOF to validate each CRC.
                entries++;
            }
            if (archive.getEntry(id + "/level.dat") == null || entries != archive.size()) {
                throw new IOException("Incomplete archive");
            }
        }
    }
}
