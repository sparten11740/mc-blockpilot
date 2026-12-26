package dev.blockpilot.mixin;

import com.mojang.blaze3d.platform.FramerateLimitTracker;
import dev.blockpilot.game.input.Focus;
import dev.blockpilot.game.perf.Perf;
//? if <1.21.5 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.Util;
*///?} else {
import dev.blockpilot.game.common.ClientScreens;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** No idle frame-rate cap while an agent drives the game ({@link Focus#keepActive()}) or a perf capture runs. */
@Mixin(FramerateLimitTracker.class)
public abstract class FramerateLimitTrackerMixin {
    //? if <1.21.5 {
    /*// Before the game exposed the throttle reason, only its idle check read the time of the last input.
    @ModifyExpressionValue(method = "getFramerateLimit", at = @At(value = "FIELD",
        target = "Lcom/mojang/blaze3d/platform/FramerateLimitTracker;latestInputTime:J"))
    private long blockpilot$lastInput(long actual) {
        return Focus.keepActive() || Perf.active ? Util.getMillis() : actual;
    }
    *///?} else {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "getThrottleReason", at = @At("RETURN"), cancellable = true)
    private void blockpilot$driven(CallbackInfoReturnable<FramerateLimitTracker.FramerateThrottleReason> info) {
        FramerateLimitTracker.FramerateThrottleReason reason = info.getReturnValue();
        if ((Focus.keepActive() || Perf.active) && (reason == FramerateLimitTracker.FramerateThrottleReason.SHORT_AFK
            || reason == FramerateLimitTracker.FramerateThrottleReason.LONG_AFK)) {
            // The game checks for an idle player before a menu, so the menu's cap is left to answer.
            boolean menu = minecraft.level == null
                && (ClientScreens.current() != null || ClientScreens.overlay() != null);
            info.setReturnValue(menu ? FramerateLimitTracker.FramerateThrottleReason.OUT_OF_LEVEL_MENU
                : FramerateLimitTracker.FramerateThrottleReason.NONE);
        }
    }
    //?}
}
