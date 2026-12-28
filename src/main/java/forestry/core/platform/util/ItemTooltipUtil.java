package forestry.core.platform.util;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class ItemTooltipUtil {
	// todo this should probably be removed
	public static void addInformation(ItemStack stack, List<Component> tooltip) {
		String translationKey = stack.getDescriptionId();
		String tooltipKey = translationKey + ".tooltip";
		if (Translator.canTranslateToLocal(tooltipKey)) {
			tooltip.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.GRAY));
		}
	}

	public static void addShiftInformation(List<Component> tooltip) {
		tooltip.add(Component.translatable("for.gui.tooltip.tmi", "< %s >").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY));
	}
}
