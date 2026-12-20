package dev.glassmenu;

import com.mojang.blaze3d.platform.InputConstants;
import dev.glassmenu.gui.GlassScreen;
import dev.glassmenu.module.Modules;
import dev.glassmenu.render.BlockHighlightRenderer;

import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

public final class GlassMenuClient implements ClientModInitializer {
	public static final String MOD_ID = "glassmenu";

	public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
			Identifier.fromNamespaceAndPath(MOD_ID, "main"));

	/**
	 * Opens the menu. Default is "/" (note: vanilla also uses "/" for "open chat with a command";
	 * you can rebind either one in Options > Controls).
	 */
	public static final KeyMapping OPEN_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.glassmenu.open",
			InputConstants.Type.KEYBOARD,
			InputConstants.KEY_SLASH,
			CATEGORY));

	@Override
	public void onInitializeClient() {
		BlockHighlightRenderer.init();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (OPEN_KEY.consumeClick()) {
				if (client.player != null && client.gui.screen() == null) {
					client.gui.setScreen(new GlassScreen());
				}
			}
			Modules.tick(client);
		});
	}
}
