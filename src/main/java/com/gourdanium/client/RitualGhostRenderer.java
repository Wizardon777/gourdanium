package com.gourdanium.client;

import com.gourdanium.Gourdanium;
import com.gourdanium.block.ElementalPumpkinMaskBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = Gourdanium.MOD_ID, value = Dist.CLIENT)
public class RitualGhostRenderer {
    private static BlockPos altarCenter = null;
    private static List<BlockPos> ghostPositions = List.of();
    private static long expireTick = 0L;

    private static final VoxelShape GHOST_PUMPKIN_SHAPE = Shapes.or(
            Shapes.box(0.05, 0.0, 0.05, 0.95, 0.90, 0.95),
            Shapes.box(0.42, 0.90, 0.42, 0.58, 1.0, 0.58),
            Shapes.box(0.22, 0.52, 0.02, 0.40, 0.68, 0.06),
            Shapes.box(0.60, 0.52, 0.02, 0.78, 0.68, 0.06),
            Shapes.box(0.24, 0.22, 0.02, 0.76, 0.36, 0.06)
    );

    public static void showMissingGhosts(BlockPos center, List<BlockPos> missing, int durationTicks) {
        altarCenter = center.immutable();
        ghostPositions = new ArrayList<>(missing);
        ClientLevel level = Minecraft.getInstance().level;
        expireTick = (level != null ? level.getGameTime() : 0L) + durationTicks;
    }

    public static void clearGhosts() {
        altarCenter = null;
        ghostPositions = List.of();
        expireTick = 0L;
    }

    @SubscribeEvent
    public static void onExtractBlockOutline(ExtractBlockOutlineRenderStateEvent event) {
        if (ghostPositions.isEmpty() || altarCenter == null) return;
        ClientLevel level = event.getLevel();
        if (level.getGameTime() > expireTick || !(level.getBlockState(altarCenter).getBlock() instanceof ElementalPumpkinMaskBlock)) {
            clearGhosts();
            return;
        }
        List<BlockPos> remaining = new ArrayList<>();
        for (BlockPos gp : ghostPositions) {
            if (!(level.getBlockState(gp).getBlock() instanceof ElementalPumpkinMaskBlock)) {
                remaining.add(gp);
            }
        }
        if (remaining.isEmpty()) { clearGhosts(); return; }
        Vec3 camPos = event.getCamera().position();
        event.addCustomRenderer((renderState, bufferSource, poseStack, translucent, levelRenderState) -> {
            var consumer = bufferSource.getBuffer(RenderTypes.lines());
            for (BlockPos gp : remaining) {
                ShapeRenderer.renderShape(poseStack, consumer, GHOST_PUMPKIN_SHAPE,
                        gp.getX() - camPos.x, gp.getY() - camPos.y, gp.getZ() - camPos.z, 0xF0FF8C00, 2.5f);
            }
            return false;
        });
    }
}
