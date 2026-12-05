package com.linyu.greeter;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** 星核：受伤时右键恢复 2 心，并获得 5 秒生命恢复。 */
public class StardustCoreItem extends Item {
    public StardustCoreItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<net.minecraft.item.ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (user.getHealth() >= user.getMaxHealth()) {
            return TypedActionResult.pass(user.getStackInHand(hand));
        }

        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            user.heal(4.0F);
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 0));
            user.getItemCooldownManager().set(this, 20);

            if (!user.getAbilities().creativeMode) {
                stack.decrement(1);
            }
        }

        return TypedActionResult.success(user.getStackInHand(hand));
    }
}
