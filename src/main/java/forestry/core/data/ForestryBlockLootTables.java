package forestry.core.data;

import forestry.api.ForestryConstants;
import forestry.arboriculture.blocks.*;
import forestry.arboriculture.features.ArboricultureBlocks;
import forestry.arboriculture.features.ArboricultureItems;
import forestry.arboriculture.features.CharcoalBlocks;
import forestry.arboriculture.loot.CountBlockFunction;
import forestry.core.features.CoreBlocks;
import forestry.core.features.CoreItems;
import forestry.core.loot.OrganismFunction;
import forestry.core.utils.SpeciesUtil;
import forestry.lepidopterology.features.LepidopterologyBlocks;
import forestry.modules.features.FeatureBlock;
import forestry.modules.features.FeatureBlockGroup;
import net.minecraft.advancements.critereon.EnchantmentPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.number.BinomialDistributionGenerator;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import thedarkcolour.modkit.MKUtils;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Function;

/**
 * Data generator class that generates the block drop loot tables for forestry blocks.
 */
public class ForestryBlockLootTables extends BlockLootSubProvider {
	private final LinkedHashSet<Block> added = new LinkedHashSet<>();

	protected ForestryBlockLootTables() {
		super(Set.of(), FeatureFlags.DEFAULT_FLAGS);
	}

	@Override
	protected void generate() {
		MKUtils.forModRegistry(Registries.BLOCK, ForestryConstants.MOD_ID, (id, block) -> {
			if (block.getLootTable() != BuiltInLootTables.EMPTY) {
				if (block instanceof SlabBlock) {
					add(block, createSlabItemTable(block));
				} else if (block instanceof CandleBlock) {
					add(block, createCandleDrops(block));
				} else {
					dropSelf(block);
				}
			}
		});

		for (BlockDecorativeLeaves leaves : ArboricultureBlocks.LEAVES_DECORATIVE.getBlocks()) {
			add(leaves, block -> droppingWithChances(block, leaves.getType(), NORMAL_LEAVES_SAPLING_CHANCES));
		}
		for (BlockDefaultLeaves leaves : ArboricultureBlocks.LEAVES_DEFAULT.getBlocks()) {
			add(leaves, block -> droppingWithChances(getDecorativeLeaves(leaves.getType()), leaves.getType(), NORMAL_LEAVES_SAPLING_CHANCES));
		}
		for (BlockDefaultLeavesFruit leaves : ArboricultureBlocks.LEAVES_DEFAULT_FRUIT.getBlocks()) {
			add(leaves, block -> droppingWithChances(getDecorativeLeaves(leaves.getType()), leaves.getType(), NORMAL_LEAVES_SAPLING_CHANCES));
		}
		for (BlockForestryDoor door : ArboricultureBlocks.DOORS.getBlocks()) {
			add(door, createDoorTable(door));
		}

		//TODO: Make this work with Silk Touch
		LootItemCondition.Builder hasAsh =
			LootItemBlockStatePropertyCondition.hasBlockStateProperties(CharcoalBlocks.ASH.block())
				.setProperties(
					StatePropertiesPredicate.Builder.properties()
						.hasProperty(BlockAsh.AMOUNT, 0)
				).invert();

		LootItemCondition.Builder hasSilk =
			MatchTool.toolMatches(
				ItemPredicate.Builder.item().hasEnchantment(
					new EnchantmentPredicate(
						Enchantments.SILK_TOUCH,
						MinMaxBounds.Ints.atLeast(1)
					)
				)
			);

		registerLootTable(CharcoalBlocks.ASH, block ->
			LootTable.lootTable()
				.setParamSet(LootContextParamSets.BLOCK)

				// Normal ash drops
				.withPool(LootPool.lootPool()
					.when(hasAsh)
					.add(LootItem.lootTableItem(CoreItems.ASH))
					.apply(SetItemCountFunction.setCount(
						BinomialDistributionGenerator.binomial(2, 1.0f / 3.0f)
					))
				)

				// Normal charcoal drops
				.withPool(LootPool.lootPool()
					.when(hasAsh)
					.add(LootItem.lootTableItem(Items.CHARCOAL))
					.apply(CountBlockFunction.builder())
					.apply(ApplyBonusCount.addBonusBinomialDistributionCount(
						Enchantments.BLOCK_FORTUNE,
						23.0f / 40,
						2
					))
				)

				// Extra drop when silk touch is used
				// This is weird and goes against how Silk Touch should work but, to me, it makes sense
				// Because I don't want players to have 64 different types of ash block. So we'll just
				// Give them the default amount (0) when digging with silk touhc.
				.withPool(LootPool.lootPool()
					.when(hasSilk)
					.add(LootItem.lootTableItem(block))
				)
		);


		registerLootTable(CoreBlocks.PEAT, (block) -> LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(Blocks.DIRT))).withPool(LootPool.lootPool().apply(SetItemCountFunction.setCount(ConstantValue.exactly(2))).add(LootItem.lootTableItem(CoreItems.PEAT.item()))));
		registerDropping(CoreBlocks.HUMUS, Blocks.DIRT);

		// todo fix all of these
		registerEmptyTables(ArboricultureBlocks.PODS); // Handled by internal logic
		registerEmptyTables(ArboricultureBlocks.SAPLING_GE); // Handled by internal logic
		registerEmptyTables(ArboricultureBlocks.LEAVES);  // Handled by internal logic
		registerEmptyTables(LepidopterologyBlocks.COCOON);
		registerEmptyTables(LepidopterologyBlocks.COCOON_SOLID);

		registerLootTable(CoreBlocks.APATITE_ORE, this::createApatiteOreDrops);
		registerLootTable(CoreBlocks.DEEPSLATE_APATITE_ORE, this::createApatiteOreDrops);

		registerLootTable(CoreBlocks.TIN_ORE, block -> createOreDrop(block, CoreItems.RAW_TIN.item()));
		registerLootTable(CoreBlocks.DEEPSLATE_TIN_ORE, block -> createOreDrop(block, CoreItems.RAW_TIN.item()));

		dropSelf(CoreBlocks.RAW_TIN_BLOCK.block());

		registerDroppingWithSilkTouch(CoreBlocks.WAXSTONE, CoreBlocks.COBBLED_WAXSTONE);
		registerDroppingWithSilkTouch(CoreBlocks.REFRACTORY_WAXSTONE, CoreBlocks.COBBLED_REFRACTORY_WAXSTONE);
		registerDroppingWithSilkTouch(CoreBlocks.HONEYSTONE, CoreBlocks.COBBLED_HONEYSTONE);
	}

	private LootTable.Builder createApatiteOreDrops(Block block) {
		return createSilkTouchDispatchTable(block, applyExplosionDecay(block, LootItem.lootTableItem(CoreItems.APATITE.item()).apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 7.0F))).apply(ApplyBonusCount.addUniformBonusCount(Enchantments.BLOCK_FORTUNE, 2))));
	}

	private static Block getDecorativeLeaves(ForestryLeafType type) {
		return Block.byItem(type.getIndividual().getSpecies().getDecorativeLeaves().getItem());
	}

	public LootTable.Builder droppingWithChances(Block block, ForestryLeafType definition, float... chances) {
		return createSilkTouchOrShearsDispatchTable(block,
			applyExplosionCondition(block, LootItem.lootTableItem(ArboricultureItems.SAPLING)
				.apply(OrganismFunction.fromId(SpeciesUtil.TREE_TYPE.get().id(), definition.getSpeciesId())))
				.when(BonusLevelTableCondition.bonusLevelFlatChance(Enchantments.BLOCK_FORTUNE, chances)));
	}

	public void registerLootTable(FeatureBlock<?, ?> featureBlock, Function<Block, LootTable.Builder> builderFunction) {
		add(featureBlock.block(), builderFunction);
	}

	public void registerDropping(FeatureBlock<?, ?> featureBlock, ItemLike drop) {
		dropOther(featureBlock.block(), drop);
	}

	public void registerDroppingWithSilkTouch(FeatureBlock<?, ?> featureBlock, ItemLike drop) {
		Block block = featureBlock.block();
		add(block, createSingleItemTableWithSilkTouch(block, drop));
	}

	public void registerEmptyTables(FeatureBlockGroup<?, ?> blockGroup) {
		registerEmptyTables(blockGroup.blockArray());
	}

	public void registerEmptyTables(FeatureBlock<?, ?> featureBlock) {
		registerEmptyTables(featureBlock.block());
	}

	public void registerEmptyTables(Block... blocks) {
		for (Block block : blocks) {
			add(block, noDrop());
		}
	}

	@Override
	protected void add(Block block, LootTable.Builder builder) {
		super.add(block, builder);
		this.added.add(block);
	}

	@Override
	protected Iterable<Block> getKnownBlocks() {
		return this.added;
	}
}
