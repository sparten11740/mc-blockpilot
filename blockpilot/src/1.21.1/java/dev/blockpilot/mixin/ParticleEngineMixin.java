package dev.blockpilot.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.VertexConsumer;
//? if >=1.21.4 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
*///?}
import dev.blockpilot.game.common.Ids;
import dev.blockpilot.game.observe.Observations;
import dev.blockpilot.game.perf.ParticleSources;
import dev.blockpilot.game.perf.ParticleTag;
import dev.blockpilot.game.perf.Perf;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Counts particles by type as the client creates them (the path level particles and mods' spawns take), tags each
 * with its type, and during a performance capture times their ticks and renders per type and traces a sample to the
 * code that spawned them.
 */
@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Inject(method = "createParticle", at = @At("RETURN"))
    private void blockpilot$created(ParticleOptions options, double x, double y, double z, double xSpeed,
        double ySpeed, double zSpeed, CallbackInfoReturnable<Particle> info) {
        if (info.getReturnValue() != null) {
            Observations.particle(options.getType());
            String type = Ids.of(BuiltInRegistries.PARTICLE_TYPE.getKey(options.getType()));
            ((ParticleTag) info.getReturnValue()).blockpilot$type(type);
            if (Perf.active) {
                ParticleSources.created(type);
            }
        }
    }

    @Inject(method = "tickParticle", at = @At("HEAD"))
    private void blockpilot$tickStart(Particle particle, CallbackInfo info) {
        if (Perf.active) {
            Perf.particleTickStart();
        }
    }

    @Inject(method = "tickParticle", at = @At("RETURN"))
    private void blockpilot$tickEnd(Particle particle, CallbackInfo info) {
        if (Perf.active) {
            Perf.particleTickEnd(ParticleTag.of(particle));
        }
    }

    /**
     * Only the call site knows which particle renders, so the call is wrapped (which composes with other mods). The
     * loop is in vanilla's render and in the overload NeoForge, or on 1.20.1 Forge, adds; each loader has the call in
     * one of them. From 1.21.4 NeoForge adds frustum overloads of the two render helpers instead.
     */
    @WrapOperation(method = {
        //? if >=1.21.4 {
        /*"renderParticleType*"},
        *///?} else if >=1.21 {
        "render(Lnet/minecraft/client/renderer/LightTexture;Lnet/minecraft/client/Camera;F)V",
        "render(Lnet/minecraft/client/renderer/LightTexture;Lnet/minecraft/client/Camera;F"
            + "Lnet/minecraft/client/renderer/culling/Frustum;Ljava/util/function/Predicate;)V"},
        //?} else {
        /*"render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;"
            + "Lnet/minecraft/client/renderer/LightTexture;Lnet/minecraft/client/Camera;F)V",
        "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;"
            + "Lnet/minecraft/client/renderer/LightTexture;Lnet/minecraft/client/Camera;F"
            + "Lnet/minecraft/client/renderer/culling/Frustum;)V"},
        *///?}
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/Particle;"
            + "render(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/client/Camera;F)V"))
    //? if >=1.21.4 {
    /*private static void blockpilot$render(Particle particle, VertexConsumer consumer, Camera camera, float partialTick,
    *///?} else {
    private void blockpilot$render(Particle particle, VertexConsumer consumer, Camera camera, float partialTick,
    //?}
        Operation<Void> original) {
        if (!Perf.active) {
            original.call(particle, consumer, camera, partialTick);
            return;
        }
        long start = System.nanoTime();
        original.call(particle, consumer, camera, partialTick);
        Perf.particleRendered(ParticleTag.of(particle), System.nanoTime() - start);
    }

    //? if >=1.21.4 {
    /*// Custom particles use a separate loop from the standard render types.
    @WrapOperation(method = "renderCustomParticles*", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/particle/Particle;renderCustom(Lcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/Camera;F)V"))
    private static void blockpilot$custom(Particle particle, PoseStack pose, MultiBufferSource buffers, Camera camera,
        float partialTick, Operation<Void> original) {
        long start = Perf.active ? System.nanoTime() : 0;
        original.call(particle, pose, buffers, camera, partialTick);
        if (start != 0) {
            Perf.particleRendered(ParticleTag.of(particle), System.nanoTime() - start);
        }
    }
    *///?}
}
