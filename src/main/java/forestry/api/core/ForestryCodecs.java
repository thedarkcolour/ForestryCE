package forestry.api.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

import java.util.List;
import java.util.Optional;

public class ForestryCodecs {
	// used by Carpenter and Fabricator for the crafting grid recipe shapes
	public static final Codec<CraftingRecipe> CRAFTING_RECIPE_CODEC = Recipe.CODEC.comapFlatMap(
		recipe -> recipe instanceof CraftingRecipe crafting
			? DataResult.success(crafting)
			: DataResult.error(() -> "Carpenter recipe must contain a crafting recipe, not " + recipe.getType()),
		recipe -> recipe
	);
	// the cast is safe because CRAFTING_RECIPE_CODEC only accepts crafting recipes
	public static final StreamCodec<RegistryFriendlyByteBuf, CraftingRecipe> CRAFTING_RECIPE_STREAM_CODEC =
		Recipe.STREAM_CODEC.map(recipe -> (CraftingRecipe) recipe, recipe -> recipe);

	@SuppressWarnings("DataFlowIssue")
	public static MapCodec<ItemStack> optionalItemStack(String name) {
		// not the default value overload, it compares by identity because ItemStack does not override equals
		return ItemStack.STRICT_CODEC.optionalFieldOf(name).xmap(
			optional -> optional.orElse(ItemStack.EMPTY),
			stack -> stack.isEmpty() ? Optional.empty() : Optional.of(stack)
		);
	}
}
