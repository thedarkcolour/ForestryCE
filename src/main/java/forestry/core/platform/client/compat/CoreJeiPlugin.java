package forestry.core.platform.client.compat;

import forestry.api.modules.ForestryModuleIds;
import forestry.core.content.analyzer.PortableAnalyzerScreen;
import forestry.core.features.CoreItems;
import forestry.core.platform.gui.widgets.ItemStackWidget;
import forestry.core.platform.util.JeiUtil;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IClickableIngredientFactory;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IClickableIngredient;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

@JeiPlugin
public class CoreJeiPlugin implements IModPlugin {
	@Override
	public ResourceLocation getPluginUid() {
		return ForestryModuleIds.CORE;
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		JeiUtil.addDescription(registration, CoreItems.COMPOST);
		JeiUtil.addDescription(registration, CoreItems.MULCH);
		JeiUtil.addDescription(registration, CoreItems.FERTILIZER_COMPOUND);
		// Explains that the Phosphor Torch is waterloggable (for.jei.description.phosphor_torch)
		JeiUtil.addDescription(registration, CoreItems.PHOSPHOR_TORCH_ITEM);
	}

	@Override
	public void registerGuiHandlers(IGuiHandlerRegistration registration) {
		// allows interacting with item widgets in Forestry GUIs
		registration.addGuiContainerHandler(PortableAnalyzerScreen.class, new PortableAnalyzerGuiHandler());
	}

	private static class PortableAnalyzerGuiHandler implements IGuiContainerHandler<PortableAnalyzerScreen> {
		@Override
		public Optional<? extends IClickableIngredient<?>> getClickableIngredientUnderMouse(IClickableIngredientFactory factory, PortableAnalyzerScreen screen, double mouseX, double mouseY) {
			int left = screen.getGuiLeft();
			int top = screen.getGuiTop();

			if (screen.getWidgetManager().getAtPosition(mouseX - left, mouseY - top) instanceof ItemStackWidget widget) {
				return factory.createBuilder(widget.getItemStack())
					.buildWithArea(left + widget.getX(), top + widget.getY(), widget.getWidth(), widget.getHeight());
			}
			return Optional.empty();
		}
	}
}
