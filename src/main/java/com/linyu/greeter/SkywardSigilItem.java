package com.linyu.greeter;

import com.linyu.greeter.command.BlossomCommands;
import com.linyu.greeter.teleport.BlossomTeleportService;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import java.util.Set;

/** A reusable two-way key, never consumed on successful or failed travel. */
public final class SkywardSigilItem extends Item {
    public SkywardSigilItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<net.minecraft.item.ItemStack> use(World world, PlayerEntity user, Hand hand) {
        boolean entering = world.getRegistryKey().equals(BlossomCommands.BLOSSOM_REALM_KEY);
        boolean returning = world.getRegistryKey().equals(BlossomCommands.ASTRAL_ARCHIPELAGO_KEY);
        if (!entering && !returning) {
            if (!world.isClient) user.sendMessage(Text.translatable("message.linyu-greeter.skyward.invalid"), true);
            return TypedActionResult.pass(user.getStackInHand(hand));
        }
        if (world.isClient) return TypedActionResult.success(user.getStackInHand(hand));
        if (!(world instanceof ServerWorld source) || !(user instanceof ServerPlayerEntity player)) return TypedActionResult.pass(user.getStackInHand(hand));
        ServerWorld destination = source.getServer().getWorld(entering
                ? BlossomCommands.ASTRAL_ARCHIPELAGO_KEY : BlossomCommands.BLOSSOM_REALM_KEY);
        BlockPos landing = destination == null ? null : BlossomTeleportService.findSafeLanding(destination, BlockPos.ORIGIN);
        if (landing == null || !BlossomTeleportService.teleport(player, destination, landing)) {
            player.sendMessage(Text.translatable("commands.linyu-greeter.blossom.failed"), true);
            return TypedActionResult.fail(user.getStackInHand(hand));
        }
        user.getItemCooldownManager().set(this, 40);
        player.sendMessage(Text.translatable(entering ? "message.linyu-greeter.skyward.enter" :
                "message.linyu-greeter.skyward.return"), true);
        return TypedActionResult.success(user.getStackInHand(hand));
    }
}
