package forestry.apiculture.bees.genetics;

import net.minecraft.world.level.block.Block;
import net.minecraft.tags.TagKey;
import forestry.core.platform.util.TranslationKeys;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;
import com.mojang.serialization.MapCodec;
import forestry.api.apiculture.IBeeHousing;
import forestry.api.apiculture.IBeeJubilance;
import forestry.api.apiculture.genetics.IBeeSpecies;
import forestry.api.core.genetics.IGenome;
import forestry.core.platform.tile.TileUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class RequiresResourceBeeJubilance implements IBeeJubilance {
	public static final MapCodec<RequiresResourceBeeJubilance> MAP_CODEC = BlockMatcher.CODEC.fieldOf("blocks")
		.xmap(RequiresResourceBeeJubilance::new, jubilance -> jubilance.blocks);

	private final BlockMatcher blocks;

	public RequiresResourceBeeJubilance(BlockMatcher blocks) {
		this.blocks = blocks;
	}

	@Override
	public MapCodec<? extends IBeeJubilance> codec() {
		return MAP_CODEC;
	}

	@Override
	public boolean isJubilant(IBeeSpecies species, IGenome genome, IBeeHousing housing) {
		Level level = housing.getLevel();
		BlockPos pos = housing.getBlockPos();

		BlockEntity tile;
		do {
			pos = pos.below();
			tile = TileUtil.getTile(level, pos);
		} while (tile instanceof IBeeHousing && pos.getY() > 0);

		return this.blocks.matches(level.getBlockState(pos));
	}

	@Override
	public List<Component> getDescription(IBeeSpecies species) {
		return switch (this.blocks) {
			case BlockMatcher.Tag(TagKey<Block> tag) -> List.of(Component.translatable(TranslationKeys.JUBILANCE_REQUIRES_RESOURCE, "#" + tag.location()));
			case BlockMatcher.Direct(List<Block> blocks) when blocks.size() == 1 -> List.of(Component.translatable(TranslationKeys.JUBILANCE_REQUIRES_RESOURCE, blocks.getFirst().getName()));
			case BlockMatcher.Direct(List<Block> blocks) -> {
				List<Component> lines = new ArrayList<>();
				lines.add(Component.translatable(TranslationKeys.JUBILANCE_REQUIRES_ANY_RESOURCE));
				for (Block block : blocks) {
					lines.add(block.getName());
				}
				yield lines;
			}
		};
	}
}
