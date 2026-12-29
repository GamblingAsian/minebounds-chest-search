package io.github.chestsearch;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.chestsearch.mixin.AbstractContainerScreenAccessor;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Searches chests in the real game by mouse and keyboard, with JEI installed. */
public final class ChestSearchGameTest implements FabricClientGameTest {
	private ClientGameTestContext context;
	private TestSingleplayerContext world;

	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		context.getInput().resizeWindow(1400, 900);
		scale(2);

		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			world = singleplayer;
			// Survival, so that a dropped or swapped item really leaves its slot.
			run("gamemode survival @a");
			run("fill -3 99 -3 3 99 3 minecraft:stone");
			run("fill -3 100 -3 3 104 3 minecraft:air");
			run("setblock 0 100 2 minecraft:chest[facing=north]");
			item(0, "minecraft:diamond_sword", "Alchemist's Sword");
			item(4, "minecraft:gunpowder", "Mystic Ash");
			item(10, "minecraft:gunpowder", "\uE001 §dMystic Ash");
			item(13, "minecraft:gunpowder", "Ashen Rock");
			item(20, "minecraft:bow", "Bow of the Ancients");
			run("item replace entity @a hotbar.0 with minecraft:gunpowder[custom_name='Mystic Ash'] 5");
			run("tp @a 0.5 100 0.5 0 35");
			context.waitTicks(20);
			finds();
			typing();
			remembersAndClears();
			heldItem();
			small();
			renamed();
			menus();
		}
	}

	private void finds() {
		openChest();
		check("nothing is lit or dimmed before typing", lit().isEmpty() && dimmed().isEmpty());
		context.takeScreenshot("empty-box");
		clickBox(InputConstants.MOUSE_BUTTON_LEFT);
		type("ash mystic");
		check("both Mystic Ash light up: " + lit(), lit().equals(List.of(4, 10)));
		check("the other 25 slots dim, not the player's: " + dimmed(), dimmed().size() == 25 && dimmed().stream().allMatch(slot -> slot < 27));
		context.takeScreenshot("found");
		clear();
		type("zzz");
		check("nothing found", lit().isEmpty() && dimmed().size() == 27);
		context.takeScreenshot("nothing-found");
		clear();
	}

	/** E, Q, numbers and JEI's R, U and A must only type. */
	private void typing() {
		clickBox(InputConstants.MOUSE_BUTTON_LEFT);
		moveToSlot(4);

		for (int key : new int[] {InputConstants.KEY_E, InputConstants.KEY_Q, InputConstants.KEY_1, InputConstants.KEY_R,
				InputConstants.KEY_U, InputConstants.KEY_A}) {
			context.getInput().pressKey(key);
			context.waitTicks(3);
		}

		check("the chest is still open", box() != null);
		check("no item moved", chestName(4).equals("Mystic Ash") && chestCount(4) == 1);
		clear();
		type("bow");
		context.getInput().pressKey(InputConstants.KEY_BACKSPACE);
		context.waitTicks(3);
		check("Backspace deletes a letter", ChestSearchBox.typed.equals("bo") && lit().equals(List.of(20)));
		context.getInput().pressKey(InputConstants.KEY_RETURN);
		context.waitTicks(3);
		check("Enter leaves the box", !focused());
		context.getInput().pressKey(InputConstants.KEY_TAB);
		context.waitTicks(3);
		check("Tab goes to the box", focused());
		clickSlot(0);
		check("clicking an item leaves the box and picks it up", !focused() && carried().equals("Alchemist's Sword"));
		clickSlot(0);
		check("and puts it back", carried().isEmpty() && chestName(0).equals("Alchemist's Sword"));
	}

	private void remembersAndClears() {
		context.getInput().pressKey(InputConstants.KEY_E);
		context.waitForScreen(null);
		openChest();
		check("the next chest is searched right away", ChestSearchBox.typed.equals("bo") && lit().equals(List.of(20)) && !focused());
		clickBox(InputConstants.MOUSE_BUTTON_RIGHT);
		check("right-click clears", ChestSearchBox.typed.isEmpty() && dimmed().isEmpty() && focused());
		context.getInput().pressKey(InputConstants.KEY_ESCAPE);
		context.waitForScreen(null);
	}

	/** Minecraft drops the item on the cursor when you click outside the chest. The box is outside it. */
	private void heldItem() {
		openChest();
		clickSlot(0);
		check("holding the sword", carried().equals("Alchemist's Sword"));
		clickBox(InputConstants.MOUSE_BUTTON_LEFT);
		clickBox(InputConstants.MOUSE_BUTTON_RIGHT);
		check("still holding it after clicking the box: " + carried(), carried().equals("Alchemist's Sword"));
		clickSlot(0);
		check("put back", chestName(0).equals("Alchemist's Sword"));
		close();
	}

	/** So little room that the box goes beside the title. */
	private void small() {
		context.getInput().resizeWindow(960, 540);
		scale(2);
		context.waitTicks(5);
		openMenu(Component.translatable("container.chestDouble"), 6);
		check("a large chest from the server has the box", box() != null);
		clickBox(InputConstants.MOUSE_BUTTON_LEFT);
		type("mystic");
		check("found: " + lit(), lit().equals(List.of(50)));
		context.takeScreenshot("large-chest");
		context.getInput().resizeWindow(854, 480);
		context.waitTicks(5);
		check("still there after the window got smaller", box() != null && lit().equals(List.of(50)));
		int[] place = on(ignored -> new int[] {box().box.getY(), box().box.getBottom()});
		check("inside the window: " + place[0], place[0] >= 0);
		context.takeScreenshot("small-window");
		clear();
		close();
		context.getInput().resizeWindow(1400, 900);
		context.waitTicks(5);
	}

	private void renamed() {
		run("setblock 0 100 2 minecraft:barrel{CustomName:'Loot'}");
		openChest();
		check("a renamed barrel has the box", box() != null);
		close();
	}

	private void menus() {
		openMenu(Component.literal("Backpack"), 3);
		check("the server's menus have no box, also right after a chest", box() == null);
		context.takeScreenshot("server-menu");
		close();
		context.runOnClient(client -> client.gui.setScreen(new InventoryScreen(client.player)));
		context.waitTicks(5);
		check("the inventory has no box", box() == null);
		close();
	}

	private void item(int slot, String item, String name) {
		run("item replace block 0 100 2 container." + slot + " with " + item + "[custom_name='" + name.replace("'", "\\'") + "']");
	}

	/** By right-clicking the block in front of the player. */
	private void openChest() {
		context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_RIGHT);
		context.waitTick();
		context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_RIGHT);
		until("the chest opens", () -> on(screen -> screen != null));
		context.waitTicks(5);
	}

	/** As a server does it, with Mystic Ash in the last row or the first. */
	private void openMenu(Component title, int rows) {
		world.getServer().runOnServer(server -> {
			var stack = new ItemStack(Items.GUNPOWDER);
			stack.set(DataComponents.CUSTOM_NAME, Component.literal("Mystic Ash"));
			SimpleContainer items = new SimpleContainer(rows * 9);
			items.setItem(rows == 6 ? 50 : 4, stack);
			server.getPlayerList().getPlayers().getFirst().openMenu(new SimpleMenuProvider((id, inventory, who) -> rows == 6
					? ChestMenu.sixRows(id, inventory, items) : ChestMenu.threeRows(id, inventory, items), title));
		});
		until("the menu opens", () -> on(screen -> screen != null));
		context.waitTicks(5);
	}

	private void close() {
		context.runOnClient(client -> client.player.closeContainer());
		context.runOnClient(client -> client.gui.setScreen(null));
		context.waitTicks(5);
	}

	private void type(String text) {
		context.getInput().typeChars(text);
		context.waitTicks(3);
	}

	private void clear() {
		clickBox(InputConstants.MOUSE_BUTTON_RIGHT);
	}

	private void clickBox(int button) {
		double[] at = on(ignored -> new double[] {box().box.getX() + 30, box().box.getY() + 7});
		move(at[0], at[1]);
		click(button);
	}

	private void moveToSlot(int index) {
		double[] at = on(screen -> {
			var panel = (AbstractContainerScreenAccessor) screen;
			var slot = screen.getMenu().getSlot(index);
			return new double[] {panel.chestsearch$left() + slot.x + 8, panel.chestsearch$top() + slot.y + 8};
		});
		move(at[0], at[1]);
	}

	private void clickSlot(int index) {
		moveToSlot(index);
		click(InputConstants.MOUSE_BUTTON_LEFT);
		// Longer than a double-click.
		context.waitTicks(10);
	}

	private void move(double x, double y) {
		double scale = context.computeOnClient(client -> (double) client.getWindow().getGuiScale());
		context.getInput().setCursorPos(x * scale, y * scale);
		context.waitTick();
	}

	private void click(int button) {
		context.getInput().holdMouse(button);
		context.waitTick();
		context.getInput().releaseMouse(button);
		context.waitTicks(3);
	}

	private static ChestSearchBox box() {
		return ChestSearchBox.open;
	}

	private List<Integer> lit() {
		return context.computeOnClient(client -> box().lit);
	}

	private List<Integer> dimmed() {
		return context.computeOnClient(client -> box().dimmed);
	}

	private boolean focused() {
		return context.computeOnClient(client -> box().box.isFocused());
	}

	private String carried() {
		return on(screen -> screen.getMenu().getCarried().isEmpty() ? "" : screen.getMenu().getCarried().getHoverName().getString());
	}

	private String chestName(int slot) {
		return on(screen -> screen.getMenu().getSlot(slot).getItem().getHoverName().getString());
	}

	private int chestCount(int slot) {
		return on(screen -> screen.getMenu().getSlot(slot).getItem().getCount());
	}

	/** The open container screen, or null. */
	private <T> T on(Function<AbstractContainerScreen<?>, T> action) {
		return context.computeOnClient(client -> action.apply(client.gui.screen() instanceof AbstractContainerScreen<?> screen ? screen : null));
	}

	private void scale(int size) {
		context.runOnClient(client -> {
			client.options.guiScale().set(size);
			client.resizeGui();
		});
	}

	private void run(String command) {
		world.getServer().runCommand(command);
		context.waitTicks(2);
	}

	private void until(String what, BooleanSupplier done) {
		long end = System.currentTimeMillis() + 15_000;

		while (!done.getAsBoolean() && System.currentTimeMillis() < end) {
			context.waitTick();
		}

		check(what, done.getAsBoolean());
	}

	private void check(String what, boolean ok) {
		if (!ok) {
			context.takeScreenshot("failed");
			throw new AssertionError(what);
		}

		ChestSearchClient.LOGGER.info("[test] {} OK", what);
	}
}
