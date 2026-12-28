package forestry.apiculture.bees.genetics;

import forestry.api.core.genetics.ClimateHelper;
import forestry.core.platform.util.TranslationKeys;
import net.minecraft.network.chat.Component;
import java.util.List;
import forestry.api.apiculture.IBeeHousing;
import forestry.api.apiculture.IBeeJubilance;
import forestry.api.apiculture.genetics.IBeeSpecies;
import forestry.api.core.genetics.IGenome;

public enum DefaultBeeJubilance implements IBeeJubilance {
	INSTANCE;

	@Override
	public boolean isJubilant(IBeeSpecies species, IGenome genome, IBeeHousing housing) {
		return housing.temperature() == species.getTemperature() && housing.humidity() == species.getHumidity();
	}

	@Override
	public List<Component> getDescription(IBeeSpecies species) {
		return List.of(Component.translatable(TranslationKeys.JUBILANCE_DEFAULT, ClimateHelper.toDisplay(species.getTemperature()), ClimateHelper.toDisplay(species.getHumidity())));
	}
}
