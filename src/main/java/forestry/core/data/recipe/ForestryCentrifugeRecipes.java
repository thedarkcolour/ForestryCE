package forestry.core.data.recipe;

import forestry.api.apiculture.ForestryBeeSpecies;
import forestry.api.apiculture.genetics.BeeLifeStage;
import forestry.api.arboriculture.ForestryTreeSpecies;
import forestry.api.arboriculture.genetics.TreeLifeStage;
import forestry.apiculture.bees.EnumHoneyComb;
import forestry.apiculture.bees.EnumPollenCluster;
import forestry.apiculture.bees.EnumPropolis;
import forestry.apiculture.features.ApicultureItems;
import forestry.arboriculture.features.ArboricultureItems;
import forestry.core.content.resources.EnumCraftingMaterial;
import forestry.core.data.builder.CentrifugeRecipeBuilder;
import forestry.core.features.CoreItems;
import forestry.core.platform.util.SpeciesUtil;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import thedarkcolour.modkit.data.MKRecipeProvider;

import java.util.function.Consumer;

import static forestry.core.data.recipe.RecipeIds.id;

public class ForestryCentrifugeRecipes {
	static void registerCentrifuge(RecipeOutput output) {

		ItemStack honeyDrop = CoreItems.HONEY_DROP.stack();
		ItemStack magmaDrop = ApicultureItems.MAGMATIC_DROP.stack();

		add(ApicultureItems.BEE_COMBS.get(EnumHoneyComb.HONEY), 20, output, builder -> builder
			.product(1.0f, CoreItems.BEESWAX.stack())
			.product(0.9F, honeyDrop)
		);
		add(ApicultureItems.BEE_COMBS.get(EnumHoneyComb.COCOA), 20, output, builder -> builder
			.product(1.0f, CoreItems.BEESWAX.stack())
			.product(0.5f, new ItemStack(Items.COCOA_BEANS))
		);
		add(ApicultureItems.BEE_COMBS.get(EnumHoneyComb.SIMMERING), 20, output, builder -> builder
			.product(1.0f, CoreItems.REFRACTORY_WAX.stack())
			.product(0.7f, magmaDrop)
		);
		add(ApicultureItems.BEE_COMBS.get(EnumHoneyComb.STRINGY), 20, output, builder -> builder
			.product(1.0f, ApicultureItems.PROPOLIS.stack(EnumPropolis.NORMAL, 1))
			.product(0.4f, honeyDrop)
		);
		add(ApicultureItems.BEE_COMBS.get(EnumHoneyComb.DRIPPING), 20, output, builder -> builder
			.product(1.0f, CoreItems.HONEYDEW.stack())
			.product(0.4f, honeyDrop)
		);
		add(ApicultureItems.BEE_COMBS.get(EnumHoneyComb.FROZEN), 20, output, builder -> builder
			.product(0.8f, CoreItems.BEESWAX.stack())
			.product(0.7f, honeyDrop)
			.product(0.4f, new ItemStack(Items.SNOWBALL))
			.product(0.2f, ApicultureItems.POLLEN_CLUSTER.stack(EnumPollenCluster.CRYSTALLINE, 1))
		);
		add(ApicultureItems.BEE_COMBS.get(EnumHoneyComb.SILKY), 20, output, builder -> builder
			.product(1.0f, honeyDrop)
			.product(0.8f, ApicultureItems.PROPOLIS.stack(EnumPropolis.SILKY, 1))
		);
		add(ApicultureItems.BEE_COMBS.get(EnumHoneyComb.PARCHED), 20, output, builder -> builder
			.product(1.0f, CoreItems.BEESWAX.stack())
			.product(0.9f, honeyDrop)
		);
		add(ApicultureItems.BEE_COMBS.get(EnumHoneyComb.MYSTERIOUS), 20, output, builder -> builder
			.product(1.0f, ApicultureItems.PROPOLIS.stack(EnumPropolis.PULSATING, 1))
			.product(0.4f, honeyDrop)
		);
		add(ApicultureItems.BEE_COMBS.get(EnumHoneyComb.POWDERY), 20, output, builder -> builder
			.product(0.2f, honeyDrop)
			.product(0.2f, CoreItems.BEESWAX.stack())
			.product(0.9f, new ItemStack(Items.GUNPOWDER))
		);
		add(ApicultureItems.BEE_COMBS.get(EnumHoneyComb.WHEATEN), 20, output, builder -> builder
			.product(0.2f, honeyDrop)
			.product(0.2f, CoreItems.BEESWAX.stack())
			.product(0.8f, new ItemStack(Items.WHEAT))
		);
		add(ApicultureItems.BEE_COMBS.get(EnumHoneyComb.MOSSY), 20, output, builder -> builder
			.product(1.0f, CoreItems.BEESWAX.stack())
			.product(0.9f, honeyDrop)
		);
		add(ApicultureItems.BEE_COMBS.get(EnumHoneyComb.KAOLIN), 20, output, builder -> builder
			.product(1.0f, new ItemStack(Items.CLAY_BALL))
			.product(0.9f, honeyDrop)
		);
		add(ApicultureItems.BEE_COMBS.get(EnumHoneyComb.MELLOW), 20, output, builder -> builder
			.product(0.6f, CoreItems.HONEYDEW.stack())
			.product(0.2f, CoreItems.BEESWAX.stack())
			.product(0.3f, new ItemStack(Items.QUARTZ))
		);
		add(ApicultureItems.BEE_COMBS.get(EnumHoneyComb.VINTAGE), 20, output, builder -> builder
			.product(1.0f, CoreItems.BEESWAX.stack())
			.product(0.9f, CoreItems.HONEYDEW.stack())
		);
		add(ApicultureItems.BEE_COMBS.get(EnumHoneyComb.SCULKEN), 20, output, builder -> builder
			.product(1.0f, CoreItems.BEESWAX.stack())
			.product(0.9f, ApicultureItems.EXPERIENCE_DROP.stack())
			.product(0.2F, new ItemStack(Items.SCULK))
		);
		add(ApicultureItems.BEE_COMBS.get(EnumHoneyComb.ROCKY), 20, output, builder -> builder
			.product(0.8f, new ItemStack(Items.COBBLESTONE))
			.product(0.5f, CoreItems.BEESWAX.stack())
			.product(0.25f, CoreItems.HONEY_DROP.stack())
		);
		add(ApicultureItems.BEE_COMBS.get(EnumHoneyComb.SANDY), 20, output, builder -> builder
			.product(0.8f, new ItemStack(Items.SAND))
			.product(0.5f, CoreItems.BEESWAX.stack())
			.product(0.25f, CoreItems.HONEY_DROP.stack())
		);

		add(ApicultureItems.PROPOLIS.get(EnumPropolis.SILKY), 5, output, builder -> builder
			.product(0.6f, CoreItems.CRAFTING_MATERIALS.stack(EnumCraftingMaterial.SILK_WISP, 1))
			.product(0.1f, ApicultureItems.PROPOLIS.stack(EnumPropolis.NORMAL, 1))
		);

		add(ArboricultureItems.AMBER_SAPLING_FOSSIL, 180, "amber_sapling", output, builder -> builder
			.product(0.25f, SpeciesUtil.TREE_TYPE.get().createStack(ForestryTreeSpecies.GINKGO, TreeLifeStage.SAPLING))
			.product(0.8f, CoreItems.AMBER.stack())
		);
		add(ApicultureItems.AMBER_DRONE, 180, "amber_drone", output, builder -> builder
			.product(0.25f, SpeciesUtil.BEE_TYPE.get().createStack(ForestryBeeSpecies.CHRONOFUGE, BeeLifeStage.DRONE))
			.product(0.8f, CoreItems.AMBER.stack())
		);

		add(Items.HONEYCOMB, 20, "comb_to_wax", output, builder -> builder
			.product(1.0f, CoreItems.BEESWAX.stack())
		);
	}

	private static void add(ItemLike itemLike, int processingSteps, RecipeOutput output, Consumer<CentrifugeRecipeBuilder> products) {
		CentrifugeRecipeBuilder builder = new CentrifugeRecipeBuilder(Ingredient.of(itemLike), processingSteps);
		products.accept(builder);

		builder.build(output, id("centrifuge", MKRecipeProvider.path(itemLike)));
	}

	private static void add(ItemLike itemLike, int processingSteps, String id, RecipeOutput output, Consumer<CentrifugeRecipeBuilder> products) {
		CentrifugeRecipeBuilder builder = new CentrifugeRecipeBuilder(Ingredient.of(itemLike), processingSteps);
		products.accept(builder);

		builder.build(output, id("centrifuge", id));
	}
}
