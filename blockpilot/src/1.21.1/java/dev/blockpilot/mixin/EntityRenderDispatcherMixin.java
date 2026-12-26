package dev.blockpilot.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.blockpilot.game.common.Ids;
import dev.blockpilot.game.perf.Perf;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Times entity renderers (CPU side) per entity type during a performance capture. */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    //? if >=1.21.2 {
    /*private static final String RENDER = "render(Lnet/minecraft/world/entity/Entity;DDDF"
        + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";
    *///?} else {
    private static final String RENDER = "render";
    //?}

    @Inject(method = RENDER, at = @At("HEAD"))
    private void blockpilot$start(CallbackInfo info) {
        if (Perf.active) {
            Perf.entityRenderStart();
        }
    }

    @Inject(method = RENDER, at = @At("RETURN"))
    private void blockpilot$end(Entity entity, double x, double y, double z,
        //? if <1.21.2 {
        float rotationYaw,
        //?}
        float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo info) {
        if (Perf.active) {
            Perf.entityRenderEnd(Ids.of(entity));
        }
    }
}
