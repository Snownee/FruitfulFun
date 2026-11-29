package snownee.fruits.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import snownee.fruits.FFBoats;
import snownee.fruits.bee.BeeModule;
import snownee.fruits.gadget.GadgetModule;

public class FFEntityTypeTags extends FabricTagsProvider.EntityTypeTagsProvider {
	public FFEntityTypeTags(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
		super(output, registriesFuture);
	}

	private ValueTagAppender<EntityType<?>> valueLookupBuilder(TagKey<EntityType<?>> tag) {
		return ValueTagAppender.of(getOrCreateRawBuilder(tag), BuiltInRegistries.ENTITY_TYPE);
	}

	@Override
	protected void addTags(HolderLookup.Provider provider) {
		getOrCreateRawBuilder(BeeModule.CANNOT_HAUNT)
				.addElement(BuiltInRegistries.ENTITY_TYPE.getKey(EntityTypes.ARMOR_STAND))
				.addOptionalElement(Identifier.parse("supplementaries:hat_stand"))
				.addOptionalElement(Identifier.parse("dummmmmmy:target_dummy"));
		valueLookupBuilder(GadgetModule.VAC_MOVABLE);
		valueLookupBuilder(EntityTypeTags.DISMOUNTS_UNDERWATER).add(EntityTypes.BEE);
		valueLookupBuilder(EntityTypeTags.CAN_EQUIP_SADDLE).add(EntityTypes.BEE);
		valueLookupBuilder(EntityTypeTags.FALL_DAMAGE_IMMUNE).addOptional(GadgetModule.SUMMONED_BEE.get());
		valueLookupBuilder(EntityTypeTags.BOAT).add(FFBoats.CITRUS_BOAT.get()).add(FFBoats.REDLOVE_BOAT.get());
	}
}
