package org.commonmods.worldshelf;

import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

final class Navigation {
    static void open(Screen screen) {
        Minecraft.getInstance().gui.setScreen(screen);
    }

    static void openFolder(Path path) {
        net.minecraft.util.Util.getPlatform().openPath(path);
    }
}
