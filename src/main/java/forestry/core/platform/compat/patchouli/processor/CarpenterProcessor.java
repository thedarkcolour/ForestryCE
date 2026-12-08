package forestry.core.platform.compat.patchouli.processor;

import forestry.Forestry;
import forestry.api.core.machines.ICarpenterRecipe;
import forestry.core.platform.util.ModUtil;
import forestry.core.platform.util.RecipeUtils;
import forestry.core.content.machines.features.FactoryRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import vazkii.patchouli.api.IComponentProcessor;
import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.api.IVariableProvider;

import javax.annotation.Nullable;

@SuppressWarnings("unused")
public class CarpenterProcessor implements IComponentProcessor {
	protected ItemStack output = ItemStack.EMPTY;
	@Nullable
	protected ICarpenterRecipe recipe;

	@Override
	public void setup(Level level, IVariableProvider variables) {
		this.output = variables.get("item", level.registryAccess()).as(ItemStack.class, ItemStack.EMPTY);
		this.recipe = RecipeUtils.getRecipeByOutput(FactoryRecipeTypes.CARPENTER, level.registryAccess(), this.output);

		if (this.recipe == null) {
			Forestry.LOGGER.warn("No carpenter recipe with output {}, showing an empty recipe in the guide", this.output);
		}
	}

	@Override
	public IVariable process(Level level, String key) {
		HolderLookup.Provider registries = level.registryAccess();
		// a datapack can remove or replace the recipe this page was written for
		if (this.recipe == null) {
			return key.equals("output") ? IVariable.from(this.output, registries) : IVariable.empty();
		}
		if (key.equals("output")) {
			return IVariable.from(this.recipe.getResultItem(registries), registries);
		} else if (key.equals("fluid")) {
			// a book page shows one fluid, so a tag ingredient shows its first match
			FluidStack[] fluids = this.recipe.fluidIngredient().map(SizedFluidIngredient::getFluids).orElse(new FluidStack[0]);
			Fluid fluid = fluids.length == 0 ? Fluids.EMPTY : fluids[0].getFluid();
			return IVariable.wrap(ModUtil.getRegistryName(fluid).toString(), registries);
		} else if (key.equals("fluidAmount")) {
			return IVariable.wrap(this.recipe.fluidIngredient().map(SizedFluidIngredient::amount).orElse(0), registries);
		} else if (key.startsWith("ingredient")) {
			int index = Integer.parseInt(key.substring("ingredient".length()));
			if (index < 1 || index > 9) {
				return IVariable.empty();
			}

			Ingredient ingredient;
			try {
				ingredient = this.recipe.recipe().getIngredients().get(index - 1);
			} catch (Exception e) {
				ingredient = Ingredient.EMPTY;
			}
			return IVariable.from(ingredient.getItems(), registries);
		} else {
			return IVariable.empty();
		}
	}
}
