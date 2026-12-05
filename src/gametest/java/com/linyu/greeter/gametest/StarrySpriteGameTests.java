package com.linyu.greeter.gametest;

import com.linyu.greeter.GreeterMod;
import com.linyu.greeter.entity.ModEntities;
import com.linyu.greeter.entity.StardustWispEntity;
import com.linyu.greeter.teleport.BlossomTeleportService;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.test.TestContext;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.GameMode;

/**
 * Server-side integration tests for the runtime contracts most likely to regress.
 */
public class StarrySpriteGameTests {
    @GameTest(skyAccess = true)
    public void wispNaturalSpawnRequiresSafeGround(TestContext context) {
        context.setBlockState(1, 1, 1, Blocks.STONE);
        BlockPos spawnPos = context.getAbsolutePos(new BlockPos(1, 2, 1));

        context.assertTrue(
                SpawnRestriction.getLocation(ModEntities.WISP) == SpawnLocationTypes.ON_GROUND,
                Text.literal("Stardust Wisp must use an ON_GROUND natural spawn restriction.")
        );
        context.assertTrue(
                SpawnRestriction.canSpawn(
                        ModEntities.WISP,
                        context.getWorld(),
                        SpawnReason.NATURAL,
                        spawnPos,
                        Random.create(42L)
                ),
                Text.literal("A Wisp should be allowed above safe, dry, solid ground.")
        );

        context.setBlockState(1, 1, 1, Blocks.MAGMA_BLOCK);
        context.assertFalse(
                SpawnRestriction.canSpawn(
                        ModEntities.WISP,
                        context.getWorld(),
                        SpawnReason.NATURAL,
                        spawnPos,
                        Random.create(42L)
                ),
                Text.literal("A Wisp must not naturally spawn on magma.")
        );

        context.setBlockState(1, 1, 1, Blocks.STONE);
        context.setBlockState(1, 3, 1, Blocks.STONE);
        context.assertFalse(
                SpawnRestriction.canSpawn(
                        ModEntities.WISP,
                        context.getWorld(),
                        SpawnReason.NATURAL,
                        spawnPos,
                        Random.create(42L)
                ),
                Text.literal("A Wisp must not spawn without two clear blocks of headroom.")
        );

        context.complete();
    }


    @GameTest(skyAccess = true)
    public void wildWispBecomesPersistentOnlyAfterTaming(TestContext context) {
        context.setBlockState(4, 1, 4, Blocks.STONE);
        BlockPos spawnPos = context.getAbsolutePos(new BlockPos(4, 2, 4));
        StardustWispEntity wisp = ModEntities.WISP.spawn(
                context.getWorld(),
                spawnPos,
                SpawnReason.NATURAL
        );
        if (wisp == null) {
            context.throwGameTestException("The Wisp should spawn naturally above the test floor.");
            return;
        }

        context.assertFalse(
                wisp.isPersistent(),
                Text.literal("A newly spawned wild Wisp must remain naturally despawnable.")
        );

        PlayerEntity player = context.createMockPlayer(GameMode.SURVIVAL);
        player.setStackInHand(Hand.MAIN_HAND, new ItemStack(GreeterMod.STARDUST, 2));

        // Choose seeds using the entity's exact random implementation, then
        // reset before each real interaction. This tests both outcomes without
        // depending on luck or mock-player creative abilities.
        seedTamingOutcome(wisp, false);
        wisp.interactMob(player, Hand.MAIN_HAND);
        context.assertFalse(wisp.isTamed(), Text.literal("A rejected Stardust must not tame a Wisp."));
        context.assertFalse(wisp.isPersistent(), Text.literal("A rejected Stardust must not make a wild Wisp persistent."));
        context.assertTrue(player.getStackInHand(Hand.MAIN_HAND).getCount() == 1,
                Text.literal("The failed survival attempt should consume one Stardust."));

        seedTamingOutcome(wisp, true);
        wisp.interactMob(player, Hand.MAIN_HAND);

        context.assertTrue(
                wisp.isTamed(),
                Text.literal("A successful Stardust interaction must tame the Wisp.")
        );
        context.assertTrue(player.getStackInHand(Hand.MAIN_HAND).isEmpty(),
                Text.literal("The successful survival attempt should consume one Stardust."));
        context.assertTrue(
                wisp.isPersistent(),
                Text.literal("A successfully tamed Wisp must be persistent.")
        );
        context.complete();
    }

    private static void seedTamingOutcome(StardustWispEntity wisp, boolean success) {
        for (long seed = 0; seed < 100; seed++) {
            wisp.getRandom().setSeed(seed);
            if ((wisp.getRandom().nextInt(3) == 0) == success) {
                wisp.getRandom().setSeed(seed);
                return;
            }
        }
        throw new IllegalStateException("No seed for requested taming outcome");
    }

    @GameTest(skyAccess = true)
    public void portalLandingRejectsHazardsAndObstructions(TestContext context) {
        BlockPos feet = context.getAbsolutePos(new BlockPos(2, 2, 2));
        context.setBlockState(2, 1, 2, Blocks.STONE);

        context.assertTrue(
                BlossomTeleportService.isSafeLanding(context.getWorld(), feet),
                Text.literal("A clear two-block space above stone should be a safe landing.")
        );

        context.setBlockState(2, 1, 2, Blocks.MAGMA_BLOCK);
        context.assertFalse(
                BlossomTeleportService.isSafeLanding(context.getWorld(), feet),
                Text.literal("A landing above magma must be rejected.")
        );

        context.setBlockState(2, 1, 2, Blocks.STONE);
        context.setBlockState(2, 2, 2, Blocks.WATER);
        context.assertFalse(
                BlossomTeleportService.isSafeLanding(context.getWorld(), feet),
                Text.literal("A landing position containing fluid must be rejected.")
        );

        context.setBlockState(2, 2, 2, Blocks.AIR);
        context.setBlockState(2, 3, 2, Blocks.STONE);
        context.assertFalse(
                BlossomTeleportService.isSafeLanding(context.getWorld(), feet),
                Text.literal("A landing with obstructed headroom must be rejected.")
        );

        context.complete();
    }

    @GameTest
    public void moonpetalResourcesAreRegistered(TestContext context) {
        context.assertTrue(
                Registries.BLOCK.get(Identifier.of(GreeterMod.MOD_ID, "moonpetal_crystal_ore"))
                        == GreeterMod.MOONPETAL_CRYSTAL_ORE,
                Text.literal("Moonpetal Crystal Ore must be present in the block registry.")
        );
        context.assertTrue(
                Registries.ITEM.get(Identifier.of(GreeterMod.MOD_ID, "moonpetal_shard"))
                        == GreeterMod.MOONPETAL_SHARD,
                Text.literal("Moonpetal Shard must be present in the item registry.")
        );
        context.complete();
    }
}
