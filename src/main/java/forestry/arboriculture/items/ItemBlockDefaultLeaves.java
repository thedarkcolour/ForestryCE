package forestry.arboriculture.items;

import forestry.arboriculture.blocks.BlockAbstractLeaves;
import forestry.arboriculture.blocks.ForestryLeafType;
import forestry.core.items.ItemBlockForestry;
import forestry.core.items.definitions.IColoredItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemBlockDefaultLeaves extends ItemBlockForestry<BlockAbstractLeaves> implements IColoredItem {
	private final ForestryLeafType type;

	public ItemBlockDefaultLeaves(BlockAbstractLeaves block, ForestryLeafType type) {
		super(block);
		this.type = type;
	}

	@Override
	public Component getName(ItemStack stack) {
		return ItemBlockLeaves.getDisplayName(this.type.getIndividual().getSpecies());
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public int getColorFromItemStack(ItemStack stack, int renderPass) {
		BlockAbstractLeaves block = getBlock();
		return block.colorMultiplier(block.defaultBlockState(), null, null, renderPass);
	}
}
