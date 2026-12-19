package forestry.core.platform.fluids;

import forestry.api.core.machines.ICarpenterRecipe;
import forestry.api.core.machines.IFabricatorSmeltingRecipe;
import forestry.api.core.machines.IFermenterRecipe;
import forestry.api.core.machines.IStillRecipe;
import forestry.core.content.machines.features.FactoryRecipeTypes;
import forestry.core.platform.util.RecipeUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.Set;
import java.util.function.Function;

public class FluidRecipeFilter extends ReloadableFluidFilter {
	public static final FluidRecipeFilter CARPENTER_INPUT = new FluidRecipeFilter(manager -> RecipeUtils.getTargetFluidsFromOptionalIngredients(manager, FactoryRecipeTypes.CARPENTER.type(), ICarpenterRecipe::fluidIngredient));
	public static final FluidRecipeFilter FERMENTER_INPUT = new FluidRecipeFilter(manager -> RecipeUtils.getTargetFluidsFromIngredients(manager, FactoryRecipeTypes.FERMENTER.type(), IFermenterRecipe::fluidIngredient));
	public static final FluidRecipeFilter FERMENTER_OUTPUT = new FluidRecipeFilter(manager -> RecipeUtils.getTargetFluids(manager, FactoryRecipeTypes.FERMENTER.type(), IFermenterRecipe::resultFluid));
	public static final FluidRecipeFilter FABRICATOR_SMELTING_OUTPUT = new FluidRecipeFilter(manager -> RecipeUtils.getTargetFluidsFromStacks(manager, FactoryRecipeTypes.FABRICATOR_SMELTING.type(), IFabricatorSmeltingRecipe::resultFluid));
	public static final FluidRecipeFilter STILL_INPUT = new FluidRecipeFilter(manager -> RecipeUtils.getTargetFluidsFromIngredients(manager, FactoryRecipeTypes.STILL.type(), IStillRecipe::fluidIngredient));
	public static final FluidRecipeFilter STILL_OUTPUT = new FluidRecipeFilter(manager -> RecipeUtils.getTargetFluidsFromStacks(manager, FactoryRecipeTypes.STILL.type(), IStillRecipe::resultFluid));

	public FluidRecipeFilter(Function<RecipeManager, Set<ResourceLocation>> filters) {
		super(() -> filters.apply(RecipeUtils.getRecipeManager()));
	}
}
