package dev.blockpilot.mixin;

import com.mojang.blaze3d.systems.TimerQuery;
//? if >=26.2 {
/*import dev.blockpilot.game.perf.Perf;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
*///?}
import org.spongepowered.asm.mixin.Mixin;
//? if >=26.2 {
/*import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

/**
 * From 26.2, passes each query's GPU time to the capture as the query stores it: the frame method reads the average
 * of the last three on every frame instead.
 */
@Mixin(TimerQuery.class)
abstract class TimerQueryMixin {
    //? if >=26.2 {
    /*@Shadow @Final private long[] results;
    @Shadow private int currentRotationIndex;

    @Inject(method = "getStatus", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD,
        target = "Lcom/mojang/blaze3d/systems/TimerQuery;status:Lcom/mojang/blaze3d/systems/TimerQuery$Status;"))
    private void blockpilot$gpuTime(CallbackInfoReturnable<TimerQuery.Status> info) {
        Perf.gpuFrame(results[currentRotationIndex]);
    }
    *///?}
}
