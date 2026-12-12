package org.commonmods.worldshelf;

import net.minecraft.client.gui.components.AbstractWidget;

final class Visibility {
    static void set(AbstractWidget widget, boolean visible) {
        widget.setVisible(visible);
    }
}
