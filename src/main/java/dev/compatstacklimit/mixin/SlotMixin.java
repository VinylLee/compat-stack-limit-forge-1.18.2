package dev.compatstacklimit.mixin;

import dev.compatstacklimit.core.StackLimitPolicy;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lifts the normal Slot ceiling used by vanilla menus and by mod menus that use
 * the standard Slot implementation.
 *
 * A mod Slot subclass that overrides getMaxStackSize() keeps its own method and
 * therefore keeps its own restriction.
 */
@Mixin(Slot.class)
public abstract class SlotMixin {

    @Inject(
            method = "getMaxStackSize()I",
            at = @At("RETURN"),
            cancellable = true,
            require = 1
    )
    private void compatstacklimit$adjustDefaultSlotLimit(CallbackInfoReturnable<Integer> cir) {
        final int original = cir.getReturnValue();
        final int adjusted = StackLimitPolicy.adjustDefaultSlotLimit(original);

        if (adjusted != original) {
            cir.setReturnValue(adjusted);
        }
    }
}
