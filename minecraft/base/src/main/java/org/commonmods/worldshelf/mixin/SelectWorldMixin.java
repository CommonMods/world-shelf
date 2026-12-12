package org.commonmods.worldshelf.mixin;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import org.commonmods.worldshelf.ShelfScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SelectWorldScreen.class)
abstract class SelectWorldMixin extends Screen {
    protected SelectWorldMixin(Component title) { super(title); }

    @Inject(method = "init", at = @At("TAIL"))
    private void worldShelf$addButton(CallbackInfo ci) {
        addRenderableWidget(Button.builder(Component.literal("World Shelf"), button -> ShelfScreen.open(this))
                .bounds(4, 3, 78, 20).build());
    }
}
