package forestry.apiculture.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.api.core.machines.IHygroregulatorRecipe;
import forestry.apiculture.features.ApicultureRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

// recipes used by Alveary Hygroregulator
public record HygroregulatorRecipe(SizedFluidIngredient fluidIngredient, int retainTime, byte humiditySteps,
								   byte temperatureSteps) implements IHygroregulatorRecipe {
	@Override
	public ItemStack getResultItem(HolderLookup.Provider lookupProvider) {
		return ItemStack.EMPTY;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return ApicultureRecipeTypes.HYGROREGULATOR.serializer();
	}

	@Override
	public RecipeType<?> getType() {
		return ApicultureRecipeTypes.HYGROREGULATOR.type();
	}

	public static class Serializer implements RecipeSerializer<HygroregulatorRecipe> {
		private static final MapCodec<HygroregulatorRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			SizedFluidIngredient.NESTED_CODEC.fieldOf("input_fluid").forGetter(HygroregulatorRecipe::fluidIngredient),
			Codec.INT.fieldOf("retain_time").forGetter(HygroregulatorRecipe::retainTime),
			Codec.BYTE.fieldOf("humidity_steps").forGetter(HygroregulatorRecipe::humiditySteps),
			Codec.BYTE.fieldOf("temperature_steps").forGetter(HygroregulatorRecipe::temperatureSteps)
		).apply(instance, HygroregulatorRecipe::new));
		private static final StreamCodec<RegistryFriendlyByteBuf, HygroregulatorRecipe> STREAM_CODEC = StreamCodec.composite(
			SizedFluidIngredient.STREAM_CODEC, HygroregulatorRecipe::fluidIngredient,
			ByteBufCodecs.VAR_INT, HygroregulatorRecipe::retainTime,
			ByteBufCodecs.BYTE, HygroregulatorRecipe::humiditySteps,
			ByteBufCodecs.BYTE, HygroregulatorRecipe::temperatureSteps,
			HygroregulatorRecipe::new
		);

		@Override
		public MapCodec<HygroregulatorRecipe> codec() {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, HygroregulatorRecipe> streamCodec() {
			return STREAM_CODEC;
		}
	}
}
