package dev.compatstacklimit.mixin;

import dev.compatstacklimit.core.StackLimitPolicy;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Runs after ItemStack has asked the Item/Forge hook for its effective limit.
 * The central policy applies exact-ID gun/ammo exceptions before the generic
 * conservative 16/64 rule.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(
            method = "getMaxStackSize()I",
            at = @At("RETURN"),
            cancellable = true,
            require = 1
    )
    private void compatstacklimit$adjustMaxStackSize(CallbackInfoReturnable<Integer> cir) {
        final int original = cir.getReturnValue();
        final int adjusted = StackLimitPolicy.adjustItemLimit(
                (ItemStack) (Object) this,
                original
        );

        if (adjusted != original) {
            cir.setReturnValue(adjusted);
        }
    }
}
