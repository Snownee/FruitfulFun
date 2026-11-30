package snownee.fruits.compat.rei;

import dev.architectury.event.EventResult;
import me.shedaniel.rei.api.client.entry.filtering.base.BasicFilteringRule;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.entry.type.VanillaEntryTypes;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.plugin.common.displays.DefaultInformationDisplay;
import net.minecraft.world.item.ItemStack;
import snownee.fruits.FFCommonConfig;
import snownee.fruits.Hooks;
import snownee.fruits.bee.BeeModule;
import snownee.fruits.compat.lychee.LycheeCompatClient;
import snownee.fruits.gadget.GadgetModule;

public class FFREICompat implements REIClientPlugin {
	@Override
	public void registerCategories(CategoryRegistry registry) {
		if (Hooks.gadget) {
			registry.addWorkstations(
					CategoryIdentifier.of("minecraft", "plugins/brewing"),
					EntryStacks.of(GadgetModule.BREWER.get()));
		}
	}

	@Override
	public void registerDisplays(DisplayRegistry registry) {
		if (Hooks.bee && !FFCommonConfig.isMutagenRecipeEnabled()) {
			CategoryIdentifier<Display> categoryIdentifier = CategoryIdentifier.of("minecraft", "plugins/brewing");
			registry.registerVisibilityPredicate((category, display) -> {
				if (category.getCategoryIdentifier().equals(categoryIdentifier) && display.getOutputEntries().stream()
						.flatMap(EntryIngredient::stream)
						.anyMatch($ -> {
							if ($.getType() != VanillaEntryTypes.ITEM) {
								return false;
							}
							ItemStack output = $.castValue();
							return output.getItem() == BeeModule.MUTAGEN.get();
						})) {
					return EventResult.interruptFalse();
				}
				return EventResult.pass();
			});
		}

		LycheeCompatClient.addInformation((items, component) -> {
			registry.add(DefaultInformationDisplay.createFromEntries(EntryIngredients.ofItemStacks(items), items.getFirst().getHoverName())
					.line(component));
		});
	}

	@SuppressWarnings("UnstableApiUsage")
	@Override
	public void registerBasicEntryFiltering(BasicFilteringRule<?> rule) {
		if (Hooks.gadget) {
			rule.hide(EntryStacks.of(GadgetModule.VAC_GUN.get()));
			rule.hide(EntryStacks.of(GadgetModule.VAC_GUN_CASING.get()));
		}
	}
}
