package forestry.api.core.machines;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public interface IFabricatorRecipe extends IForestryRecipe {
	/**
	 * @return The molten liquid (and amount) required for this recipe.
	 */
	SizedFluidIngredient fluidIngredient();

	/**
	 * @return The plan for this recipe (the item in the top right slot). Can be empty.
	 */
	Ingredient plan();

	/**
	 * @return The crafting grid recipe. The crafting recipe's getRecipeOutput() is used as the IFabricatorRecipe's output.
	 */
	CraftingRecipe recipe();

	boolean matches(Level level, FluidStack liquid, ItemStack stack, Container inventory);
}
