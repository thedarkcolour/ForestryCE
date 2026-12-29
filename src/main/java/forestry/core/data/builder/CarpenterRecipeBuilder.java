package forestry.core.data.builder;

import forestry.core.content.machines.recipes.CarpenterRecipe;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ImpossibleTrigger;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import javax.annotation.Nullable;
import java.util.Optional;

public class CarpenterRecipeBuilder {
	private static final Criterion<ImpossibleTrigger.TriggerInstance> IMPOSSIBLE = new Criterion<>(CriteriaTriggers.IMPOSSIBLE, new ImpossibleTrigger.TriggerInstance());

	private int packagingTime = 5;
	private Ingredient box = Ingredient.EMPTY;
	private CraftingRecipe recipe;
	private Optional<SizedFluidIngredient> fluidIngredient = Optional.empty();

	public CarpenterRecipeBuilder setPackagingTime(int packagingTime) {
		this.packagingTime = packagingTime;
		return this;
	}

	public CarpenterRecipeBuilder setLiquid(@Nullable FluidStack liquid) {
		this.fluidIngredient = Optional.ofNullable(liquid).map(SizedFluidIngredient::of);
		return this;
	}

	public CarpenterRecipeBuilder setLiquid(SizedFluidIngredient fluidIngredient) {
		this.fluidIngredient = Optional.of(fluidIngredient);
		return this;
	}

	public CarpenterRecipeBuilder setBox(Ingredient box) {
		this.box = box;
		return this;
	}

	public CarpenterRecipeBuilder recipe(ShapedRecipeBuilder recipe) {
		RecipeCapture capture = new RecipeCapture();
		recipe.unlockedBy("impossible", IMPOSSIBLE).save(capture, ResourceLocation.withDefaultNamespace("forestry_carpenter_shaped"));
		this.recipe = capture.recipe(ResourceLocation.withDefaultNamespace("forestry_carpenter_shaped"), CraftingRecipe.class);
		return this;
	}

	public CarpenterRecipeBuilder recipe(ShapelessRecipeBuilder recipe) {
		RecipeCapture capture = new RecipeCapture();
		recipe.unlockedBy("impossible", IMPOSSIBLE).save(capture, ResourceLocation.withDefaultNamespace("forestry_carpenter_shapeless"));
		this.recipe = capture.recipe(ResourceLocation.withDefaultNamespace("forestry_carpenter_shapeless"), CraftingRecipe.class);
		return this;
	}

	public void build(RecipeOutput output, ResourceLocation id) {
		output.accept(id, new CarpenterRecipe(this.packagingTime, this.fluidIngredient, this.box, this.recipe), null);
	}
}
