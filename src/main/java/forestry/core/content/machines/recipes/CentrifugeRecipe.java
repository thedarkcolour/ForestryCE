package forestry.core.content.machines.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.api.core.IProduct;
import forestry.api.core.machines.ICentrifugeRecipe;
import forestry.core.content.machines.features.FactoryRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.List;

public record CentrifugeRecipe(int processingSteps, Ingredient ingredient,
                               List<IProduct> products) implements ICentrifugeRecipe {
	@Override
	public List<ItemStack> resolveResults(RandomSource random, double outputMultiplier) {
		ArrayList<ItemStack> products = new ArrayList<>();

		for (IProduct entry : this.products) {
			double probability = entry.chance() * outputMultiplier;

			if (probability >= 1.0 || random.nextFloat() < probability) {
				// Dynamic products (e.g. a tag that no loaded mod fills) can yield an empty stack; skip those.
				ItemStack stack = entry.createRandomStack(random);
				if (!stack.isEmpty()) {
					products.add(stack);
				}
			}
		}

		return products;
	}

	@Override
	public ItemStack getResultItem(HolderLookup.Provider lookupProvider) {
		return ItemStack.EMPTY;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return FactoryRecipeTypes.CENTRIFUGE.serializer();
	}

	@Override
	public RecipeType<?> getType() {
		return FactoryRecipeTypes.CENTRIFUGE.type();
	}

	public static class Serializer implements RecipeSerializer<CentrifugeRecipe> {
		private static final MapCodec<CentrifugeRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Codec.INT.fieldOf("processing_steps").forGetter(CentrifugeRecipe::processingSteps),
			Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(CentrifugeRecipe::ingredient),
			IProduct.LIST_CODEC.fieldOf("products").forGetter(CentrifugeRecipe::products)
		).apply(instance, CentrifugeRecipe::new));
		private static final StreamCodec<RegistryFriendlyByteBuf, CentrifugeRecipe> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.INT, CentrifugeRecipe::processingSteps,
			Ingredient.CONTENTS_STREAM_CODEC, CentrifugeRecipe::ingredient,
			IProduct.LIST_STREAM_CODEC, CentrifugeRecipe::products,
			CentrifugeRecipe::new
		);

		@Override
		public MapCodec<CentrifugeRecipe> codec() {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, CentrifugeRecipe> streamCodec() {
			return STREAM_CODEC;
		}
	}
}
