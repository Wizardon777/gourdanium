package com.gourdanium.client;

import com.gourdanium.Gourdanium;
import com.gourdanium.core.ChaosGearEffect;
import com.gourdanium.core.ElementType;
import com.gourdanium.item.ElementalAxeItem;
import com.gourdanium.item.ElementalHoeItem;
import com.gourdanium.item.ElementalPickaxeItem;
import com.gourdanium.item.ElementalShovelItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = Gourdanium.MOD_ID, value = Dist.CLIENT)
public class AreaMiningOutlineRenderer {

    private record TargetOutline(BlockPos pos, VoxelShape shape) {}

    @SubscribeEvent
    public static void onExtractBlockOutline(ExtractBlockOutlineRenderStateEvent event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || !player.isCrouching()) return;

        ItemStack held = player.getMainHandItem();
        ElementType el = getToolElement(held.getItem());
        if (el != ElementType.DEATH && el != ElementType.CHAOS) return;
        if (el == ElementType.CHAOS && !ChaosGearEffect.isToolEnabled(player, ChaosGearEffect.ToolEffect.AREA_MINING)) return;

        ClientLevel level = event.getLevel();
        BlockPos center = event.getBlockPos();
        Direction face = event.getHitResult().getDirection();
        CollisionContext ctx = event.getCollisionContext();

        List<TargetOutline> targets = new ArrayList<>(8);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    if (face.getAxis() == Direction.Axis.Y && dy != 0) continue;
                    if (face.getAxis() == Direction.Axis.X && dx != 0) continue;
                    if (face.getAxis() == Direction.Axis.Z && dz != 0) continue;

                    BlockPos target = center.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(target);
                    if (!state.isAir() && state.getDestroySpeed(level, target) >= 0 && held.isCorrectToolForDrops(state)) {
                        VoxelShape shape = state.getShape(level, target, ctx);
                        if (!shape.isEmpty()) {
                            targets.add(new TargetOutline(target, shape));
                        }
                    }
                }
            }
        }

        if (targets.isEmpty()) return;

        Vec3 camPos = event.getCamera().position();
        int argb = (el == ElementType.CHAOS) ? 0xD0D946EF : 0xD0A855F7;

        event.addCustomRenderer((renderState, bufferSource, poseStack, translucent, levelRenderState) -> {
            var consumer = bufferSource.getBuffer(RenderTypes.lines());
            for (TargetOutline t : targets) {
                ShapeRenderer.renderShape(
                        poseStack,
                        consumer,
                        t.shape(),
                        t.pos().getX() - camPos.x,
                        t.pos().getY() - camPos.y,
                        t.pos().getZ() - camPos.z,
                        argb,
                        2.5f
                );
            }
            return false;
        });
    }

    private static ElementType getToolElement(Item item) {
        if (item instanceof ElementalPickaxeItem p) return p.getElement();
        if (item instanceof ElementalAxeItem a) return a.getElement();
        if (item instanceof ElementalShovelItem s) return s.getElement();
        if (item instanceof ElementalHoeItem h) return h.getElement();
        return null;
    }
}
