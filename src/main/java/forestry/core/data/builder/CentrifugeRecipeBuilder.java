package forestry.core.data.builder;

import com.google.common.base.Preconditions;
import forestry.api.core.IProduct;
import forestry.api.core.Product;
import forestry.core.content.machines.recipes.CentrifugeRecipe;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;

public class CentrifugeRecipeBuilder {
	private final ArrayList<IProduct> products = new ArrayList<>();
	private final Ingredient ingredient;
	private final int processingSteps;

	public CentrifugeRecipeBuilder(Ingredient ingredient, int processingSteps) {
		this.ingredient = ingredient;
		this.processingSteps = processingSteps;
	}

	public CentrifugeRecipeBuilder product(float chance, ItemStack stack) {
		this.products.add(new Product(stack.getItem(), stack.getCount(), stack.getComponentsPatch(), chance));
		return this;
	}

	public CentrifugeRecipeBuilder product(IProduct product) {
		this.products.add(product);
		return this;
	}

	public void build(RecipeOutput output, ResourceLocation id) {
		Preconditions.checkState(!this.products.isEmpty(), "Empty centrifuge recipes are not allowed");
		output.accept(id, new CentrifugeRecipe(this.processingSteps, this.ingredient, this.products), null);
	}
}
