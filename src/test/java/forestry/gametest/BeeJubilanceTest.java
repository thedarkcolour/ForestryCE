package forestry.gametest;

import java.util.List;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import forestry.api.ForestryConstants;
import forestry.api.apiculture.ForestryBeeJubilances;
import forestry.api.apiculture.ForestryBeeSpecies;
import forestry.api.apiculture.IBeeJubilance;
import forestry.api.apiculture.IJubilanceFactory;
import forestry.api.apiculture.genetics.IBeeSpeciesType;
import forestry.apiculture.bees.genetics.DefaultBeeJubilance;
import forestry.apiculture.bees.genetics.HermitBeeJubilance;
import forestry.core.platform.util.SpeciesUtil;

/**
 * Behavioral oracle for the jubilance registry (Task 1 of the data-driven bees Stage 3 plumbing). Proves the two
 * builtin {@link IBeeJubilance}s registered by {@code DefaultForestryPlugin} are addressable by id through
 * {@link IBeeSpeciesType#getJubilance} / {@link IBeeSpeciesType#getJubilanceSafe}, and that the safe getter returns
 * {@code null} for an unregistered id instead of throwing.
 */
@GameTestHolder(ForestryConstants.MOD_ID)
@PrefixGameTestTemplate(false)
public class BeeJubilanceTest {
	/** The two builtin jubilances must resolve to their exact singleton instances by id. */
	@GameTest(template = "empty")
	public static void builtinJubilancesResolveById(GameTestHelper helper) {
		IBeeSpeciesType beeType = SpeciesUtil.BEE_TYPE.get();

		IBeeJubilance defaultJubilance = beeType.getJubilance(ForestryBeeJubilances.DEFAULT);
		if (defaultJubilance != DefaultBeeJubilance.INSTANCE) {
			helper.fail("getJubilance(DEFAULT) did not resolve to DefaultBeeJubilance.INSTANCE");
			return;
		}

		IBeeJubilance hermitJubilance = beeType.getJubilance(ForestryBeeJubilances.HERMIT);
		if (hermitJubilance != HermitBeeJubilance.INSTANCE) {
			helper.fail("getJubilance(HERMIT) did not resolve to HermitBeeJubilance.INSTANCE");
			return;
		}

		helper.succeed();
	}

	/** The safe getter must return null for an id that was never registered, rather than throwing. */
	@GameTest(template = "empty")
	public static void unregisteredJubilanceSafeGetterReturnsNull(GameTestHelper helper) {
		IBeeSpeciesType beeType = SpeciesUtil.BEE_TYPE.get();

		IBeeJubilance jubilance = beeType.getJubilanceSafe(ForestryConstants.forestry("nonexistent"));
		if (jubilance != null) {
			helper.fail("getJubilanceSafe(nonexistent) returned " + jubilance + ", expected null");
			return;
		}

		helper.succeed();
	}

	@GameTest(template = "empty")
	public static void jubilanceDescriptions(GameTestHelper helper) {
		IBeeSpeciesType type = SpeciesUtil.BEE_TYPE.get();
		IJubilanceFactory factory = type.getJubilanceFactory();

		assertDescription(helper, type, factory.getDefault(), "Requires exact climate preferences: Normal temperature, Normal humidity.");
		assertDescription(helper, type, factory.getHermit(), "Requires the surrounding area to be completely free of mobs except for players.");
		assertDescription(helper, type, factory.getRequiresResource(BlockTags.DIRT), "Requires #minecraft:dirt directly below the hive.");
		assertDescription(helper, type, factory.getRequiresResource(Blocks.STONE.defaultBlockState()), "Requires Stone directly below the hive.");
		assertDescription(helper, type, factory.getRequiresResource(Blocks.STONE.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState()),
			"Requires any of the following directly below the hive:", "Stone", "Block of Gold");
		// a jubilance from another mod might not have a description
		assertDescription(helper, type, (species, genome, housing) -> true);
		helper.succeed();
	}

	private static void assertDescription(GameTestHelper helper, IBeeSpeciesType type, IBeeJubilance jubilance, String... expected) {
		// forest bee, Normal temperature and Normal humidity
		List<String> actual = jubilance.getDescription(type.getSpecies(ForestryBeeSpecies.FOREST)).stream().map(Component::getString).toList();
		helper.assertTrue(actual.equals(List.of(expected)), "expected " + List.of(expected) + ", got " + actual);
	}
}
