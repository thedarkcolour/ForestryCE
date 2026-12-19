package forestry.core.content.machines.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.api.core.machines.IMoistenerRecipe;
import forestry.core.content.machines.features.FactoryRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public record MoistenerRecipe(Ingredient ingredient, ItemStack result, int processingTime) implements IMoistenerRecipe {
	@Override
	public ItemStack getResultItem(HolderLookup.Provider lookupProvider) {
		return this.result;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return FactoryRecipeTypes.MOISTENER.serializer();
	}

	@Override
	public RecipeType<?> getType() {
		return FactoryRecipeTypes.MOISTENER.type();
	}

	public static class Serializer implements RecipeSerializer<MoistenerRecipe> {
		private static final MapCodec<MoistenerRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(MoistenerRecipe::ingredient),
			ItemStack.STRICT_CODEC.fieldOf("result").forGetter(MoistenerRecipe::result),
			Codec.INT.fieldOf("processing_time").forGetter(MoistenerRecipe::processingTime)
		).apply(instance, MoistenerRecipe::new));
		private static final StreamCodec<RegistryFriendlyByteBuf, MoistenerRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC, MoistenerRecipe::ingredient,
			ItemStack.STREAM_CODEC, MoistenerRecipe::result,
			ByteBufCodecs.VAR_INT, MoistenerRecipe::processingTime,
			MoistenerRecipe::new
		);

		@Override
		public MapCodec<MoistenerRecipe> codec() {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, MoistenerRecipe> streamCodec() {
			return STREAM_CODEC;
		}
	}
}
