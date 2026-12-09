package forestry.gametest;

import com.mojang.serialization.JsonOps;
import io.netty.buffer.Unpooled;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import forestry.api.ForestryConstants;
import forestry.core.content.backpacks.BackpackMode;
import forestry.core.content.backpacks.features.BackpackItems;
import forestry.core.content.backpacks.items.BackpackItem;
import forestry.core.features.CoreDataComponents;

@GameTestHolder(ForestryConstants.MOD_ID)
@PrefixGameTestTemplate(false)
public class BackpackModeTest {
	@GameTest(template = "empty")
	public static void shiftUseCyclesMode(GameTestHelper helper) {
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		player.setShiftKeyDown(true);

		ItemStack stack = BackpackItems.MINER_BACKPACK.stack();
		player.setItemInHand(InteractionHand.MAIN_HAND, stack);

		if (BackpackItem.getMode(stack) != BackpackMode.NEUTRAL || stack.has(CoreDataComponents.BACKPACK_MODE)) {
			helper.fail("Expected fresh backpack to be NEUTRAL without component, got " + BackpackItem.getMode(stack));
			return;
		}

		BackpackMode[] expected = {
			BackpackMode.LOCKED,
			BackpackMode.RECEIVE,
			BackpackMode.RESUPPLY,
			BackpackMode.NEUTRAL,
		};

		for (BackpackMode next : expected) {
			stack.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
			BackpackMode actual = BackpackItem.getMode(stack);
			if (actual != next) {
				helper.fail("Expected backpack mode " + next + " after shift-use, got " + actual);
				return;
			}
		}

		if (stack.has(CoreDataComponents.BACKPACK_MODE)) {
			helper.fail("Expected BACKPACK_MODE component to be removed when cycling back to NEUTRAL");
			return;
		}

		helper.succeed();
	}

	@GameTest(template = "empty")
	public static void codecAndStreamRoundTrip(GameTestHelper helper) {
		for (BackpackMode mode : BackpackMode.VALUES) {
			var json = BackpackMode.CODEC.encodeStart(JsonOps.INSTANCE, mode).getOrThrow();
			BackpackMode fromJson = BackpackMode.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
			if (fromJson != mode) {
				helper.fail("JSON round-trip mismatch for " + mode + ": got " + fromJson);
				return;
			}

			FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
			BackpackMode.STREAM_CODEC.encode(buf, mode);
			BackpackMode fromBuf = BackpackMode.STREAM_CODEC.decode(buf);
			if (fromBuf != mode) {
				helper.fail("Stream round-trip mismatch for " + mode + ": got " + fromBuf);
				return;
			}
		}
		helper.succeed();
	}
}
