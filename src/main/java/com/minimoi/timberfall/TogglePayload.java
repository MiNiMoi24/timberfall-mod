package com.minimoi.timberfall;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Sent by the client when the player presses the toggle key. */
public record TogglePayload() implements CustomPacketPayload {
	public static final Type<TogglePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Timberfall.MOD_ID, "toggle"));
	public static final StreamCodec<FriendlyByteBuf, TogglePayload> CODEC = StreamCodec.unit(new TogglePayload());

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
