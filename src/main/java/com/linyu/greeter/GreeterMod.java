package com.linyu.greeter;

import com.linyu.greeter.block.BlossomPortalStoneBlock;
import com.linyu.greeter.command.BlossomCommands;
import com.linyu.greeter.entity.ModEntities;
import com.linyu.greeter.event.StardustDropHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.Block;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.item.BlockItem;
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
    public static final RegistryKey<Block> BLOSSOM_PORTAL_BLOCK_KEY =
            RegistryKey.of(RegistryKeys.BLOCK, Identifier.of(MOD_ID, "blossom_portal_stone"));
    public static final RegistryKey<Item> BLOSSOM_PORTAL_ITEM_KEY =
            RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "blossom_portal_stone"));
    public static final RegistryKey<Block> MOONPETAL_ORE_KEY =
            RegistryKey.of(RegistryKeys.BLOCK, Identifier.of(MOD_ID, "moonpetal_crystal_ore"));
    public static final RegistryKey<Item> MOONPETAL_ORE_ITEM_KEY =
            RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "moonpetal_crystal_ore"));
    public static final RegistryKey<Item> MOONPETAL_SHARD_KEY =
            RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "moonpetal_shard"));

    public static final Item STARDUST = new Item(new Item.Settings().registryKey(STARDUST_KEY));
    public static final Item STARDUST_CORE =
            new StardustCoreItem(new Item.Settings().registryKey(STARDUST_CORE_KEY).maxCount(16).rarity(Rarity.RARE));
    public static final Block BLOSSOM_PORTAL_BLOCK = new BlossomPortalStoneBlock(
            net.minecraft.block.AbstractBlock.Settings.create()
                    .registryKey(BLOSSOM_PORTAL_BLOCK_KEY)
                    .strength(0.5F)
                    .nonOpaque()
                    .luminance(state -> 9)
    );
    public static final Item BLOSSOM_PORTAL_ITEM =
            new BlockItem(BLOSSOM_PORTAL_BLOCK, new Item.Settings().registryKey(BLOSSOM_PORTAL_ITEM_KEY));
    public static final Block MOONPETAL_CRYSTAL_ORE = new Block(
            net.minecraft.block.AbstractBlock.Settings.create()
                    .registryKey(MOONPETAL_ORE_KEY)
                    .strength(3.0F, 3.0F)
                    .requiresTool()
                    .sounds(BlockSoundGroup.AMETHYST_BLOCK)
    );
    public static final Item MOONPETAL_CRYSTAL_ORE_ITEM =
            new BlockItem(MOONPETAL_CRYSTAL_ORE, new Item.Settings().registryKey(MOONPETAL_ORE_ITEM_KEY));
    public static final Item MOONPETAL_SHARD =
            new Item(new Item.Settings().registryKey(MOONPETAL_SHARD_KEY));

    public static final RegistryKey<Block> WINDGLASS_ORE_KEY = RegistryKey.of(RegistryKeys.BLOCK, Identifier.of(MOD_ID, "windglass_ore"));
    public static final RegistryKey<Item> WINDGLASS_ORE_ITEM_KEY = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "windglass_ore"));
    public static final RegistryKey<Item> WINDGLASS_SHARD_KEY = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "windglass_shard"));
    public static final RegistryKey<Item> SKYWARD_SIGIL_KEY = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "skyward_sigil"));
    public static final RegistryKey<Item> DRIFT_CHARM_KEY = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "drift_charm"));
    public static final Block WINDGLASS_ORE = new Block(net.minecraft.block.AbstractBlock.Settings.create()
            .registryKey(WINDGLASS_ORE_KEY).strength(3.0F, 3.0F).requiresTool().luminance(state -> 4)
            .sounds(BlockSoundGroup.AMETHYST_BLOCK));
    public static final Item WINDGLASS_ORE_ITEM = new BlockItem(WINDGLASS_ORE, new Item.Settings().registryKey(WINDGLASS_ORE_ITEM_KEY));
    public static final Item WINDGLASS_SHARD = new Item(new Item.Settings().registryKey(WINDGLASS_SHARD_KEY));
    public static final Item SKYWARD_SIGIL = new SkywardSigilItem(new Item.Settings().registryKey(SKYWARD_SIGIL_KEY).maxCount(1).rarity(Rarity.RARE));
    public static final Item DRIFT_CHARM = new DriftCharmItem(new Item.Settings().registryKey(DRIFT_CHARM_KEY).maxCount(16));

    public static final RegistryKey<ItemGroup> GROUP_KEY =
            RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.of(MOD_ID, "group"));

    @Override
    public void onInitialize() {
        ModEntities.register();

        Registry.register(Registries.ITEM, STARDUST_KEY, STARDUST);
        Registry.register(Registries.ITEM, STARDUST_CORE_KEY, STARDUST_CORE);
        Registry.register(Registries.BLOCK, BLOSSOM_PORTAL_BLOCK_KEY, BLOSSOM_PORTAL_BLOCK);
        Registry.register(Registries.ITEM, BLOSSOM_PORTAL_ITEM_KEY, BLOSSOM_PORTAL_ITEM);
        Registry.register(Registries.BLOCK, MOONPETAL_ORE_KEY, MOONPETAL_CRYSTAL_ORE);
        Registry.register(Registries.ITEM, MOONPETAL_ORE_ITEM_KEY, MOONPETAL_CRYSTAL_ORE_ITEM);
        Registry.register(Registries.ITEM, MOONPETAL_SHARD_KEY, MOONPETAL_SHARD);

        Registry.register(Registries.BLOCK, WINDGLASS_ORE_KEY, WINDGLASS_ORE);
        Registry.register(Registries.ITEM, WINDGLASS_ORE_ITEM_KEY, WINDGLASS_ORE_ITEM);
        Registry.register(Registries.ITEM, WINDGLASS_SHARD_KEY, WINDGLASS_SHARD);
        Registry.register(Registries.ITEM, SKYWARD_SIGIL_KEY, SKYWARD_SIGIL);
        Registry.register(Registries.ITEM, DRIFT_CHARM_KEY, DRIFT_CHARM);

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
                    entries.add(BLOSSOM_PORTAL_ITEM);
                    entries.add(MOONPETAL_CRYSTAL_ORE_ITEM);
                    entries.add(MOONPETAL_SHARD);
                    entries.add(WINDGLASS_ORE_ITEM);
                    entries.add(WINDGLASS_SHARD);
                    entries.add(SKYWARD_SIGIL);
                    entries.add(DRIFT_CHARM);
                })
                .build();
        Registry.register(Registries.ITEM_GROUP, GROUP_KEY, group);

        StardustDropHandler.register();
        BlossomCommands.register();

        LOGGER.info("[Starry Sprite] Stardust items, Wisp, Blossom Portal Stone, Moonpetal Crystal Ore, and Blossom Realm registered.");
    }
}
