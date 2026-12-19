package forestry.api.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

import java.util.Optional;

public class ForestryCodecs {
	/**
	 * Used by Carpenter and Fabricator for the crafting grid recipe shapes.
	 */
	public static final Codec<CraftingRecipe> CRAFTING_RECIPE_CODEC = Recipe.CODEC.comapFlatMap(
		recipe -> recipe instanceof CraftingRecipe crafting
			? DataResult.success(crafting)
			: DataResult.error(() -> "Must contain a crafting recipe, not " + recipe.getType()),
		recipe -> recipe
	);
	/**
	 * StreamCodec companion to {@link #CRAFTING_RECIPE_CODEC}. Validation is done in the JSON codec, not here.
	 */
	public static final StreamCodec<RegistryFriendlyByteBuf, CraftingRecipe> CRAFTING_RECIPE_STREAM_CODEC =
		Recipe.STREAM_CODEC.map(recipe -> (CraftingRecipe) recipe, recipe -> recipe);

	// not ItemStack.OPTIONAL_CODEC, which skips the strict validation of nonempty stacks
	private static final Codec<ItemStack> STRICT_OR_EMPTY_ITEM_STACK = ExtraCodecs.optionalEmptyMap(ItemStack.STRICT_CODEC).xmap(
		optional -> optional.orElse(ItemStack.EMPTY),
		stack -> stack.isEmpty() ? Optional.empty() : Optional.of(stack)
	);

	/**
	 * Used by Carpenter and Thermionic Fabricator to represent the "box" and "plan" slots respectively.
	 * Allows either leaving the field blank or specifying {@code []} to represent an empty ingredient.
	 */
	@SuppressWarnings("DataFlowIssue")
	public static MapCodec<Ingredient> optionalIngredient(String name) {
		// accepts [] as well as a missing field, so either way of writing empty works
		return Ingredient.CODEC.optionalFieldOf(name).xmap(
			optional -> optional.orElse(Ingredient.EMPTY),
			ingredient -> ingredient.isEmpty() ? Optional.empty() : Optional.of(ingredient)
		);
	}

	/**
	 * Used by the Squeezer to represent the optional "remnants" item occasionally produced by the Squeezer.
	 * Allows either leaving the field blank or specifying {@code {}} to represent an empty stack.
	 */
	@SuppressWarnings("DataFlowIssue")
	public static MapCodec<ItemStack> optionalItemStack(String name) {
		// not the default value overload, it compares by identity because ItemStack does not override equals
		// accepts {} as well as a missing field, so either way of writing empty works
		return STRICT_OR_EMPTY_ITEM_STACK.optionalFieldOf(name).xmap(
			optional -> optional.orElse(ItemStack.EMPTY),
			stack -> stack.isEmpty() ? Optional.empty() : Optional.of(stack)
		);
	}
}
