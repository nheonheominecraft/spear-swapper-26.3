package com.s0ftpulse.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.s0ftpulse.client.mixin.SpearHelperClientMixin;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Set;

public class SpearHelperClient implements ClientModInitializer {
	public static final String MOD_ID = "spearhelper";

	private static final Set<Item> SPEARS = Set.of(
			Items.WOODEN_SPEAR, Items.STONE_SPEAR, Items.COPPER_SPEAR, Items.GOLDEN_SPEAR,
			Items.IRON_SPEAR, Items.DIAMOND_SPEAR, Items.NETHERITE_SPEAR
	);

	public KeyMapping swapAndClickKey;
	private int originalSlot = -1;

	@Override
	public void onInitializeClient() {
		// Добавляем кнопку в меню настроек управления
		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(MOD_ID, "main"));

		swapAndClickKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.spearhelper.swap_click",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_R,
				category
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null || client.level == null) return;

			if (!swapAndClickKey.isDown()) {
				originalSlot = -1;
				return;
			}

			if (originalSlot == -1) {
				originalSlot = client.player.getInventory().getSelectedSlot();
			}

			if (client.player.getAttackStrengthScale(0) < 1.0f) return;

			int spearSlot = findLungeSpear(client);
			if (spearSlot == -1) return;

			client.player.getInventory().setSelectedSlot(spearSlot);
			// Имитируем обычное нажатие ЛКМ
			((SpearHelperClientMixin) client).callStartAttack();
			client.player.getInventory().setSelectedSlot(originalSlot);
		});
	}

	private int findLungeSpear(Minecraft client) {
		for (int i = 0; i < 9; i++) {
			ItemStack stack = client.player.getInventory().getItem(i);
			if (SPEARS.contains(stack.getItem())) {
				return i;
			}
		}
		return -1;
	}
}
