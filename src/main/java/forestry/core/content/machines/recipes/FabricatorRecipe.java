package forestry.core.content.machines.recipes;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.api.core.ForestryCodecs;
import forestry.api.core.machines.IFabricatorRecipe;
import forestry.core.content.machines.features.FactoryRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.Optional;

public record FabricatorRecipe(Ingredient plan, SizedFluidIngredient fluidIngredient,
							   CraftingRecipe recipe) implements IFabricatorRecipe {
	@Override
	public boolean matches(Level level, FluidStack liquid, ItemStack stack, Container inventory) {
		return this.fluidIngredient.test(liquid) && this.plan.test(stack) && this.recipe.matches(FakeCraftingInventory.of(inventory), level);
	}

	@Override
	public ItemStack getResultItem(HolderLookup.Provider lookupProvider) {
		return this.recipe.getResultItem(lookupProvider);
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return FactoryRecipeTypes.FABRICATOR.serializer();
	}

	@Override
	public RecipeType<?> getType() {
		return FactoryRecipeTypes.FABRICATOR.type();
	}

	public static class Serializer implements RecipeSerializer<FabricatorRecipe> {
		private static final MapCodec<FabricatorRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			// todo is this optional item stack?
			Ingredient.CODEC_NONEMPTY.optionalFieldOf("plan").forGetter(r -> r.plan.isEmpty() ? Optional.empty() : Optional.of(r.plan)),
			SizedFluidIngredient.NESTED_CODEC.fieldOf("fluid_ingredient").forGetter(FabricatorRecipe::fluidIngredient),
			ForestryCodecs.CRAFTING_RECIPE_CODEC.fieldOf("recipe").forGetter(FabricatorRecipe::recipe)
		).apply(instance, (plan, molten, recipe) -> new FabricatorRecipe(plan.orElse(Ingredient.EMPTY), molten, recipe)));
		private static final StreamCodec<RegistryFriendlyByteBuf, FabricatorRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC, FabricatorRecipe::plan,
			SizedFluidIngredient.STREAM_CODEC, FabricatorRecipe::fluidIngredient,
			ForestryCodecs.CRAFTING_RECIPE_STREAM_CODEC, FabricatorRecipe::recipe,
			FabricatorRecipe::new
		);

		@Override
		public MapCodec<FabricatorRecipe> codec() {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, FabricatorRecipe> streamCodec() {
			return STREAM_CODEC;
		}
	}
}
