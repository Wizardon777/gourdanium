package com.gourdanium.item;

import com.gourdanium.Gourdanium;
import com.mojang.datafixers.util.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.Optional;

public class SanctumCompassItem extends Item {
    public static final ResourceKey<Structure> SANCTUM_KEY =
            ResourceKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "gourdian_sanctum"));

    public SanctumCompassItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.PASS;
        }
        player.getCooldowns().addCooldown(stack, 40);

        Optional<Holder.Reference<Structure>> holderOpt = serverLevel.registryAccess()
                .lookupOrThrow(Registries.STRUCTURE)
                .get(SANCTUM_KEY);

        if (holderOpt.isPresent()) {
            Pair<BlockPos, Holder<Structure>> found = serverLevel.getChunkSource()
                    .getGenerator()
                    .findNearestMapStructure(serverLevel, HolderSet.direct(holderOpt.get()), player.blockPosition(), 150, false);

            if (found != null) {
                BlockPos target = found.getFirst();
                stack.set(DataComponents.LODESTONE_TRACKER,
                        new LodestoneTracker(Optional.of(GlobalPos.of(serverLevel.dimension(), target)), false));
                int dist = (int) Math.hypot(target.getX() - player.getX(), target.getZ() - player.getZ());
                serverLevel.playSound(null, player.blockPosition(), SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.PLAYERS, 1.0F, 1.0F);
                player.sendOverlayMessage(Component.literal("Sanctum locked at X: " + target.getX() + ", Z: " + target.getZ() + " (" + dist + " blocks away)")
                        .withStyle(ChatFormatting.GOLD));
                return InteractionResult.SUCCESS;
            }
        }

        player.sendOverlayMessage(Component.literal("No Gourdian Sanctum detected in this dimension.")
                .withStyle(ChatFormatting.RED));
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(DataComponents.LODESTONE_TRACKER) || super.isFoil(stack);
    }
}
