package com.linyu.greeter;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** 星核：右键消耗一颗，回 2 心 + 5 秒生命恢复。 */
public class StardustCoreItem extends Item {
    public StardustCoreItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient()) {
            user.heal(4.0F);
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 0));
            stack.decrement(1);
        }
        return ActionResult.SUCCESS;
    }
}
