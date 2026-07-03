package com.example.genderswap.item;

import com.example.genderswap.GenderSwapMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.util.Rarity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

public final class ModItems {
	public static final Item TRANSFORMATION_SERUM = registerItem("transformation_serum",
			settings -> new TransformationSerumItem(settings.maxCount(16).rarity(Rarity.EPIC)));

	private ModItems() {
	}

	private static Item registerItem(String name, java.util.function.Function<Item.Settings, Item> factory) {
		RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, GenderSwapMod.id(name));
		Item item = factory.apply(new Item.Settings().registryKey(key));
		return Registry.register(Registries.ITEM, key, item);
	}

	public static void register() {
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS)
				.register(entries -> entries.add(TRANSFORMATION_SERUM));
	}
}
