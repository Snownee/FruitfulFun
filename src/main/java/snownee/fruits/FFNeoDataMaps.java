package snownee.fruits;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

public final class FFNeoDataMaps {
	private static final Compostable APPLE_COMPOSTABLE = new Compostable(0.5F, true);

	private FFNeoDataMaps() {
	}

	public static void init() {
		// NeoForge's built-in data map pack has higher priority than mod packs, so re-apply apple's override after load.
		NeoForge.EVENT_BUS.addListener((DataMapsUpdatedEvent event) -> event.ifRegistry(Registries.ITEM, registry ->
				registry.getDataMap(NeoForgeDataMaps.COMPOSTABLES)
						.put(registry.getResourceKey(Items.APPLE).orElseThrow(), APPLE_COMPOSTABLE)));
	}
}
