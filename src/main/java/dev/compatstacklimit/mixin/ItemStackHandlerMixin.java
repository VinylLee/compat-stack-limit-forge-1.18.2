package dev.compatstacklimit.mixin;

import dev.compatstacklimit.core.StackLimitPolicy;
import net.minecraftforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Forge's ItemStackHandler is widely used by modded inventories.
 * Its base implementation reports a slot limit of 64. We lift only that base
 * value; subclasses that override getSlotLimit(int) keep their own behavior.
 *
 * Forge classes are not Mojang-obfuscated targets, so this mixin is remap=false.
 */
@Mixin(value = ItemStackHandler.class, remap = false)
public abstract class ItemStackHandlerMixin {

    @Inject(
            method = "getSlotLimit(I)I",
            at = @At("RETURN"),
            cancellable = true,
            require = 1,
            remap = false
    )
    private void compatstacklimit$adjustForgeSlotLimit(
            int slot,
            CallbackInfoReturnable<Integer> cir
    ) {
        final int original = cir.getReturnValue();
        final int adjusted = StackLimitPolicy.adjustDefaultSlotLimit(original);

        if (adjusted != original) {
            cir.setReturnValue(adjusted);
        }
    }
}
