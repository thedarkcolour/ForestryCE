package forestry.core.content.analyzer;

import forestry.api.client.IForestryClientApi;
import forestry.api.client.genetics.IAnalyzerGraphics;
import forestry.api.client.genetics.IAnalyzerPlugin;
import forestry.api.core.genetics.IIndividual;
import forestry.api.core.genetics.ILifeStage;
import forestry.api.core.genetics.ISpecies;
import forestry.api.core.genetics.ISpeciesType;
import forestry.api.core.genetics.capability.IIndividualHandlerItem;
import forestry.apiimpl.client.genetics.AnalyzerScreenGraphics;
import forestry.core.platform.client.ForestryColors;
import forestry.core.platform.config.Constants;
import forestry.core.platform.gui.ForestryMenu;
import forestry.core.platform.gui.ForestryScreen;
import forestry.core.platform.gui.widgets.WidgetManager;
import forestry.core.platform.inventory.PortableAnalyzerInventory;
import forestry.core.platform.render.ColourProperties;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.List;

// Portable analyzer
public class PortableAnalyzerScreen extends ForestryScreen<PortableAnalyzerMenu> {
	private final PortableAnalyzerInventory itemInventory;
	private List<String> hints = List.of();

	public PortableAnalyzerScreen(PortableAnalyzerMenu container, Inventory playerInv, Component name) {
		super(Constants.TEXTURE_PATH_GUI + "/portable_analyzer.png", container, playerInv, name);

		this.itemInventory = container.getItemInventory();
		this.imageWidth = 247;
		this.imageHeight = 238;
	}

	public static int getColorCoding(boolean dominant) {
		return dominant ? ForestryColors.DOMINANT_RED : ForestryColors.RECESSIVE_BLUE;
	}

	@Override
	protected void drawBackground(GuiGraphics graphics) {
		super.drawBackground(graphics);

		if (this.itemInventory.isCreative()) {
			graphics.blit(this.textureFile, this.leftPos + 8, this.topPos + 8, 209, 137, 248, 8, 1, 137, 256, 256);
		} else if (this.itemInventory.getItem(PortableAnalyzerInventory.SLOT_ENERGY).isEmpty()) {
			graphics.blit(this.textureFile, this.leftPos + 222, this.topPos + 7, 220, 238, 18, 18);
		} else {
			// the honey slot has its icon baked in, so use the frame of the specimen slot
			graphics.blit(this.textureFile, this.leftPos + 222, this.topPos + 7, 222, 25, 18, 18);
		}

		drawEmptySlotIcon(graphics, PortableAnalyzerInventory.SLOT_SPECIMEN, 204);
		for (int i = PortableAnalyzerInventory.SLOT_ANALYZE_1; i <= PortableAnalyzerInventory.SLOT_ANALYZE_5; i++) {
			drawEmptySlotIcon(graphics, i, (i - PortableAnalyzerInventory.SLOT_ANALYZE_1) * 16);
		}
	}

	// not Slot.getNoItemIcon, which only supports atlas sprites
	private void drawEmptySlotIcon(GuiGraphics graphics, int slotIndex, int u) {
		Slot slot = this.menu.getSlot(ForestryMenu.PLAYER_INV_SLOTS + slotIndex);
		if (!slot.hasItem()) {
			graphics.blit(this.textureFile, this.leftPos + slot.x, this.topPos + slot.y, u, 240, 16, 16);
		}
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
		// clear out widgets from previous frame to avoid overlapping
		this.widgetManager.clear();

		super.renderBg(graphics, partialTicks, mouseX, mouseY);

		int specimenSlot = getSpecimenSlot();
		if (specimenSlot < PortableAnalyzerInventory.SLOT_ANALYZE_1) {
			drawAnalyticsOverview(graphics);
			return;
		}

		ItemStack stackInSlot = this.itemInventory.getItem(specimenSlot);

		IIndividualHandlerItem.ifPresent(stackInSlot, (individual, stage) -> {
			drawIndividualInfo(graphics, mouseX, mouseY, specimenSlot, individual, stage, stackInSlot);
		});
	}

	private <S extends ISpecies<I>, I extends IIndividual> void drawIndividualInfo(GuiGraphics graphics, int mouseX, int mouseY, int slot, I individual, ILifeStage stage, ItemStack stack) {
		ISpeciesType<S, I> type = individual.getType().cast();
		IAnalyzerPlugin<S, I> plugin = IForestryClientApi.INSTANCE.getGeneticManager().getAnalyzerPlugin(type);

		// prefer new style plugin, but fallback to old style
		if (plugin != null) {
			IAnalyzerGraphics<S, I> analyzerGraphics = new AnalyzerScreenGraphics<>(graphics, this, mouseX, mouseY, individual);

			switch (slot) {
				case PortableAnalyzerInventory.SLOT_ANALYZE_1 ->
					plugin.drawPage1(analyzerGraphics, individual, stage, stack);
				case PortableAnalyzerInventory.SLOT_ANALYZE_2 ->
					plugin.drawPage2(analyzerGraphics, individual, stage, stack);
				case PortableAnalyzerInventory.SLOT_ANALYZE_3 ->
					plugin.drawPage3(analyzerGraphics, individual, stage, stack);
				case PortableAnalyzerInventory.SLOT_ANALYZE_4 ->
					plugin.drawPage4(analyzerGraphics, individual, stage, stack);
				case PortableAnalyzerInventory.SLOT_ANALYZE_5 ->
					plugin.drawPage5(analyzerGraphics, individual, stage, stack);
				default -> drawAnalyticsOverview(graphics);
			}
		} else {
			// draw "unsupported" screen
		}
	}

	private int getSpecimenSlot() {
		for (int k = PortableAnalyzerInventory.SLOT_SPECIMEN; k <= PortableAnalyzerInventory.SLOT_ANALYZE_5; k++) {
			ItemStack stackInSlot = this.itemInventory.getItem(k);

			if (!stackInSlot.isEmpty() && IIndividualHandlerItem.filter(stackInSlot, IIndividual::isAnalyzed)) {
				return k;
			}
		}
		return -1;
	}

	public void drawAnalyticsOverview(GuiGraphics graphics) {
		this.textLayout.startPage(graphics);

		Component title = Component.translatable("for.gui.portablealyzer");
		this.textLayout.drawCenteredLine(graphics, title, 8, 208, ColourProperties.INSTANCE.get("gui.screen"));
		this.textLayout.newLine();

		graphics.drawWordWrap(this.font, Component.translatable("for.gui.portablealyzer.help"), this.leftPos + 0 + 16, this.topPos + 32, 200, ColourProperties.INSTANCE.get("gui.screen"));
		this.textLayout.newLine();
		this.textLayout.newLine();
		this.textLayout.newLine();
		this.textLayout.newLine();

		this.textLayout.drawLine(graphics, Component.translatable("for.gui.alyzer.overview").append(":"), 16);
		this.textLayout.newLine();
		this.textLayout.drawLine(graphics, Component.literal("I  : ").append(Component.translatable("for.gui.general")), 16);
		this.textLayout.newLine();
		this.textLayout.drawLine(graphics, Component.literal("II : ").append(Component.translatable("for.gui.environment")), 16);
		this.textLayout.newLine();
		this.textLayout.drawLine(graphics, Component.literal("III: ").append(Component.translatable("for.gui.produce")), 16);
		this.textLayout.newLine();
		this.textLayout.drawLine(graphics, Component.literal("IV : ").append(Component.translatable("for.gui.evolution")), 16);
		this.textLayout.newLine();
		this.textLayout.drawLine(graphics, Component.literal("V : ").append(Component.translatable("for.gui.classification")), 16);

		this.textLayout.endPage(graphics);
	}

	public WidgetManager getWidgetManager() {
		return this.widgetManager;
	}

	@Override
	protected void addLedgers() {
		addErrorLedger(this.itemInventory);
		this.hints = getHints();
		addHintLedger(this.hints);
	}

	@Override
	public void containerTick() {
		super.containerTick();

		// update hints when the slot changes
		List<String> hints = getHints();

		if (!hints.equals(this.hints)) {
			this.hints = hints;
			// does not clear the error ledger (the error ledger is special)
			this.ledgerManager.clear();
			addHintLedger(hints);
		}
	}

	public List<String> getHints() {
		IIndividual individual = IIndividualHandlerItem.getIndividual(this.itemInventory.getSpecimen());
		if (individual == null) {
			return List.of();
		}

		IAnalyzerPlugin<?, ?> plugin = IForestryClientApi.INSTANCE.getGeneticManager().getAnalyzerPlugin(individual.getType());
		if (plugin == null) {
			return List.of();
		}

		return plugin.getHints();
	}
}
