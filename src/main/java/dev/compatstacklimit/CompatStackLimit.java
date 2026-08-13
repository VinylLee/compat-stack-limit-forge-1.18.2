package dev.compatstacklimit;

import dev.compatstacklimit.compat.DeceasedCraftAmmoPolicy;
import dev.compatstacklimit.core.StackLimitPolicy;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

/**
 * Minimal Forge entry point.
 *
 * Behavior lives in small Mixins and does not register or mutate other mods'
 * Item objects. Container's inherited interface default is the sole narrow
 * overwrite because Mixin 0.8 cannot inject into interface default methods.
 */
@Mod(CompatStackLimit.MOD_ID)
public final class CompatStackLimit {
    public static final String MOD_ID = "compatstacklimit";
    private static final Logger LOGGER = LogUtils.getLogger();

    public CompatStackLimit() {
        LOGGER.info(
                "Compat Stack Limit enabled: standard limits 16/64 -> {}; "
                        + "{} audited loose-ammo IDs and {} preserved special IDs loaded.",
                StackLimitPolicy.TARGET_LIMIT,
                DeceasedCraftAmmoPolicy.verifiedLooseAmmoCount(),
                DeceasedCraftAmmoPolicy.preservedSpecialItemCount()
        );
    }
}
