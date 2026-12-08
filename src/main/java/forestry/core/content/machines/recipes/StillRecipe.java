package forestry.core.content.machines.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.api.core.machines.IStillRecipe;
import forestry.core.content.machines.features.FactoryRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public record StillRecipe(int processingSteps, SizedFluidIngredient fluidIngredient, FluidStack resultFluid) implements IStillRecipe {
	@Override
	public boolean matches(FluidStack input) {
		return this.fluidIngredient.test(input);
	}

	@Override
	public ItemStack getResultItem(HolderLookup.Provider lookupProvider) {
		return ItemStack.EMPTY;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return FactoryRecipeTypes.STILL.serializer();
	}

	@Override
	public RecipeType<?> getType() {
		return FactoryRecipeTypes.STILL.type();
	}

	public static class Serializer implements RecipeSerializer<StillRecipe> {
		private static final MapCodec<StillRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Codec.INT.fieldOf("processing_steps").forGetter(StillRecipe::processingSteps),
			SizedFluidIngredient.NESTED_CODEC.fieldOf("fluid_ingredient").forGetter(StillRecipe::fluidIngredient),
			FluidStack.CODEC.fieldOf("result_fluid").forGetter(StillRecipe::resultFluid)
		).apply(instance, StillRecipe::new));
		private static final StreamCodec<RegistryFriendlyByteBuf, StillRecipe> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, StillRecipe::processingSteps,
			SizedFluidIngredient.STREAM_CODEC, StillRecipe::fluidIngredient,
			FluidStack.STREAM_CODEC, StillRecipe::resultFluid,
			StillRecipe::new
		);

		@Override
		public MapCodec<StillRecipe> codec() {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, StillRecipe> streamCodec() {
			return STREAM_CODEC;
		}
	}
}
