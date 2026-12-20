package dev.glassmenu.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Items;

/** Keeps a Totem of Undying in the off hand, re-equipping one right after a pop. */
public final class AutoTotem extends Module {
	private static final int OFFHAND_SWAP_BUTTON = 40;
	private int cooldown;

	public AutoTotem() {
		super("Auto Totem", "Keeps a totem in your off hand");
	}

	@Override
	public void onTick(Minecraft mc) {
		if (!isEnabled()) return;
		LocalPlayer player = mc.player;
		if (player == null || mc.gameMode == null) return;

		if (cooldown > 0) {
			cooldown--;
			return;
		}
		// Only act with no screen open, so we always talk to the player's own inventory menu.
		if (mc.gui.screen() != null) return;
		if (player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return;

		Inventory inventory = player.getInventory();
		int index = -1;
		for (int i = 0; i < 36; i++) {
			if (inventory.getItem(i).is(Items.TOTEM_OF_UNDYING)) {
				index = i;
				break;
			}
		}
		if (index < 0) return;

		// Inventory index -> player menu slot id: hotbar 0-8 sits at 36-44, main inventory 9-35 stays put.
		int slotId = index < 9 ? index + 36 : index;
		mc.gameMode.handleContainerInput(player.inventoryMenu.containerId, slotId, OFFHAND_SWAP_BUTTON, ContainerInput.SWAP, player);
		cooldown = 2;
	}
}
