package com.minimoi.timberfall.client;

import com.minimoi.timberfall.Timberfall;
import com.minimoi.timberfall.TogglePayload;
import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class TimberfallClient implements ClientModInitializer {
	/** GLFW key code of the key under Escape (² on AZERTY, ` on QWERTY). */
	private static final int KEY_UNDER_ESCAPE = 96;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Timberfall.MOD_ID, "main"));
		KeyMapping toggleKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.timberfall.toggle", InputConstants.Type.KEYBOARD, KEY_UNDER_ESCAPE, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggleKey.consumeClick()) {
				if (client.player != null && ClientPlayNetworking.canSend(TogglePayload.TYPE)) {
					ClientPlayNetworking.send(new TogglePayload());
				}
			}
		});
	}
}
