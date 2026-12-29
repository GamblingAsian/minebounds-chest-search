package io.github.chestsearch;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ChestSearchClient implements ClientModInitializer {
	public static final String MOD_ID = "chestsearch";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		AutoUpdater.start();
		ChestFinder.register();

		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (ChestFinder.isChest(screen)) {
				ChestSearchBox.addTo((AbstractContainerScreen<?>) screen);
			}
		});

		// The updater runs on its own thread, and at launch there is no chat to write to yet.
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			String notice = AutoUpdater.notice;

			if (notice != null && client.player != null) {
				AutoUpdater.notice = null;
				say(notice);
			}
		});

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
				dispatcher.register(ClientCommands.literal("updatechestsearch").executes(context -> {
					say("Checking GitHub for updates...");
					AutoUpdater.checkNow();
					return 1;
				})));
	}

	/** Writes to the player's own chat. Nothing is sent to the server. */
	private static void say(String text) {
		Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(
				Component.literal("[Chest Search] ").withStyle(ChatFormatting.GOLD)
						.append(Component.literal(text).withStyle(ChatFormatting.GRAY)));
	}
}
