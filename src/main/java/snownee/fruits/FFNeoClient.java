package snownee.fruits;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.BeeRenderer;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import snownee.fruits.bee.BeeModule;
import snownee.fruits.cherry.CherryModule;
import snownee.fruits.client.SlidingDoorRenderer;
import snownee.fruits.client.particle.FoodSmokeParticle;
import snownee.fruits.client.particle.GhostParticle;
import snownee.fruits.client.particle.PetalParticle;
import snownee.fruits.food.FoodModule;
import snownee.fruits.gadget.GadgetModule;
import snownee.fruits.gadget.vac.AirVortexParticle;
import snownee.fruits.gadget.vac.ItemProjectileRenderer;
import snownee.kiwi.KiwiGO;

@EventBusSubscriber(modid = FruitfulFun.ID, value = Dist.CLIENT)
public final class FFNeoClient {
	@SubscribeEvent
	public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(CoreModule.SLIDING_DOOR.getOrCreate(), SlidingDoorRenderer::new);
		registerBoatRenderer(event, "citrus", FFBoats.CITRUS_BOAT);
		registerBoatRenderer(event, "citrus", FFBoats.CITRUS_CHEST_BOAT);
		registerBoatRenderer(event, "redlove", FFBoats.REDLOVE_BOAT);
		registerBoatRenderer(event, "redlove", FFBoats.REDLOVE_CHEST_BOAT);
		if (Hooks.gadget) {
			event.registerEntityRenderer(GadgetModule.ITEM_PROJECTILE.getOrCreate(), ItemProjectileRenderer::new);
			event.registerEntityRenderer(GadgetModule.SUMMONED_BEE.getOrCreate(), BeeRenderer::new);
		}
	}

	private static void registerBoatRenderer(
			EntityRenderersEvent.RegisterRenderers event,
			String wood,
			KiwiGO<? extends EntityType<? extends AbstractBoat>> boat) {
		boolean isChestBoat = boat.key().getPath().endsWith("_chest_boat");
		ModelLayerLocation modelLayer = new ModelLayerLocation(
				FruitfulFun.id((isChestBoat ? "chest_boat/" : "boat/") + wood), "main");
		event.registerEntityRenderer(boat.getOrCreate(), $ -> new BoatRenderer($, modelLayer));
	}

	@SubscribeEvent
	public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
		event.registerSpriteSet(CherryModule.PETAL_CHERRY.getOrCreate(), PetalParticle.Factory::new);
		event.registerSpriteSet(CherryModule.PETAL_REDLOVE.getOrCreate(), PetalParticle.Factory::new);
		if (Hooks.bee) {
			event.registerSpriteSet(BeeModule.GHOST.getOrCreate(), GhostParticle.EmissiveProvider::new);
		}
		if (Hooks.food) {
			event.registerSpriteSet(FoodModule.SMOKE.getOrCreate(), FoodSmokeParticle.Factory::new);
		}
		if (Hooks.gadget) {
			event.registerSpriteSet(GadgetModule.AIR_VORTEX.getOrCreate(), AirVortexParticle.Factory::new);
		}
	}
}
