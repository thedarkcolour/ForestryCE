package forestry.api.core.machines;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.Optional;

public interface ICarpenterRecipe extends IForestryRecipe {
	/**
	 * @return Recipe duration in steps. (1 step = 5 ticks, see PoweredBlockEntity#TICKS_PER_STEP)
	 */
	int processingSteps();

	/**
	 * @return the crafting grid recipe. The crafting recipe's getRecipeOutput() is used as the ICarpenterRecipe's output.
	 */
	CraftingRecipe recipe();

	/**
	 * @return the box required for this recipe. return empty stack if there is no required box.
	 * Examples of boxes are the Forestry cartons and crates.
	 */
	Ingredient box();

	/**
	 * @return the fluid required for this recipe. return {@link FluidStack#EMPTY} if there is no required fluid.
	 */
	Optional<SizedFluidIngredient> fluidIngredient();

	boolean matches(FluidStack fluid, ItemStack boxStack, Container craftingInventory, Level level);
}
