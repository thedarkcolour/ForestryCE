package forestry.core.content.machines.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.api.core.ForestryCodecs;
import forestry.api.core.machines.ICarpenterRecipe;
import forestry.core.content.machines.features.FactoryRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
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

public record CarpenterRecipe(int processingSteps, Optional<SizedFluidIngredient> fluidIngredient, Ingredient box,
							  CraftingRecipe recipe) implements ICarpenterRecipe {
	@Override
	public ItemStack getResultItem(HolderLookup.Provider lookupProvider) {
		return this.recipe.getResultItem(lookupProvider);
	}

	@Override
	public boolean matches(FluidStack fluid, ItemStack boxStack, Container craftingInventory, Level level) {
		Optional<SizedFluidIngredient> fluidIngredient = this.fluidIngredient;
		if (fluidIngredient.isPresent()) {
			if (!fluidIngredient.get().test(fluid)) {
				return false;
			}
		}

		Ingredient box = this.box;
		if (!box.isEmpty() && !box.test(boxStack)) {
			return false;
		}

		return this.recipe.matches(FakeCraftingInventory.of(craftingInventory), level);
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return FactoryRecipeTypes.CARPENTER.serializer();
	}

	@Override
	public RecipeType<?> getType() {
		return FactoryRecipeTypes.CARPENTER.type();
	}

	public static class Serializer implements RecipeSerializer<CarpenterRecipe> {
		private static final MapCodec<CarpenterRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Codec.INT.fieldOf("processing_steps").forGetter(CarpenterRecipe::processingSteps),
			SizedFluidIngredient.NESTED_CODEC.optionalFieldOf("fluid_ingredient").forGetter(CarpenterRecipe::fluidIngredient),
			Ingredient.CODEC.fieldOf("box").forGetter(CarpenterRecipe::box),
			ForestryCodecs.CRAFTING_RECIPE_CODEC.fieldOf("recipe").forGetter(CarpenterRecipe::recipe)
		).apply(instance, CarpenterRecipe::new));
		private static final StreamCodec<RegistryFriendlyByteBuf, CarpenterRecipe> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, CarpenterRecipe::processingSteps,
			ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC), CarpenterRecipe::fluidIngredient,
			Ingredient.CONTENTS_STREAM_CODEC, CarpenterRecipe::box,
			ForestryCodecs.CRAFTING_RECIPE_STREAM_CODEC, CarpenterRecipe::recipe,
			CarpenterRecipe::new
		);

		@Override
		public MapCodec<CarpenterRecipe> codec() {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, CarpenterRecipe> streamCodec() {
			return STREAM_CODEC;
		}
	}
}
