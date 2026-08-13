package dev.compatstacklimit.core;

import dev.compatstacklimit.compat.DeceasedCraftAmmoPolicy;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Central policy kept deliberately small and side-effect free.
 *
 * Compatibility-first rule:
 * - 1 stays 1 (weapons, armor, tools, special single-item stacks, etc.).
 * - explicitly preserved gun/explosive items retain their original limit.
 * - exact-ID verified loose ammo can use 127 from any stackable limit below it.
 * - other vanilla-like 16 and 64 limits become 127.
 * - every other custom value is preserved exactly.
 *
 * 127 is intentional for Minecraft 1.18.2. Do not raise this past 127 unless
 * ItemStack persistence/network serialization is redesigned as well.
 */
public final class StackLimitPolicy {
    public static final int TARGET_LIMIT = 127;

    private StackLimitPolicy() {
    }

    public static int adjustItemLimit(ItemStack stack, int originalLimit) {
        if (originalLimit == 1) {
            return originalLimit;
        }

        // Do not call ItemStack stackability/max-size helpers from here: this
        // policy runs inside ItemStack#getMaxStackSize().
        final ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());

        if (DeceasedCraftAmmoPolicy.mustPreserve(itemId)) {
            return originalLimit;
        }

        if (DeceasedCraftAmmoPolicy.isVerifiedLooseAmmo(itemId)
                && originalLimit > 1
                && originalLimit < TARGET_LIMIT) {
            return TARGET_LIMIT;
        }

        if (originalLimit == 16 || originalLimit == 64) {
            return TARGET_LIMIT;
        }
        return originalLimit;
    }

    /**
     * Slot/inventory defaults are only lifted when they report the vanilla/Forge
     * default of 64. Explicit lower or non-standard limits remain untouched.
     */
    public static int adjustDefaultSlotLimit(int originalLimit) {
        return originalLimit == 64 ? TARGET_LIMIT : originalLimit;
    }
}
