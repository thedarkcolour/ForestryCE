package forestry.api.core.machines;

import forestry.api.core.IProduct;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public interface ICentrifugeRecipe extends IForestryRecipe {
	/**
	 * @return The item for this recipe to match against.
	 **/
	Ingredient ingredient();

	/**
	 * @return Recipe duration in steps. (1 step = 5 ticks, see PoweredBlockEntity#TICKS_PER_STEP)
	 **/
	int processingSteps();

	/**
	 * @return A list of all possible products and their estimated probabilities (0.0 to 1.0] for use in recipe viewers.
	 **/
	List<IProduct> products();

	/**
	 * @return A new list of result item stacks from processing one input item based on {@link #products()}.
	 **/
	List<ItemStack> resolveResults(RandomSource random, double outputMultiplier);
}
