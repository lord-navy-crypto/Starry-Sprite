package com.linyu.greeter;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public final class ModBlocks {
    public static final RegistryKey<Block> BUSH_KEY =
            RegistryKey.of(RegistryKeys.BLOCK, Identifier.of(GreeterMod.MOD_ID, "stardust_bush"));
    public static final RegistryKey<Item> BUSH_ITEM_KEY =
            RegistryKey.of(RegistryKeys.ITEM, Identifier.of(GreeterMod.MOD_ID, "stardust_bush"));

    public static final Block STARDUST_BUSH = new StardustBushBlock(AbstractBlock.Settings.create()
            .registryKey(BUSH_KEY)
            .mapColor(MapColor.CYAN)
            .breakInstantly()
            .noCollision()
            .nonOpaque()
            .sounds(BlockSoundGroup.GRASS)
            .ticksRandomly());

    public static Item BUSH_ITEM;

    public static void register() {
        Registry.register(Registries.BLOCK, BUSH_KEY, STARDUST_BUSH);
        BUSH_ITEM = Registry.register(Registries.ITEM, BUSH_ITEM_KEY,
                new BlockItem(STARDUST_BUSH, new Item.Settings().registryKey(BUSH_ITEM_KEY)));
    }

    private ModBlocks() {
    }
}
