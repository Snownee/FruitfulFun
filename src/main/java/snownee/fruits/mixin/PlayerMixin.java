package snownee.fruits.mixin;

import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.google.common.collect.Maps;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetCameraPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import snownee.fruits.FFCommonConfig;
import snownee.fruits.bee.BeeModule;
import snownee.fruits.bee.HauntingManager;
import snownee.fruits.bee.genetics.Allele;
import snownee.fruits.bee.genetics.GeneNameRecord;
import snownee.fruits.bee.network.SHauntPacket;
import snownee.fruits.bee.network.SSyncPlayerPacket;
import snownee.fruits.duck.FFLivingEntity;
import snownee.fruits.duck.FFPlayer;

@Mixin(Player.class)
public abstract class PlayerMixin implements FFPlayer {
	@Shadow
	public abstract Component getName();

	@Shadow
	protected abstract void removeEntitiesOnShoulder();

	@Unique
	private Map<String, GeneName> geneNames = Map.of();
	@Unique
	private @Nullable HauntingManager hauntingManager;

	@Inject(method = "addAdditionalSaveData", at = @At("HEAD"))
	private void addAdditionalSaveData(ValueOutput output, CallbackInfo ci) {
		if (!geneNames.isEmpty()) {
			List<GeneNameRecord> records = geneNames.entrySet().stream().map(entry -> new GeneNameRecord(
					entry.getKey(),
					entry.getValue().name(),
					entry.getValue().desc())).toList();
			output.store("FruitfulFun:GeneNames", GeneNameRecord.LIST_CODEC, records);
			output.putString("FruitfulFun:GeneticsDifficulty", FFCommonConfig.geneticsDifficulty.name());
		}
		if (hauntingManager != null && hauntingManager.storedBee != null) {
			output.store("FruitfulFun:StoredBee", CompoundTag.CODEC, hauntingManager.storedBee);
		}
	}

	@Inject(method = "readAdditionalSaveData", at = @At("HEAD"))
	private void readAdditionalSaveData(ValueInput input, CallbackInfo ci) {
		if (input.contains("FruitfulFun:GeneNames")) {
			List<GeneNameRecord> records = input.read("FruitfulFun:GeneNames", GeneNameRecord.LIST_CODEC).orElse(List.of());
			for (GeneNameRecord record : records) {
				fruits$setGeneName(record.code(), new GeneName(record.name(), record.desc()));
			}
		}
		if (FFCommonConfig.geneticsDifficulty == FFCommonConfig.GeneticsDifficulty.Easy) {
			FFCommonConfig.GeneticsDifficulty difficulty = null;
			if (input.contains("FruitfulFun:GeneticsDifficulty")) {
				try {
					difficulty = FFCommonConfig.GeneticsDifficulty.valueOf(input.getStringOr("FruitfulFun:GeneticsDifficulty", ""));
				} catch (Throwable ignored) {
				}
			}
			if (difficulty != FFCommonConfig.geneticsDifficulty) {
				for (Allele allele : Allele.sortedByCode()) {
					String code = allele.codename;
					GeneName geneName = geneNames.get(code);
					if (geneName != null && geneName.name().equals(code)) {
						fruits$setGeneName(code, new GeneName(allele.name, ""));
					}
				}
			}
		}
		if (input.contains("FruitfulFun:StoredBee")) {
			hauntingManager = new HauntingManager(null);
			hauntingManager.storedBee = input.read("FruitfulFun:StoredBee", CompoundTag.CODEC).orElse(null);
		}
	}

	@Override
	public String fruits$getGeneName(String code) {
		if (geneNames.containsKey(code)) {
			return geneNames.get(code).name();
		}
		return code;
	}

	@Override
	public String fruits$getGeneDesc(String code) {
		if (geneNames.containsKey(code)) {
			return geneNames.get(code).desc();
		}
		return "";
	}

	@Override
	public void fruits$setGeneName(String code, GeneName name) {
		if (geneNames.isEmpty()) {
			geneNames = Maps.newHashMapWithExpectedSize(Allele.values().size());
		}
		geneNames.put(code, name);
	}

	@Override
	public Map<String, GeneName> fruits$getGeneNames() {
		return geneNames;
	}

	@Override
	public void fruits$setGeneNames(Map<String, GeneName> geneNames) {
		if (geneNames.isEmpty()) {
			this.geneNames = Map.of();
		} else {
			this.geneNames = Maps.newHashMapWithExpectedSize(geneNames.size());
			this.geneNames.putAll(geneNames);
		}
	}

	@Override
	public void fruits$maybeInitGenes() {
		boolean changed = false;
		for (Allele allele : Allele.sortedByCode()) {
			String code = allele.codename;
			if (!geneNames.containsKey(code)) {
				if (FFCommonConfig.geneticsDifficulty == FFCommonConfig.GeneticsDifficulty.Easy) {
					fruits$setGeneName(code, new GeneName(allele.name, ""));
				} else {
					fruits$setGeneName(code, new GeneName(code, ""));
				}
				changed = true;
			}
		}
		if (changed) {
			SSyncPlayerPacket.send((ServerPlayer) (Object) this);
		}
	}

	@Override
	public void fruits$setHauntingTarget(Entity target) {
//		FruitfulFun.LOGGER.info("Player {} haunting target set to {}", this.getName(), target.getName());
		Player player = (Player) (Object) this;
		Entity former = fruits$hauntingTarget();
		if (former == null) {
			former = player;
		}
		if (target == former) {
			return;
		}
		// you can't haunt a player who is already haunted
		if (target instanceof FFLivingEntity entity && entity.fruits$getHauntedBy() != null) {
			return;
		}
		if (former instanceof FFLivingEntity formerEntity) {
			formerEntity.fruits$setHauntedBy(null);
		}
//		Hooks.debugInChat(player, "Haunting target set to %s".formatted(target.getName().getString()));
		if (target == player) {
			// haunting interrupted
			if (hauntingManager != null && player instanceof ServerPlayer serverPlayer) {
				HauntingManager localManager = hauntingManager;
				hauntingManager = null;
				localManager.getExorcised(serverPlayer);
			}
		} else {
			// you can't haunt a player who is haunting
			if (!player.level().isClientSide() && ((FFLivingEntity) player).fruits$getHauntedBy() instanceof FFPlayer ffPlayer) {
				ffPlayer.fruits$setHauntingTarget(target);
			}
		}
		hauntingManager = target == player ? null : new HauntingManager(target);
		if (player instanceof ServerPlayer serverPlayer) {
			if (!serverPlayer.isChangingDimension()) {
				SHauntPacket.send(serverPlayer);
			}
			removeEntitiesOnShoulder();
			player.level().playSound(null, player, BeeModule.START_HAUNTING.get(), player.getSoundSource(), 1, 1);
			player.setXRot(0);
			player.setYRot(0);
			serverPlayer.setCamera(target);
//			Hooks.debugInChat(player, target.toString());
			if (target instanceof FFLivingEntity entity) {
				entity.fruits$setHauntedBy(target == player ? null : player.getUUID());
			}
		}
	}

	@Override
	@Nullable
	public Entity fruits$hauntingTarget() {
		return hauntingManager == null ? null : hauntingManager.target;
	}

	@Override
	@Nullable
	public HauntingManager fruits$hauntingManager() {
		return hauntingManager;
	}

	@Override
	public void fruits$clearHaunting() {
		hauntingManager = null;
	}

	@Override
	public boolean fruits$isHaunting() {
		return fruits$hauntingTarget() != null;
	}

	@Override
	public void fruits$ensureCamera() {
		if ((Object) this instanceof ServerPlayer player) {
			SHauntPacket.send(player);
			Entity target = fruits$hauntingTarget();
			if (target == null) {
				target = player;
				hauntingManager = null;
			}
			player.connection.send(new ClientboundSetCameraPacket(target));
			player.connection.resetPosition();
		}
	}
}
