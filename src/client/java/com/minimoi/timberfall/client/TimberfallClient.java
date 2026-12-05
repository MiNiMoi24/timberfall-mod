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
	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Timberfall.MOD_ID, "main"));
		// Default: the key under Escape (² on AZERTY, ` on QWERTY). Rebindable in Controls.
		KeyMapping toggleKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.timberfall.toggle", InputConstants.Type.KEYBOARD, InputConstants.KEY_GRAVE, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggleKey.consumeClick()) {
				if (client.player != null && ClientPlayNetworking.canSend(TogglePayload.TYPE)) {
					ClientPlayNetworking.send(new TogglePayload());
				}
			}
		});
	}
}
