package forestry.core.content.backpacks.gui;

import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import forestry.api.core.ForestryError;
import forestry.core.content.backpacks.BrokenTag;
import forestry.core.platform.gui.ledgers.Ledger;
import forestry.core.platform.gui.ledgers.LedgerManager;
import forestry.core.platform.util.StringUtil;

public class BrokenTagsLedger extends Ledger {
	// more would not fit on the screen
	private static final int MAX_SHOWN = 3;
	private static final int MAX_WIDTH = 180;

	private final Component text;

	public BrokenTagsLedger(LedgerManager manager, List<BrokenTag> brokenTags) {
		super(manager, "error", false, MAX_WIDTH);

		MutableComponent text = Component.translatable("for.gui.broken_tags.help");
		for (BrokenTag brokenTag : brokenTags.subList(0, Math.min(brokenTags.size(), MAX_SHOWN))) {
			text.append("\n\n").append(brokenTag.getMessage());
		}
		if (brokenTags.size() > MAX_SHOWN) {
			text.append("\n\n").append(Component.translatable("for.gui.broken_tags.more", brokenTags.size() - MAX_SHOWN));
		}
		this.text = text;
		this.maxHeight = StringUtil.getLineHeight(this.maxTextWidth, getTooltip(), this.text) + 20;
	}

	@Override
	public void draw(GuiGraphics graphics, int y, int x) {
		drawBackground(graphics, y, x);
		drawSprite(graphics, ForestryError.INVALID.getSprite(), x + 5, y + 4);

		if (isFullyOpened()) {
			int headerHeight = drawHeader(graphics, getTooltip(), x + 24, y + 8);
			drawSplitText(graphics, this.text, x + 14, y + 12 + headerHeight, this.maxTextWidth);
		}
	}

	@Override
	public Component getTooltip() {
		return Component.translatable("for.gui.broken_tags");
	}
}
