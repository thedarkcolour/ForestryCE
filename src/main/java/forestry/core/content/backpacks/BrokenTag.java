package forestry.core.content.backpacks;

import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagFile;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// entry is empty unless the reason is MISSING_ENTRY, pack is empty if the reason is UNDEFINED
public record BrokenTag(ResourceLocation tag, Reason reason, String entry, String pack) {
	public static final StreamCodec<RegistryFriendlyByteBuf, BrokenTag> STREAM_CODEC = StreamCodec.composite(
		ResourceLocation.STREAM_CODEC, BrokenTag::tag,
		NeoForgeStreamCodecs.enumCodec(Reason.class), BrokenTag::reason,
		ByteBufCodecs.STRING_UTF8, BrokenTag::entry,
		ByteBufCodecs.STRING_UTF8, BrokenTag::pack,
		BrokenTag::new
	);

	// from TagLoader.load
	private static final FileToIdConverter ITEM_TAGS = FileToIdConverter.json(Registries.tagsDirPath(Registries.ITEM));

	public Component getMessage() {
		String name = "#" + this.tag;
		return switch (this.reason) {
			case MISSING_ENTRY ->
				Component.translatable("for.gui.broken_tags.missing_entry", name, this.entry, this.pack);
			case UNREADABLE -> Component.translatable("for.gui.broken_tags.unreadable", name, this.pack);
			case UNDEFINED -> Component.translatable("for.gui.broken_tags.undefined", name);
		};
	}

	@SafeVarargs
	public static List<BrokenTag> getBrokenTags(ResourceManager manager, TagKey<Item>... tagsToCheck) {
		List<BrokenTag> brokenTags = new ArrayList<>();
		Map<ResourceLocation, TagStatus> statuses = new HashMap<>();

		for (TagKey<Item> tag : tagsToCheck) {
			if (getTagStatus(manager, tag.location(), statuses, brokenTags) == TagStatus.UNDEFINED) {
				brokenTags.add(new BrokenTag(tag.location(), Reason.UNDEFINED, "", ""));
			}
		}

		return brokenTags;
	}

	private static TagStatus getTagStatus(ResourceManager manager, ResourceLocation tag, Map<ResourceLocation, TagStatus> statuses, List<BrokenTag> broken) {
		// skip already checked tags
		TagStatus existing = statuses.get(tag);
		if (existing != null) {
			return existing;
		}
		// assume loaded by default
		statuses.put(tag, TagStatus.LOADED);

		TagStatus status = TagStatus.UNDEFINED;
		List<Pair<TagEntry, String>> entries = new ArrayList<>();

		// read all entries in the tag
		for (Resource resource : manager.getResourceStack(ITEM_TAGS.idToFile(tag))) {
			status = TagStatus.LOADED;

			try (Reader reader = resource.openAsReader()) {
				TagFile file = TagFile.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow();
				if (file.replace()) {
					entries.clear();
				}
				for (TagEntry entry : file.entries()) {
					entries.add(Pair.of(entry, resource.sourcePackId()));
				}
			} catch (Exception e) {
				broken.add(new BrokenTag(tag, Reason.UNREADABLE, "", resource.sourcePackId()));
			}
		}

		// recursively check the status of each entry and report broken children
		for (Pair<TagEntry, String> sourcedEntry : entries) {
			TagEntry entry = sourcedEntry.getFirst();
			TagStatus entryStatus;

			if (entry.isTag()) {
				entryStatus = getTagStatus(manager, entry.getId(), statuses, broken);
			} else {
				entryStatus = BuiltInRegistries.ITEM.containsKey(entry.getId()) ? TagStatus.LOADED : TagStatus.UNDEFINED;
			}

			if (!entry.isRequired() || entryStatus == TagStatus.LOADED) {
				continue;
			}

			status = TagStatus.ERRORED;

			// a dropped tag was already reported at the entry that broke it
			if (entryStatus == TagStatus.UNDEFINED) {
				broken.add(new BrokenTag(tag, Reason.MISSING_ENTRY, entry.toString(), sourcedEntry.getSecond()));
			}
		}

		statuses.put(tag, status);
		return status;
	}

	public enum Reason {
		MISSING_ENTRY,
		UNREADABLE,
		UNDEFINED,
	}

	private enum TagStatus {
		LOADED,
		ERRORED,
		UNDEFINED,
	}
}
