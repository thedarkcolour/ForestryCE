package forestry.api.core.machines;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.List;

public interface ISmelterRecipe extends IForestryRecipe {
	/**
	 * @return Recipe duration in steps. (1 step = 5 ticks, see PoweredBlockEntity#TICKS_PER_STEP)
	 */
	int processingSteps();

	/**
	 * @return Sized ingredients representing the required resources for one process
	 */
	List<SizedIngredient> ingredients();

	/**
	 * @return The alloy produced by one process
	 */
	ItemStack resolveResult();

	boolean matches(List<ItemStack> contents);
}
