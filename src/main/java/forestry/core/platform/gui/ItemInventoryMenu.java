package forestry.core.platform.gui;

import forestry.core.platform.gui.slots.SlotLocked;
import forestry.core.platform.inventory.ItemInventory;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public abstract class ItemInventoryMenu<I extends ItemInventory> extends ForestryMenu {
	protected final I inventory;

	protected ItemInventoryMenu(int containerId, I inventory, Inventory playerInventory, int xInv, int yInv, MenuType<?> type) {
		super(containerId, type, playerInventory.player);
		this.inventory = inventory;

		addPlayerInventory(playerInventory, xInv, yInv);
	}

	@Override
	protected void addHotbarSlot(Inventory playerInventory, int slot, int x, int y) {
		ItemStack stackInSlot = playerInventory.getItem(slot);

		if (this.inventory.isParentItemInventory(stackInSlot)) {
			addSlot(new SlotLocked(playerInventory, slot, x, y));
		} else {
			addSlot(new Slot(playerInventory, slot, x, y));
		}
	}

	@Override
	protected final boolean canAccess(Player player) {
		return stillValid(player);
	}

	@Override
	public final boolean stillValid(Player PlayerEntity) {
		// server only, the client's held stack can have a different UID until it syncs
		if (this.player != null && !this.inventory.isParentHeld()) {
			return false;
		}
		return this.inventory.stillValid(PlayerEntity);
	}

	@Override
	public void clicked(int slotId, int button, ClickType clickTypeIn, Player player) {
		// prevent swapping the item out of offhand while inventory is open
		if (clickTypeIn == ClickType.SWAP && button == Inventory.SLOT_OFFHAND && this.inventory.isParentItemInventory(player.getOffhandItem())) {
			return;
		}

		super.clicked(slotId, button, clickTypeIn, player);

		if (slotId > 0) {
            this.inventory.onSlotClick(this.slots.get(slotId).getSlotIndex(), player);
		}
	}

	public I getItemInventory() {
		return this.inventory;
	}

}
