package forestry.apiculture.proxy;

import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import forestry.core.platform.models.ClientManager;
import forestry.apiculture.features.ApicultureItems;
import forestry.api.ForestryConstants;
import forestry.api.apiculture.genetics.BeeLifeStage;
import forestry.api.client.IClientModuleHandler;
import forestry.api.client.IForestryClientApi;
import forestry.apiculture.client.BeeClientManager;
import forestry.apiculture.features.ApicultureBlocks;
import forestry.apiculture.features.ApicultureCrates;
import forestry.apiculture.features.ApicultureMenuTypes;
import forestry.apiculture.alveary.AlvearyScreen;
import forestry.apiculture.alveary.AlvearyHygroregulatorScreen;
import forestry.apiculture.alveary.AlvearySieveScreen;
import forestry.apiculture.alveary.AlvearySwarmerScreen;
import forestry.apiculture.bees.BeeHousingScreen;
import forestry.apiculture.models.ModelBee;
import forestry.apiculture.particles.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.List;

public class ApicultureClientHandler implements IClientModuleHandler {
	@Override
	public void registerEvents(IEventBus modBus) {
		modBus.addListener(ApicultureClientHandler::registerBlockColors);
		modBus.addListener(ApicultureClientHandler::registerItemColors);
		modBus.addListener(ApicultureClientHandler::setupClient);
		modBus.addListener(ApicultureClientHandler::registerMenus);
		modBus.addListener(ApicultureClientHandler::registerParticleFactory);
		modBus.addListener(ApicultureClientHandler::handleSprites);
		modBus.addListener(ApicultureClientHandler::registerModelLoaders);
		modBus.addListener(ApicultureClientHandler::registerCustomBeeModels);
	}

	private static void setupClient(FMLClientSetupEvent event) {
		// todo use JSON render_type field
		event.enqueueWork(() -> ApicultureBlocks.COMB_BLOCK.getList().forEach((block) -> ItemBlockRenderTypes.setRenderLayer(block, RenderType.cutout())));
	}

	private static void registerMenus(RegisterMenuScreensEvent event) {
		event.register(ApicultureMenuTypes.ALVEARY.menuType(), AlvearyScreen::new);
		event.register(ApicultureMenuTypes.ALVEARY_HYGROREGULATOR.menuType(), AlvearyHygroregulatorScreen::new);
		event.register(ApicultureMenuTypes.ALVEARY_SIEVE.menuType(), AlvearySieveScreen::new);
		event.register(ApicultureMenuTypes.ALVEARY_SWARMER.menuType(), AlvearySwarmerScreen::new);
		event.register(ApicultureMenuTypes.BEE_HOUSING.menuType(), BeeHousingScreen::new);
	}

	private static void registerParticleFactory(RegisterParticleProvidersEvent event) {
		event.registerSprite(ApicultureParticles.BEE_EXPLORER_PARTICLE.value(), (data, level, x, y, z, xSpeed, ySpeed, zSpeed) -> new BeeExploreParticle(level, x, y, z, data.destination(), data.color()));
		event.registerSprite(ApicultureParticles.BEE_ROUND_TRIP_PARTICLE.value(), (data, level, x, y, z, xSpeed, ySpeed, zSpeed) -> new BeeRoundTripParticle(level, x, y, z, data.destination(), data.color()));
		event.registerSprite(ApicultureParticles.BEE_TARGET_ENTITY_PARTICLE.value(), (data, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
			Entity entity = level.getEntity(data.entity());
			return entity == null ? null : new BeeTargetEntityParticle(level, x, y, z, entity, data.color());
		});
	}

	private static void handleSprites(TextureAtlasStitchedEvent event) {
		TextureAtlas map = event.getAtlas();
		if (map.location().equals(TextureAtlas.LOCATION_PARTICLES)) {
			for (int i = 0; i < SnowParticle.SPRITES.length; i++) {
				SnowParticle.SPRITES[i] = map.getSprite(ForestryConstants.forestry("snow." + (i + 1)));
			}
		}
	}

	private static void registerModelLoaders(ModelEvent.RegisterGeometryLoaders event) {
		event.register(ForestryConstants.forestry("bee_ge"), new ModelBee.Loader());
	}

	private static void registerCustomBeeModels(ModelEvent.RegisterAdditional event) {
		BeeClientManager manager = (BeeClientManager) IForestryClientApi.INSTANCE.getBeeManager();

		List<ResourceLocation> customModels = BeeClientManager.CUSTOM_MODEL_LISTER.listMatchingResources(Minecraft.getInstance().getResourceManager())
			.keySet()
			.stream()
			.map(BeeClientManager.CUSTOM_MODEL_LISTER::fileToId)
			.toList();

		manager.setPackCustomModels(customModels);

		// CoreClientHandler may have registered the bee models before the pack models were found
		for (BeeLifeStage stage : BeeLifeStage.values()) {
			for (ResourceLocation location : manager.getAllModelLocations(stage)) {
				event.register(ModelResourceLocation.standalone(location));
			}
		}
	}

	private static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
		event.register(ClientManager.FORESTRY_BLOCK_COLOR, ApicultureBlocks.COMB_BLOCK.blockArray());
	}

	private static void registerItemColors(RegisterColorHandlersEvent.Item event) {
		event.register(ClientManager.FORESTRY_ITEM_COLOR, ApicultureBlocks.COMB_BLOCK.blockArray());
		event.register(ClientManager.FORESTRY_ITEM_COLOR,
			ApicultureItems.BEE_QUEEN.item(),
			ApicultureItems.BEE_DRONE.item(),
			ApicultureItems.BEE_PRINCESS.item(),
			ApicultureItems.BEE_LARVAE.item()
		);
		event.register(ClientManager.FORESTRY_ITEM_COLOR, ApicultureItems.PROPOLIS.itemArray());
		event.register(ClientManager.FORESTRY_ITEM_COLOR, ApicultureItems.POLLEN_CLUSTER.itemArray());
		event.register(ClientManager.FORESTRY_ITEM_COLOR, ApicultureItems.BEE_COMBS.itemArray());

		// Crates for bee products. Registered here rather than in CoreClientHandler so the base
		// artifact does not name a bee item
		event.register(ClientManager.FORESTRY_ITEM_COLOR, ApicultureCrates.CRATED_BEE_COMBS.itemArray());
		event.register(ClientManager.FORESTRY_ITEM_COLOR,
			ApicultureCrates.CRATED_POLLEN_CLUSTER_NORMAL.item(),
			ApicultureCrates.CRATED_POLLEN_CLUSTER_CRYSTALLINE.item(),
			ApicultureCrates.CRATED_PROPOLIS.item());
	}

}
