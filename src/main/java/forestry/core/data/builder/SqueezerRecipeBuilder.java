package forestry.core.data.builder;

import com.google.common.base.Preconditions;
import forestry.api.core.FluidProduct;
import forestry.api.core.IFluidProduct;
import forestry.core.content.machines.recipes.SqueezerRecipe;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

public class SqueezerRecipeBuilder {
	private int processingTime = -1;
	private List<Ingredient> resources = List.of();
	private IFluidProduct fluidOutput;
	private ItemStack remnants = ItemStack.EMPTY;
	private float remnantsChance;

	public SqueezerRecipeBuilder setProcessingTime(int processingTime) {
		this.processingTime = processingTime;
		return this;
	}

	public SqueezerRecipeBuilder setResources(List<Ingredient> resources) {
		this.resources = resources;
		return this;
	}

	public SqueezerRecipeBuilder setFluidOutput(FluidStack fluidOutput) {
		this.fluidOutput = FluidProduct.of(fluidOutput);
		return this;
	}

	/**
	 * Sets a custom fluid product output, e.g. an addon's dynamic tag/random/chance product.
	 */
	public SqueezerRecipeBuilder setFluidOutput(IFluidProduct fluidOutput) {
		this.fluidOutput = fluidOutput;
		return this;
	}

	public SqueezerRecipeBuilder setRemnants(ItemStack remnants) {
		this.remnants = remnants;
		return this;
	}

	public SqueezerRecipeBuilder setRemnantsChance(float remnantsChance) {
		this.remnantsChance = remnantsChance;
		return this;
	}

	public void build(RecipeOutput output, ResourceLocation id) {
		Preconditions.checkArgument(this.processingTime > -1);
		Preconditions.checkArgument(!this.resources.isEmpty());
		output.accept(id, new SqueezerRecipe(this.processingTime, this.resources, this.fluidOutput, this.remnants, this.remnantsChance), null);
	}
}
