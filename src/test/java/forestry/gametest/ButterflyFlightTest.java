package forestry.gametest;

import java.util.UUID;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import forestry.api.ForestryConstants;
import forestry.lepidopterology.entities.AIButterflyFlee;
import forestry.lepidopterology.entities.EntityButterfly;
import forestry.lepidopterology.entities.EnumButterflyState;
import forestry.lepidopterology.features.LepidopterologyEntities;

@GameTestHolder(ForestryConstants.MOD_ID)
@PrefixGameTestTemplate(false)
public class ButterflyFlightTest {
	@GameTest(template = "empty")
	public static void butterflyFleesBelowZero(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos start = helper.absolutePos(new BlockPos(8, 2, 8));
		level.setBlockAndUpdate(start.below(), Blocks.GRASS_BLOCK.defaultBlockState());
		level.setBlockAndUpdate(start.north(2).below(), Blocks.GRASS_BLOCK.defaultBlockState());

		Vec3 pos = Vec3.atBottomCenterOf(start);
		EntityButterfly butterfly = new EntityButterfly(LepidopterologyEntities.BUTTERFLY.entityType(), level);
		butterfly.moveTo(pos.x, pos.y, pos.z, 0, 0);
		butterfly.setState(EnumButterflyState.RESTING);
		// with yaw zero this seed makes DefaultRandomPos sample the spot two blocks north
		butterfly.getRandom().setSeed(5709L);

		FakePlayer player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "ButterflyTest"));
		player.setPos(pos.add(0, 0, 1));
		level.addNewPlayer(player);
		try {
			helper.assertTrue(new AIButterflyFlee(butterfly).canUse(), "Butterfly did not flee at Y=" + pos.y);
			Vec3 target = butterfly.getDestination();
			helper.assertTrue(target != null && target.y < 0 && player.distanceToSqr(target) > player.distanceToSqr(pos),
				"Expected a destination below Y=0 farther from the player");
			helper.assertTrue(butterfly.getState() == EnumButterflyState.FLYING, "Butterfly did not take flight");
		} finally {
			player.discard();
		}
		helper.succeed();
	}
}
