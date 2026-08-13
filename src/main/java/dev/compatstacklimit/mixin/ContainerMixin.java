package dev.compatstacklimit.mixin;

import dev.compatstacklimit.core.StackLimitPolicy;
import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * Raises Container's inherited vanilla default. This is the backing limit used
 * by vanilla-style setItem implementations and by Forge's InvWrapper, including
 * the wrapper Quark uses while sorting ordinary chests.
 *
 * Implementations that override getMaxStackSize() keep their own method and
 * therefore keep deliberate custom restrictions.
 */
@Mixin(Container.class)
public interface ContainerMixin {

    /**
     * @author Compat Stack Limit
     * @reason Mixin 0.8 cannot inject into an interface default method. Replacing
     * only Container's inherited default preserves every concrete override.
     */
    @Overwrite
    default int getMaxStackSize() {
        return StackLimitPolicy.TARGET_LIMIT;
    }
}
