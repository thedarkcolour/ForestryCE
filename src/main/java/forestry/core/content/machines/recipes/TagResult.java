package forestry.core.content.machines.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.core.platform.config.ForestryConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.StreamSupport;

public final class TagResult {
	public static final Codec<TagResult> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		TagKey.codec(Registries.ITEM).fieldOf("tag").forGetter(TagResult::tag),
		ExtraCodecs.intRange(1, 99).optionalFieldOf("count", 1).forGetter(TagResult::count)
	).apply(instance, TagResult::new));
	// sends the server's choice so the client can never pick a different item
	public static final StreamCodec<RegistryFriendlyByteBuf, TagResult> STREAM_CODEC = StreamCodec.composite(
		ResourceLocation.STREAM_CODEC.map(location -> TagKey.create(Registries.ITEM, location), TagKey::location), TagResult::tag,
		ByteBufCodecs.VAR_INT, TagResult::count,
		ItemStack.OPTIONAL_STREAM_CODEC, TagResult::resolve,
		(tag, count, stack) -> new TagResult(tag, count, () -> stack)
	);

	private final TagKey<Item> tag;
	private final int count;
	private final Supplier<ItemStack> result;

	public TagResult(TagKey<Item> tag, int count) {
		// lazy because tags are not bound yet while recipes decode
		this(tag, count, Lazy.of(() -> pick(tag, count)));
	}

	private TagResult(TagKey<Item> tag, int count, Supplier<ItemStack> result) {
		this.tag = tag;
		this.count = count;
		this.result = result;
	}

	public TagKey<Item> tag() {
		return this.tag;
	}

	public int count() {
		return this.count;
	}

	public ItemStack resolve() {
		return this.result.get().copy();
	}

	private static ItemStack pick(TagKey<Item> tag, int count) {
		List<? extends String> preferred = ForestryConfig.SERVER.preferredResultNamespaces.get();
		Comparator<Holder<Item>> order = Comparator.<Holder<Item>>comparingInt(holder -> {
			int index = preferred.indexOf(namespace(holder));
			return index == -1 ? Integer.MAX_VALUE : index;
		}).thenComparing(holder -> holder.unwrapKey().orElseThrow().location());

		return StreamSupport.stream(BuiltInRegistries.ITEM.getTagOrEmpty(tag).spliterator(), false)
			.min(order)
			.map(holder -> new ItemStack(holder, count))
			.orElse(ItemStack.EMPTY);
	}

	private static String namespace(Holder<Item> holder) {
		return holder.unwrapKey().orElseThrow().location().getNamespace();
	}
}
