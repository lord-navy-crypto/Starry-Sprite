package com.linyu.greeter;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** A crafted, consumable aerial safety aid; no flight or void immunity. */
public final class DriftCharmItem extends Item {
    public DriftCharmItem(Settings settings) { super(settings); }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (user.hasStatusEffect(StatusEffects.SLOW_FALLING)) return ActionResult.PASS;
        if (!world.isClient()) {
            ItemStack stack = user.getStackInHand(hand);
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 240, 0));
            user.getItemCooldownManager().set(stack, 60);
            if (!user.getAbilities().creativeMode) stack.decrement(1);
        }
        return ActionResult.SUCCESS;
    }
}
