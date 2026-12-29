package io.github.chestsearch;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;

/**
 * Tells chests from the server's menus. The backpack, warps, shops and so on are sent as chests too, but their title is
 * custom text and no chest was clicked to open them.
 */
final class ChestFinder {
	private static final long CLICK_MILLIS = 3000;
	private static long clicked;
	/** The screen last looked at. Resizing the window sets the same screen up again. */
	private static Screen screen;
	private static boolean chest;

	private ChestFinder() { }

	static void register() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (level.isClientSide() && isChest(level.getBlockState(hit.getBlockPos()).getBlock())) {
				clicked = System.currentTimeMillis();
			}

			return InteractionResult.PASS;
		});
	}

	static boolean isChest(Screen opened) {
		if (opened != screen) {
			screen = opened;
			chest = opened instanceof AbstractContainerScreen<?> container
					&& (container.getMenu() instanceof ChestMenu || container.getMenu() instanceof ShulkerBoxMenu)
					&& (isChestTitle(opened.getTitle()) || System.currentTimeMillis() - clicked < CLICK_MILLIS);

			// One click opens one chest. A menu opened right after it is not a chest.
			if (chest) {
				clicked = 0;
			}
		}

		return chest;
	}

	static void closed() {
		screen = null;
	}

	private static boolean isChest(Block block) {
		return block instanceof ChestBlock || block instanceof EnderChestBlock || block instanceof BarrelBlock
				|| block instanceof ShulkerBoxBlock;
	}

	/** Minecraft's own title, such as "Large Chest" in the player's language. */
	private static boolean isChestTitle(Component title) {
		return title.getContents() instanceof TranslatableContents text && switch (text.getKey()) {
			case "container.chest", "container.chestDouble", "container.enderchest", "container.barrel",
					"container.shulkerBox" -> true;
			default -> false;
		};
	}
}
