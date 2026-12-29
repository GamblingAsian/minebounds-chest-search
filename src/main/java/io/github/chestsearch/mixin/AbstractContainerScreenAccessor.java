package io.github.chestsearch.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Where the chest's panel is on the screen. */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
	@Accessor("leftPos")
	int chestsearch$left();

	@Accessor("topPos")
	int chestsearch$top();

	@Accessor("imageWidth")
	int chestsearch$width();
}
