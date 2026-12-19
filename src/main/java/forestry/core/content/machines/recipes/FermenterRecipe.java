package forestry.core.content.machines.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.api.core.machines.IFermenterRecipe;
import forestry.core.content.machines.features.FactoryRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public record FermenterRecipe(Ingredient ingredient, int fermentationValue, float resultAmountMultiplier,
                              Fluid resultFluid, SizedFluidIngredient fluidIngredient) implements IFermenterRecipe {
	@Override
	public boolean matches(ItemStack inputItem, FluidStack inputFluid) {
		return this.ingredient.test(inputItem) && this.fluidIngredient.test(inputFluid);
	}

	@Override
	public ItemStack getResultItem(HolderLookup.Provider lookupProvider) {
		return ItemStack.EMPTY;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return FactoryRecipeTypes.FERMENTER.serializer();
	}

	@Override
	public RecipeType<?> getType() {
		return FactoryRecipeTypes.FERMENTER.type();
	}

	public static class Serializer implements RecipeSerializer<FermenterRecipe> {
		private static final MapCodec<FermenterRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(FermenterRecipe::ingredient),
			Codec.INT.fieldOf("fermentation_value").forGetter(FermenterRecipe::fermentationValue),
			Codec.FLOAT.fieldOf("result_amount_multiplier").forGetter(FermenterRecipe::resultAmountMultiplier),
			BuiltInRegistries.FLUID.byNameCodec().fieldOf("result_fluid").forGetter(FermenterRecipe::resultFluid),
			SizedFluidIngredient.NESTED_CODEC.fieldOf("fluid_ingredient").forGetter(FermenterRecipe::fluidIngredient)
		).apply(instance, FermenterRecipe::new));
		private static final StreamCodec<RegistryFriendlyByteBuf, FermenterRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC, FermenterRecipe::ingredient,
			ByteBufCodecs.VAR_INT, FermenterRecipe::fermentationValue,
			ByteBufCodecs.FLOAT, FermenterRecipe::resultAmountMultiplier,
			ByteBufCodecs.registry(Registries.FLUID), FermenterRecipe::resultFluid,
			SizedFluidIngredient.STREAM_CODEC, FermenterRecipe::fluidIngredient,
			FermenterRecipe::new
		);

		@Override
		public MapCodec<FermenterRecipe> codec() {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, FermenterRecipe> streamCodec() {
			return STREAM_CODEC;
		}
	}
}
