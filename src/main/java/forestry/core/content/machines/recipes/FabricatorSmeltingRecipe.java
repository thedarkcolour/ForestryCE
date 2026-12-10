package forestry.core.content.machines.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.api.core.machines.IFabricatorSmeltingRecipe;
import forestry.core.content.machines.features.FactoryRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;

public record FabricatorSmeltingRecipe(Ingredient ingredient, FluidStack resultFluid,
									   int meltingPoint) implements IFabricatorSmeltingRecipe {
	@Override
	public ItemStack getResultItem(HolderLookup.Provider lookupProvider) {
		return ItemStack.EMPTY;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return FactoryRecipeTypes.FABRICATOR_SMELTING.serializer();
	}

	@Override
	public RecipeType<?> getType() {
		return FactoryRecipeTypes.FABRICATOR_SMELTING.type();
	}

	public static class Serializer implements RecipeSerializer<FabricatorSmeltingRecipe> {
		private static final MapCodec<FabricatorSmeltingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(FabricatorSmeltingRecipe::ingredient),
			FluidStack.CODEC.fieldOf("result_fluid").forGetter(FabricatorSmeltingRecipe::resultFluid),
			Codec.INT.fieldOf("melting_point").forGetter(FabricatorSmeltingRecipe::meltingPoint)
		).apply(instance, FabricatorSmeltingRecipe::new));
		private static final StreamCodec<RegistryFriendlyByteBuf, FabricatorSmeltingRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC, FabricatorSmeltingRecipe::ingredient,
			FluidStack.STREAM_CODEC, FabricatorSmeltingRecipe::resultFluid,
			ByteBufCodecs.VAR_INT, FabricatorSmeltingRecipe::meltingPoint,
			FabricatorSmeltingRecipe::new
		);

		@Override
		public MapCodec<FabricatorSmeltingRecipe> codec() {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, FabricatorSmeltingRecipe> streamCodec() {
			return STREAM_CODEC;
		}
	}
}
