package com.minimoi.timberfall;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

public class Timberfall implements ModInitializer {
	public static final String MOD_ID = "timberfall";

	/** Maximum number of logs felled at once. */
	private static final int MAX_LOGS = 256;

	/** Players who turned tree felling off with the toggle key. */
	private static final Set<UUID> DISABLED = new HashSet<>();

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.serverboundPlay().register(TogglePayload.TYPE, TogglePayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(TogglePayload.TYPE, (payload, context) -> {
			Player player = context.player();
			UUID id = player.getUUID();
			boolean nowOn;
			if (DISABLED.remove(id)) {
				nowOn = true;
			} else {
				DISABLED.add(id);
				nowOn = false;
			}
			player.sendSystemMessage(Component.translatable(nowOn ? "message.timberfall.on" : "message.timberfall.off"));
		});

		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (!(level instanceof ServerLevel serverLevel)) return;
			if (!state.is(BlockTags.LOGS)) return;
			if (player.isShiftKeyDown()) return;
			if (DISABLED.contains(player.getUUID())) return;
			ItemStack tool = player.getMainHandItem();
			if (!tool.is(ItemTags.AXES)) return;
			fell(serverLevel, player, pos, tool);
		});
	}

	private static void fell(ServerLevel level, Player player, BlockPos origin, ItemStack tool) {
		List<BlockPos> logs = new ArrayList<>();
		Set<BlockPos> visited = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		boolean natural = false;

		visited.add(origin);
		queue.add(origin);

		while (!queue.isEmpty() && logs.size() < MAX_LOGS) {
			BlockPos current = queue.poll();
			for (int dx = -1; dx <= 1; dx++) {
				for (int dy = -1; dy <= 1; dy++) {
					for (int dz = -1; dz <= 1; dz++) {
						if (dx == 0 && dy == 0 && dz == 0) continue;
						BlockPos next = current.offset(dx, dy, dz);
						if (!visited.add(next)) continue;
						BlockState state = level.getBlockState(next);
						if (state.is(BlockTags.LOGS)) {
							logs.add(next);
							queue.add(next);
							if (logs.size() >= MAX_LOGS) break;
						} else if (!natural && isNaturalCanopy(state)) {
							natural = true;
						}
					}
				}
			}
		}

		// Only fell real trees: player builds have no natural leaves around them.
		if (!natural || logs.isEmpty()) return;

		// Fell from the bottom up so the tree drops naturally.
		logs.sort((a, b) -> Integer.compare(a.getY(), b.getY()));
		boolean creative = player.isCreative();
		for (BlockPos pos : logs) {
			if (!creative && tool.isEmpty()) break;
			if (level.destroyBlock(pos, !creative, player) && !creative) {
				tool.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
			}
		}
	}

	private static boolean isNaturalCanopy(BlockState state) {
		if (state.is(BlockTags.LEAVES)) {
			return state.hasProperty(LeavesBlock.PERSISTENT) && !state.getValue(LeavesBlock.PERSISTENT);
		}
		return state.is(BlockTags.WART_BLOCKS) || state.is(Blocks.SHROOMLIGHT);
	}
}
