package org.commonmods.worldshelf;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.commonmods.worldshelf.ShelfIndex.World;

public final class ShelfScreen extends ShelfBackground {
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(task -> {
        Thread worker = new Thread(task, "World Shelf");
        worker.setDaemon(true);
        return worker;
    });
    private final Screen parent;
    private final List<Button> rows = new ArrayList<>();
    private List<World> worlds = List.of();
    private ShelfIndex index;
    private World selected;
    private String query = "";
    private boolean loaded, loading, alphabetical, busy;
    private int page, left, span;
    private Path saves, backups;
    private Button previous, next, sort;
    private StringWidget status, pageText;
    private EditBox group;

    private ShelfScreen(Screen parent) {
        super(Component.literal("World Shelf"));
        this.parent = parent;
    }

    public static void open(Screen parent) { Navigation.open(new ShelfScreen(parent)); }

    private static Component text(String key) { return Component.translatable("world_shelf." + key); }

    @Override
    protected void init() {
        span = Math.min(380, width - 16);
        left = (width - span) / 2;
        rows.clear();
        clearWidgets();
        if (selected != null) {
            details();
            return;
        }
        label(4, title);
        EditBox search = addRenderableWidget(new EditBox(font, left, 24, span - 104, 20, text("search")));
        search.setHint(text("search"));
        search.setValue(query);
        search.setResponder(value -> { query = value; page = 0; refresh(); });
        sort = button(left + span - 100, 24, 100, text(alphabetical ? "name" : "recent"), () -> {
            alphabetical = !alphabetical;
            page = 0;
            refresh();
        });
        for (int y = 50; y + 20 <= height - 47; y += 22) {
            int position = rows.size();
            rows.add(button(left, y, span, Component.empty(), () -> choose(position)));
        }
        status = label(height - 46, text("loading"));
        pageText = label(height - 24, Component.empty());
        previous = button(left, height - 25, 24, Component.literal("<"), () -> { page--; refresh(); });
        next = button(left + 28, height - 25, 24, Component.literal(">"), () -> { page++; refresh(); });
        button(left + span - 92, height - 25, 92, CommonComponents.GUI_DONE, this::onClose);
        if (!loaded && !loading) load();
        refresh();
    }

    private void load() {
        loading = true;
        var storage = minecraft.getLevelSource();
        saves = storage.getBaseDir();
        backups = storage.getBackupPath();
        var config = minecraft.gameDirectory.toPath().resolve("config/world-shelf.properties");
        CompletableFuture.supplyAsync(() -> {
            try {
                index = new ShelfIndex(config);
                return storage.loadLevelSummaries(storage.findLevelCandidates());
            } catch (Exception problem) {
                throw new java.util.concurrent.CompletionException(problem);
            }
        }, IO).thenCompose(result -> result).whenCompleteAsync((summaries, error) -> {
            loading = false;
            if (error != null) {
                center(status, text("read_error"));
                return;
            }
            worlds = summaries.stream().map(s -> new World(s.getLevelId(), s.getLevelName(),
                    s.getWorldVersionName().getString(), s.getLastPlayed(), s.isLocked() || s.isDisabled())).toList();
            loaded = true;
            refresh();
        }, minecraft);
    }

    private void refresh() {
        boolean ready = loaded && !rows.isEmpty();
        List<World> filtered = ready ? index.search(worlds, query, alphabetical) : List.of();
        int pages = ready ? Math.max(1, (filtered.size() + rows.size() - 1) / rows.size()) : 1;
        page = Math.min(Math.max(0, page), pages - 1);
        center(pageText, Component.literal((page + 1) + " / " + pages));
        previous.active = page > 0;
        next.active = page + 1 < pages;
        sort.setMessage(text(alphabetical ? "name" : "recent"));
        for (int row = 0; row < rows.size(); row++) {
            Button button = rows.get(row);
            int slot = page * rows.size() + row;
            Visibility.set(button, slot < filtered.size());
            if (slot >= filtered.size()) continue;
            World world = filtered.get(slot);
            String date = Instant.ofEpochMilli(world.played()).atZone(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT));
            String label = (index.pinned(world.id()) ? "\u2605 " : "") + world.name()
                    + "   " + world.version() + "   " + date + "   " + index.group(world.id());
            button.setMessage(Component.literal(font.plainSubstrByWidth(label, span - 12)));
            button.setTooltip(Tooltip.create(Component.literal(label + "\n" + world.id())));
        }
        if (loaded) center(status, filtered.isEmpty() ? text("empty") : Component.empty());
    }

    private void choose(int row) {
        selected = index.search(worlds, query, alphabetical).get(page * rows.size() + row);
        init();
    }

    private void details() {
        World world = selected;
        String id = world.id();
        label(5, Component.literal(font.plainSubstrByWidth(world.name() + "   " + world.version(), span)));
        StringWidget size = label(23, text("calculating"));
        String last = index.lastBackup(id);
        label(40, last.isEmpty() ? text("no_backup")
                : text("last").copy().append(" " + last));
        int half = (span - 4) / 2;
        int right = left + half + 4;
        group = addRenderableWidget(new EditBox(font, left, 64, half, 20, text("group")));
        group.setHint(text("group"));
        group.setMaxLength(40);
        group.setValue(index.group(id));
        button(right, 64, half, text("save_group"), () -> save(index.pinned(id)));
        button(left, 88, half, text(index.pinned(id) ? "unpin" : "pin"), () -> {
            if (save(!index.pinned(id))) init();
        });
        button(right, 88, half, text("folder"), () -> {
            try {
                Path dir = WorldFiles.world(saves, id);
                Navigation.openFolder(dir);
            } catch (Exception error) { center(status, text("open_error")); }
        });
        Button archive = button(left, 112, half, text("backup"), () -> backup(world));
        archive.active = !world.locked() && !busy;
        button(right, 112, half, text("backups"), () -> {
            try { Navigation.openFolder(backups); }
            catch (Exception error) { center(status, text("open_error")); }
        });
        status = label(134, busy ? text("working") : world.locked() ? text("locked") : Component.empty());
        button(left + span / 2 - 50, height - 24, 100, CommonComponents.GUI_BACK, this::onClose);
        IO.execute(() -> {
            try {
                long bytes = WorldFiles.size(saves, id);
                String sizeText = String.format(Locale.ROOT, "%.1f MiB", bytes / 1048576.0);
                minecraft.execute(() -> center(size, Component.literal(sizeText)));
            } catch (IOException error) {
                minecraft.execute(() -> center(size, text("read_error")));
            }
        });
    }

    private boolean save(boolean pin) {
        String id = selected.id();
        try {
            index.update(id, pin, group.getValue(), index.lastBackup(id));
            center(status, text("saved"));
            return true;
        } catch (IOException error) {
            center(status, text("write_error"));
            return false;
        }
    }

    private void backup(World world) {
        if (busy || !save(index.pinned(world.id()))) return;
        busy = true;
        init();
        IO.execute(() -> {
            try {
                Path result = WorldFiles.backup(saves, backups, world.id());
                minecraft.execute(() -> finish(world, result));
            } catch (Exception error) {
                minecraft.execute(() -> finish(world, null));
            }
        });
    }

    private void finish(World world, Path result) {
        busy = false;
        Component message = text("backup_error");
        if (result != null) {
            try {
                String date = result.getFileName().toString().substring(0, 16).replace('_', ' ');
                index.update(world.id(), index.pinned(world.id()), index.group(world.id()), date);
                message = text("verified");
            } catch (IOException error) { message = text("write_error"); }
        }
        if (selected != null) init();
        center(status, message);
    }

    private Button button(int x, int y, int width, Component label, Runnable action) {
        return addRenderableWidget(Button.builder(label, b -> action.run()).bounds(x, y, width, 20).build());
    }

    private StringWidget label(int y, Component message) {
        StringWidget label = addRenderableWidget(new StringWidget(left, y, span, 16, message, font));
        center(label, message);
        return label;
    }

    private void center(StringWidget label, Component message) {
        // The page counter sits between the two arrows and Done.
        int start = label == pageText ? left + 56 : left;
        int available = label == pageText ? span - 152 : span;
        int measured = Math.min(available, font.width(message));
        label.setMessage(message);
        label.setWidth(measured);
        label.setX(start + (available - measured) / 2);
    }

    @Override
    public void onClose() {
        if (selected != null) {
            selected = null;
            init();
        } else Navigation.open(parent);
    }
}
