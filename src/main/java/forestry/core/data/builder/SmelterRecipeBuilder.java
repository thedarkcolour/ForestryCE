package forestry.core.data.builder;

import com.google.common.base.Preconditions;
import forestry.core.content.machines.recipes.SmelterRecipe;
import forestry.core.content.machines.recipes.TagResult;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.ArrayList;
import java.util.List;

public class SmelterRecipeBuilder {
	private final List<SizedIngredient> ingredients = new ArrayList<>();
	private TagResult output;
	private int processingTime;

	public SmelterRecipeBuilder setProcessingTime(int processingTime) {
		this.processingTime = processingTime;
		return this;
	}

	public SmelterRecipeBuilder addIngredient(Ingredient input, int amount) {
		this.ingredients.add(new SizedIngredient(input, amount));
		return this;
	}

	public SmelterRecipeBuilder addIngredient(Ingredient input) {
		return addIngredient(input, 1);
	}

	public SmelterRecipeBuilder setOutput(TagKey<Item> output) {
		return setOutput(output, 1);
	}

	public SmelterRecipeBuilder setOutput(TagKey<Item> output, int amount) {
		this.output = new TagResult(output, amount);
		return this;
	}

	public void build(RecipeOutput output, ResourceLocation id) {
		Preconditions.checkState(!this.ingredients.isEmpty(), "Empty smelter recipes are not allowed");
		Preconditions.checkNotNull(this.output, "Smelter recipes need an output");
		output.accept(id, new SmelterRecipe(this.ingredients, this.output, this.processingTime), null);
	}
}
