package io.github.fix448.trapsmp.items;

import io.github.fix448.trapsmp.Main;
import io.github.fix448.trapsmp.items.settings.GeneralItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class ItemManager {

    public static final Item HEARTS_ITEM = register("hearts_item", GeneralItem::new, new Item.Properties());
    public static final Item SOUL_GEM_ITEM = register("soul_gem_item", SoulGemItem::new, new Item.Properties());

    public static <T extends Item> T register(String name, Function<Item.Properties, T> itemFactory, Item.Properties settings) {
        // Create the item key.
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Main.MOD_ID, name));

        // Create the item instance.
        T item = itemFactory.apply(settings.setId(itemKey));

        // Register the item.
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);

        return item;
    }
    @SuppressWarnings("unused")
    public static void init() {}
}
