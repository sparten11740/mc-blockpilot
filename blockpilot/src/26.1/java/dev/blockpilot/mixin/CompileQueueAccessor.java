package dev.blockpilot.mixin;

import java.util.List;
import net.minecraft.client.renderer.chunk.CompileTaskDynamicQueue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CompileTaskDynamicQueue.class)
public interface CompileQueueAccessor {
    @Accessor("tasks")
    List<?> blockpilot$tasks();
}
