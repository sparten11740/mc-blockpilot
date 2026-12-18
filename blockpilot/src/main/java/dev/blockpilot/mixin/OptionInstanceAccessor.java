package dev.blockpilot.mixin;

import net.minecraft.client.OptionInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** An option's value itself, which {@code set} clamps to what the running game accepts and loading doesn't. */
@Mixin(OptionInstance.class)
public interface OptionInstanceAccessor {
    @Accessor("value")
    void blockpilot$setValue(Object value);
}
