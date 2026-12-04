package com.linyu.greeter.event;

import com.linyu.greeter.GreeterMod;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;

/**
 * Adds the mod's bonus drop through Fabric's block-break event.
 * This keeps vanilla loot tables intact and is safer alongside other mods.
 */
public final class StardustDropHandler {
    private static final float STARDUST_CHANCE = 1.0F / 8.0F;

    private StardustDropHandler() {
    }

    public static void register() {
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (player.isCreative() || player.isSpectator()) {
                return;
            }

            if (!state.isOf(Blocks.STONE) && !state.isOf(Blocks.DEEPSLATE)) {
                return;
            }

            if (player.getRandom().nextFloat() < STARDUST_CHANCE) {
                Block.dropStack(world, pos, new ItemStack(GreeterMod.STARDUST));
            }
        });
    }
}
