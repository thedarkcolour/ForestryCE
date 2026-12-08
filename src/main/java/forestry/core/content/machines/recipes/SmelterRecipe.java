package forestry.core.content.machines.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.api.core.machines.ISmelterRecipe;
import forestry.core.content.machines.features.FactoryRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.List;

public record SmelterRecipe(List<SizedIngredient> ingredients, SizedIngredient result,
							int processingSteps) implements ISmelterRecipe {
	@Override
	public ItemStack resolveResult() {
		// The output is an ingredient so a recipe can name an alloy by tag and let whichever mod
		// fills that tag supply the item. A tag no loaded mod fills resolves to nothing
		ItemStack[] items = this.result.getItems();
		return items.length == 0 ? ItemStack.EMPTY : items[0].copyWithCount(this.result.count());
	}


	@Override
	public ItemStack getResultItem(HolderLookup.Provider lookupProvider) {
		return resolveResult();
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return FactoryRecipeTypes.SMELTER.serializer();
	}

	@Override
	public RecipeType<?> getType() {
		return FactoryRecipeTypes.SMELTER.type();
	}

	@Override
	public boolean matches(List<ItemStack> contents) {
		for (SizedIngredient input : ingredients()) {
			int found = 0;

			for (ItemStack stack : contents) {
				// Only the ingredient, never SizedIngredient#test, which also demands that this one
				// stack hold the whole count. An input may be spread over several slots
				if (input.ingredient().test(stack)) {
					found += stack.getCount();
					if (found >= input.count()) {
						break;
					}
				}
			}

			if (found < input.count()) {
				return false;
			}
		}
		return true;
	}

	public static class Serializer implements RecipeSerializer<SmelterRecipe> {
		// ingredient list [1,9] because of 3x3 grid
		private static final MapCodec<SmelterRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Codec.list(SizedIngredient.NESTED_CODEC, 1, 9).fieldOf("ingredients").forGetter(SmelterRecipe::ingredients),
			SizedIngredient.NESTED_CODEC.fieldOf("result").forGetter(SmelterRecipe::result),
			Codec.INT.fieldOf("processing_steps").forGetter(SmelterRecipe::processingSteps)
		).apply(instance, SmelterRecipe::new));
		private static final StreamCodec<RegistryFriendlyByteBuf, SmelterRecipe> STREAM_CODEC = StreamCodec.composite(
			SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list(9)), SmelterRecipe::ingredients,
			SizedIngredient.STREAM_CODEC, SmelterRecipe::result,
			ByteBufCodecs.VAR_INT, SmelterRecipe::processingSteps,
			SmelterRecipe::new
		);

		@Override
		public MapCodec<SmelterRecipe> codec() {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, SmelterRecipe> streamCodec() {
			return STREAM_CODEC;
		}
	}
}
