package forestry.api.core.machines;

import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public interface IHygroregulatorRecipe extends IForestryRecipe {
	/**
	 * @return FluidStack containing information on fluid and amount.
	 */
	SizedFluidIngredient fluidIngredient();

	/**
	 * @return How long the temperature change from this recipe will last before more fluid is consumed.
	 */
	int retainTime();

	/**
	 * @return The humidity change that this recipe causes in one work cycle.
	 */
	byte humiditySteps();

	/**
	 * @return The temperature change that this recipe causes in one work cycle.
	 */
	byte temperatureSteps();
}
