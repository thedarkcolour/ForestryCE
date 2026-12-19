package forestry.api.core.machines;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public interface IStillRecipe extends IForestryRecipe {
	/**
	 * @return Recipe duration in steps. (1 step = 5 ticks, see PoweredBlockEntity#TICKS_PER_STEP)
	 */
	int processingSteps();

	/**
	 * @return The input fluid(s).
	 */
	SizedFluidIngredient fluidIngredient();

	/**
	 * @return The output fluid.
	 */
	FluidStack resultFluid();

	boolean matches(FluidStack input);
}
