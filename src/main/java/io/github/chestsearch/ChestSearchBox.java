package io.github.chestsearch;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.chestsearch.core.ItemSearch;
import io.github.chestsearch.mixin.AbstractContainerScreenAccessor;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** The search box of one open chest, and the light on what it finds. */
final class ChestSearchBox {
	private static final int HEIGHT = 14;
	private static final int DIM = 0xC8101010;
	private static final int GLOW = 0x5AFFD24A;
	private static final int EDGE = 0xFFFFD24A;
	private static final int TEXT = 0xFFFFFFFF;
	private static final int NOTHING_FOUND = 0xFFFF6B6B;

	/** Kept until the game closes, to look for one item in chest after chest. */
	static String typed = "";
	/** The box on the open screen and the slots lit in the last frame, for the in-game test. */
	static ChestSearchBox open;
	List<Integer> lit = List.of();
	List<Integer> dimmed = List.of();

	final EditBox box;
	private final AbstractContainerScreen<?> screen;
	private final int left;
	private final int top;
	private ItemSearch search = new ItemSearch(typed);
	private boolean pressed;

	private ChestSearchBox(AbstractContainerScreen<?> screen) {
		this.screen = screen;
		AbstractContainerScreenAccessor panel = (AbstractContainerScreenAccessor) screen;
		left = panel.chestsearch$left();
		top = panel.chestsearch$top();
		int width = panel.chestsearch$width();
		boolean above = top >= HEIGHT + 3;
		// With no room above the chest, it goes beside the title.
		box = new EditBox(Minecraft.getInstance().font, above ? left : left + width - 91, above ? top - HEIGHT - 2 : top + 2,
				above ? width : 84, HEIGHT, Component.literal("Search this chest"));
		box.setMaxLength(50);
		box.setHint(Component.literal(above ? "Search this chest..." : "Search...").withStyle(ChatFormatting.GRAY));
		box.setValue(typed);
		box.setResponder(text -> {
			typed = text;
			search = new ItemSearch(text);
		});
	}

	static void addTo(AbstractContainerScreen<?> screen) {
		ChestSearchBox added = new ChestSearchBox(screen);
		open = added;
		Screens.getWidgets(screen).add(added.box);
		ScreenEvents.afterForeground(screen).register((current, graphics) -> added.light(graphics));
		ScreenKeyboardEvents.allowKeyPress(screen).register((current, event) -> added.allowKey(event));
		ScreenMouseEvents.allowMouseClick(screen).register((current, event) -> added.allowClick(event));
		ScreenMouseEvents.allowMouseRelease(screen).register((current, event) -> added.allowRelease());
		ScreenEvents.remove(screen).register(current -> {
			open = null;
			ChestFinder.closed();
		});
	}

	/** Drawn over the items, but under tooltips and the item on the cursor. */
	private void light(GuiGraphicsExtractor graphics) {
		List<Integer> found = new ArrayList<>();
		List<Integer> others = new ArrayList<>();

		if (!search.isEmpty()) {
			for (Slot slot : screen.getMenu().slots) {
				// Only the chest, not the player's own items below it.
				if (slot.container instanceof Inventory) {
					continue;
				}

				int x = left + slot.x;
				int y = top + slot.y;

				if (slot.hasItem() && search.matches(slot.getItem().getHoverName().getString())) {
					found.add(slot.index);
					graphics.fill(x, y, x + 16, y + 16, GLOW);
					graphics.outline(x - 1, y - 1, 18, 18, EDGE);
				} else {
					others.add(slot.index);
					graphics.fill(x, y, x + 16, y + 16, DIM);
				}
			}
		}

		lit = found;
		dimmed = others;
		box.setTextColor(!search.isEmpty() && found.isEmpty() ? NOTHING_FOUND : TEXT);
	}

	/** While typing, no key reaches the chest: E would close it, Q would drop an item and numbers would swap items. */
	private boolean allowKey(KeyEvent event) {
		if (!box.isFocused() || event.key() == InputConstants.KEY_ESCAPE) {
			return true;
		}

		if (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER
				|| event.key() == InputConstants.KEY_TAB) {
			screen.setFocused(null);
		} else {
			box.keyPressed(event);
		}

		return false;
	}

	private boolean allowClick(MouseButtonEvent event) {
		pressed = box.isMouseOver(event.x(), event.y());

		if (!pressed) {
			if (box.isFocused()) {
				screen.setFocused(null);
			}

			return true;
		}

		if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
			box.setValue("");
			screen.setFocused(box);
			return false;
		}

		return true;
	}

	/** The chest takes a release outside its slots as "drop the item on the cursor", so it must not see this one. */
	private boolean allowRelease() {
		if (!pressed) {
			return true;
		}

		pressed = false;
		screen.setDragging(false);
		return false;
	}
}
