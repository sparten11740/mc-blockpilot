package dev.blockpilot.mixin;

//? if >=1.21.9 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
*///?}
//? if <26.2 {
import com.mojang.blaze3d.systems.TimerQuery;
//?}
import dev.blockpilot.game.perf.Perf;
import net.minecraft.client.Minecraft;
//? if <1.21 {
/*import net.minecraft.client.Options;
*///?} else if <1.21.9 {
import net.minecraft.client.gui.components.DebugScreenOverlay;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Times frames on the GPU while a capture runs, with the timer query behind the debug screen's GPU line: the frame
 * method sees that line as shown, and each query it reads once done goes to the capture (from 26.2, through
 * {@link TimerQueryMixin}). The screen stays as it was.
 */
@Mixin(Minecraft.class)
abstract class GpuTimeMixin {
    //? if <1.21 {
    /*@Redirect(method = "runTick", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Options;renderDebug:Z"))
    private boolean blockpilot$timeGpu(Options options) {
        return options.renderDebug || Perf.timesGpu();
    }
    *///?} else if <1.21.9 {
    @Redirect(method = "runTick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/components/DebugScreenOverlay;showDebugScreen()Z"))
    private boolean blockpilot$timeGpu(DebugScreenOverlay overlay) {
        return overlay.showDebugScreen() || Perf.timesGpu();
    }
    //?} else if <26.1 {
    /*@ModifyExpressionValue(method = "runTick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntryList;isCurrentlyEnabled"
            + "(Lnet/minecraft/resources/ResourceLocation;)Z"))
    private boolean blockpilot$timeGpu(boolean shown) {
        return shown || Perf.timesGpu();
    }
    *///?} else {
    /*@ModifyExpressionValue(method = "renderFrame", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntryList;isCurrentlyEnabled"))
    private boolean blockpilot$timeGpu(boolean shown) {
        return shown || Perf.timesGpu();
    }
    *///?}

    //? if <26.1 {
    @Redirect(method = "runTick", at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/systems/TimerQuery$FrameProfile;get()J"))
    private long blockpilot$gpuTime(TimerQuery.FrameProfile profile) {
        return Perf.gpuFrame(profile.get());
    }
    //?} else if <26.2 {
    /*@Redirect(method = "renderFrame", at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/systems/TimerQuery$FrameProfile;get()J"))
    private long blockpilot$gpuTime(TimerQuery.FrameProfile profile) {
        return Perf.gpuFrame(profile.get());
    }
    *///?}
}
