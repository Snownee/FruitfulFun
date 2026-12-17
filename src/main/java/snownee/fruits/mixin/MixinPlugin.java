package snownee.fruits.mixin;

import java.util.List;
import java.util.Set;

import org.jspecify.annotations.Nullable;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import net.fabricmc.loader.api.FabricLoader;

public class MixinPlugin implements IMixinConfigPlugin {
	private boolean supp;
	private boolean bz;
	private boolean jei;
	private boolean fd;

	private static boolean isLoaded(String modId) {
		return FabricLoader.getInstance().isModLoaded(modId);
	}

	@Override
	public void onLoad(String mixinPackage) {
		supp = isLoaded("supplementaries");
		bz = isLoaded("the_bumblezone");
		jei = isLoaded("jei");
		fd = isLoaded("farmersdelight");
	}

	@Override
	public @Nullable String getRefMapperConfig() {
		return null;
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		if (mixinClassName.startsWith("snownee.fruits.mixin.supp.")) {
			return supp;
		}
		if (mixinClassName.startsWith("snownee.fruits.mixin.bz.")) {
			return bz;
		}
		if (mixinClassName.startsWith("snownee.fruits.mixin.jei.")) {
			return jei;
		}
		if (mixinClassName.startsWith("snownee.fruits.mixin.fd.")) {
			return fd;
		}
		return true;
	}

	@Override
	public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {

	}

	@Override
	public @Nullable List<String> getMixins() {
		return null;
	}

	@Override
	public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

	}

	@Override
	public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

	}
}
