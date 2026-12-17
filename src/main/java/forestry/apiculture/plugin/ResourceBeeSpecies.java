package forestry.apiculture.plugin;

import forestry.api.apiculture.ForestryActivityTypes;
import forestry.api.apiculture.ForestryBeeSpecies;
import forestry.api.core.genetics.alleles.BeeChromosomes;
import forestry.api.core.genetics.alleles.ForestryAlleles;
import forestry.api.plugin.IApicultureRegistration;
import forestry.apiculture.bees.EnumHoneyComb;
import net.minecraft.network.chat.TextColor;

import static forestry.api.core.genetics.ForestryTaxa.*;
import static forestry.apiculture.features.ApicultureItems.BEE_COMBS;

// the new Forestry CE bee species offering modded resources
public class ResourceBeeSpecies {
	public static void register(IApicultureRegistration apiculture) {
		TextColor rockyStoneBodyColor = TextColor.fromRgb(0x999999);
		TextColor rockySlateBodyColor = TextColor.fromRgb(0x3d3d43);

		// todo needs genome double check
		// Rocky (Cobblestone)
		apiculture.registerSpecies(ForestryBeeSpecies.ROCKY, GENUS_ROCKY, SPECIES_ROCKY, false, TextColor.fromRgb(0x10ddaa))
			.setBody(rockyStoneBodyColor)
			.setGenome(genome -> {
				genome.set(BeeChromosomes.TEMPERATURE_TOLERANCE, ForestryAlleles.TOLERANCE_BOTH_2);
				genome.set(BeeChromosomes.ACTIVITY, ForestryActivityTypes.METATURNAL);
			})
			.setAuthority("TheDarkColour")
			.addProduct(BEE_COMBS.stack(EnumHoneyComb.ROCKY), 0.3f)
		;

		// todo needs genome
		// Sedimentary (Sand)
		// will lead to Tuff, Calcite, Amethyst
		apiculture.registerSpecies(ForestryBeeSpecies.SEDIMENTARY, GENUS_ROCKY, SPECIES_SEDIMENTARY, true, TextColor.fromRgb(0xd5c496))
			.setBody(rockyStoneBodyColor)
			.setAuthority("TheDarkColour")
			.addProduct(BEE_COMBS.stack(EnumHoneyComb.SANDY), 0.3f)
		;

		// todo needs genome
		// Igneous (Diorite)
		apiculture.registerSpecies(ForestryBeeSpecies.IGNEOUS, GENUS_ROCKY, SPECIES_IGNEOUS, true, TextColor.fromRgb(0xe9e9e9))
			.setBody(rockyStoneBodyColor)
			.setAuthority("TheDarkColour")
		;

		// todo needs genome
		// Metamorphic (Deepslate)
		apiculture.registerSpecies(ForestryBeeSpecies.METAMORPHIC, GENUS_ROCKY, SPECIES_METAMORPHIC, true, TextColor.fromRgb(0x797979))
			.setBody(rockySlateBodyColor)
			.setAuthority("TheDarkColour")
		;
	}
}
