package dev.blockpilot.mixin;

import dev.blockpilot.platform.ClientPlatform;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Reports a server chunk that became full from a proto chunk, which is one that was generated; a chunk loaded full from
 * its save is built another way. Every loader takes it from here up to 1.21.1, as Fabric API for 1.20.1 and 1.21 has no
 * event for it.
 */
@Mixin(LevelChunk.class)
public abstract class NewChunkMixin {
    @Inject(method = "<init>(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/ProtoChunk;"
        + "Lnet/minecraft/world/level/chunk/LevelChunk$PostLoadProcessor;)V", at = @At("RETURN"))
    private void blockpilot$generated(ServerLevel level, ProtoChunk chunk, LevelChunk.PostLoadProcessor postLoad,
        CallbackInfo info) {
        ClientPlatform.hooks().onServerChunkGenerated();
    }
}
