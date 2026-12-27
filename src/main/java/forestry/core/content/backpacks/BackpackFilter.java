package forestry.core.content.backpacks;

import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.function.Predicate;

public class BackpackFilter implements Predicate<ItemStack> {
	private final TagKey<Item> acceptKey;
	private final TagKey<Item> rejectKey;
	// cache the current manager using weak reference to avoid memory leaks as the manager is regenerated
	private WeakReference<ResourceManager> checkedManager = new WeakReference<>(null);
	private List<BrokenTag> brokenTags = List.of();

	public BackpackFilter(TagKey<Item> acceptKey, TagKey<Item> rejectKey) {
		this.acceptKey = acceptKey;
		this.rejectKey = rejectKey;
	}

	public List<BrokenTag> getBrokenTags(ResourceManager manager) {
		if (!this.checkedManager.refersTo(manager)) {
			this.brokenTags = BrokenTag.getBrokenTags(manager, this.acceptKey, this.rejectKey);
			this.checkedManager = new WeakReference<>(manager);
		}
		return this.brokenTags;
	}

	@Override
	public boolean test(ItemStack itemStack) {
		// The backpack denies anything except what is allowed,
		// but from what is allowed you can say what will be rejected (like an override)
		// This allows broad wildcard "accept" types where you can still reject certain ones.
		return itemStack.is(this.acceptKey) && !itemStack.is(this.rejectKey);
	}
}
