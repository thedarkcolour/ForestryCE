package forestry.core.content.machines.recipes.jei.fermenter;

import forestry.api.ForestryConstants;
import forestry.api.core.machines.IFermenterRecipe;
import forestry.api.core.machines.IVariableFermentable;
import forestry.core.content.machines.blocks.FactoryBlockType;
import forestry.core.content.machines.features.FactoryBlocks;
import forestry.core.platform.config.Constants;
import forestry.core.platform.recipes.jei.ForestryRecipeCategory;
import forestry.core.platform.recipes.jei.ForestryRecipeType;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.neoforge.NeoForgeTypes;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.Arrays;
import java.util.List;
import forestry.api.ForestryDataMaps;
import forestry.core.platform.recipes.jei.JeiDataMaps;

public class FermenterRecipeCategory extends ForestryRecipeCategory<IFermenterRecipe> {
	private static final ResourceLocation TEXTURE = ForestryConstants.forestry(Constants.TEXTURE_PATH_GUI + "/fermenter.png");

	private final IDrawableAnimated progressBar0;
	private final IDrawableAnimated progressBar1;
	private final IDrawable tankOverlay;
	private final IDrawable icon;

	public FermenterRecipeCategory(IGuiHelper guiHelper) {
		super(guiHelper.createDrawable(TEXTURE, 34, 18, 108, 60), "block.forestry.fermenter");

		IDrawableStatic progressBarDrawable0 = guiHelper.createDrawable(TEXTURE, 176, 60, 4, 18);
		this.progressBar0 = guiHelper.createAnimatedDrawable(progressBarDrawable0, 40, IDrawableAnimated.StartDirection.BOTTOM, false);
		IDrawableStatic progressBarDrawable1 = guiHelper.createDrawable(TEXTURE, 176, 78, 4, 18);
		this.progressBar1 = guiHelper.createAnimatedDrawable(progressBarDrawable1, 80, IDrawableAnimated.StartDirection.BOTTOM, false);
		this.tankOverlay = guiHelper.createDrawable(TEXTURE, 192, 0, 16, 58);
		ItemStack fermenter = new ItemStack(FactoryBlocks.PLAIN.get(FactoryBlockType.FERMENTER).block());
		this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, fermenter);
	}

	@Override
	public RecipeType<IFermenterRecipe> getRecipeType() {
		return ForestryRecipeType.FERMENTER;
	}

	@Override
	public IDrawable getIcon() {
		return this.icon;
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, IFermenterRecipe recipe, IFocusGroup focuses) {
		IRecipeSlotBuilder ingredientInputSlot = builder.addSlot(RecipeIngredientRole.INPUT, 51, 5)
			.addIngredients(recipe.ingredient());

		builder.addSlot(RecipeIngredientRole.INPUT, 41, 39)
			.addItemStacks(JeiDataMaps.stacks(ForestryDataMaps.FERMENTER_FUELS));

		// the fermenter drains one unit of fluid per unit of fermentation, not the ingredient amount
		List<FluidStack> fluidInputs = Arrays.stream(recipe.fluidIngredient().getFluids())
			.map(fluid -> fluid.copyWithAmount(recipe.fermentationValue()))
			.toList();
		builder.addSlot(RecipeIngredientRole.INPUT, 1, 1)
			.setFluidRenderer(3000, false, 16, 58)
			.setOverlay(this.tankOverlay, 0, 0)
			.addIngredients(NeoForgeTypes.FLUID_STACK, fluidInputs);

		final int baseAmount = Math.round(recipe.fermentationValue() * recipe.resultAmountMultiplier());
		List<FluidStack> outputs =
			Arrays.stream(recipe.ingredient().getItems())
				.map(fermentable -> {
					int amount = baseAmount;
					if (fermentable.getItem() instanceof IVariableFermentable variableFermentable) {
						amount *= variableFermentable.getFermentationModifier(fermentable);
					}
					return new FluidStack(recipe.resultFluid(), amount);
				})
				.toList();

		IRecipeSlotBuilder fluidOutputSlot = builder.addSlot(RecipeIngredientRole.OUTPUT, 91, 1)
			.setFluidRenderer(3000, false, 16, 58)
			.setOverlay(this.tankOverlay, 0, 0);
		for (FluidStack output : outputs) {
			fluidOutputSlot.addFluidStack(output.getFluid(), output.getAmount());
		}

		builder.createFocusLink(ingredientInputSlot, fluidOutputSlot);
	}

	@Override
	public void draw(IFermenterRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
		super.draw(recipe, recipeSlotsView, graphics, mouseX, mouseY);
		this.progressBar0.draw(graphics, 40, 14);
		this.progressBar1.draw(graphics, 64, 28);
	}
}
