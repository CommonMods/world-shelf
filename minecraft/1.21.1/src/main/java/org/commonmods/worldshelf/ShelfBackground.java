package org.commonmods.worldshelf;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

// From 1.21.1 the default screen renders its own background.
abstract class ShelfBackground extends Screen {
    ShelfBackground(Component title) {
        super(title);
    }
}
