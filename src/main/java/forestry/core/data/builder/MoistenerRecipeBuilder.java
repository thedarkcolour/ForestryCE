package forestry.core.data.builder;

import forestry.core.content.machines.recipes.MoistenerRecipe;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

// todo remove replace with static method
public class MoistenerRecipeBuilder {

	private int timePerItem;
	private Ingredient resource;
	private ItemStack product;

	public MoistenerRecipeBuilder setTimePerItem(int timePerItem) {
		this.timePerItem = timePerItem;
		return this;
	}

	public MoistenerRecipeBuilder setResource(Ingredient resource) {
		this.resource = resource;
		return this;
	}

	public MoistenerRecipeBuilder setProduct(ItemStack product) {
		this.product = product;
		return this;
	}

	public void build(RecipeOutput output, ResourceLocation id) {
		output.accept(id, new MoistenerRecipe(this.resource, this.product, this.timePerItem), null);
	}
}
