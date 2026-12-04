package com.linyu.greeter;

import com.linyu.greeter.command.BlossomCommands;
import com.linyu.greeter.entity.ModEntities;
import com.linyu.greeter.event.StardustDropHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GreeterMod implements ModInitializer {
    public static final String MOD_ID = "linyu-greeter";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final RegistryKey<Item> STARDUST_KEY =
            RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "stardust"));
    public static final RegistryKey<Item> WISP_EGG_KEY =
            RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "stardust_wisp_spawn_egg"));
    public static final RegistryKey<Item> STARDUST_CORE_KEY =
            RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "stardust_core"));

    public static final Item STARDUST = new Item(new Item.Settings().registryKey(STARDUST_KEY));
    public static final Item STARDUST_CORE =
            new StardustCoreItem(new Item.Settings().registryKey(STARDUST_CORE_KEY).maxCount(16).rarity(Rarity.RARE));

    public static final RegistryKey<ItemGroup> GROUP_KEY =
            RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.of(MOD_ID, "group"));

    @Override
    public void onInitialize() {
        ModEntities.register();

        Registry.register(Registries.ITEM, STARDUST_KEY, STARDUST);
        Registry.register(Registries.ITEM, STARDUST_CORE_KEY, STARDUST_CORE);

        Item wispEgg = new SpawnEggItem(new Item.Settings()
                .registryKey(WISP_EGG_KEY)
                .spawnEgg(ModEntities.WISP));
        Registry.register(Registries.ITEM, WISP_EGG_KEY, wispEgg);

        ItemGroup group = FabricItemGroup.builder()
                .displayName(Text.translatable("itemGroup.linyu-greeter.group"))
                .icon(() -> new ItemStack(STARDUST))
                .entries((ctx, entries) -> {
                    entries.add(STARDUST);
                    entries.add(STARDUST_CORE);
                    entries.add(wispEgg);
                })
                .build();
        Registry.register(Registries.ITEM_GROUP, GROUP_KEY, group);

        StardustDropHandler.register();
        BlossomCommands.register();

        LOGGER.info("[Starry Sprite] Stardust items, Wisp, and Blossom Realm registered.");
    }
}
