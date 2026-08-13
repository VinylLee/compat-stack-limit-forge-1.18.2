package dev.compatstacklimit.compat;

import net.minecraft.resources.ResourceLocation;

import java.util.Set;

/**
 * Exact-ID classifications audited against DeceasedCraft v5.5.5.
 *
 * Names, namespaces and Java class names are deliberately not used as runtime
 * heuristics. An item changes category only when its exact registry ID is
 * added here after inspection. Runtime status is tracked separately in
 * GUN_AMMO_AUDIT.md.
 */
public final class DeceasedCraftAmmoPolicy {
    private static final Set<ResourceLocation> VERIFIED_LOOSE_AMMO = Set.of(
            id("tac:b_magnum"),
            id("tac:round45"),
            id("tac:46x30"),
            id("tac:ae50"),
            id("tac:win_30-30"),
            id("tac:bullet_308"),
            id("tac:nato_556_bullet"),
            id("tac:9mm_round"),
            id("tac:10_gauge_round"),
            id("tac:58x42"),
            id("tac:762x25"),
            id("tac:762x54"),
            id("tac:762x39"),
            id("tac:50bmg"),
            id("tac:lapua338"),
            id("tac:bullet68"),
            id("tac:57x28"),

            // These already report 64 and therefore match the generic rule.
            // Keeping them classified here documents the local pack audit.
            id("cgm:basic_bullet"),
            id("cgm:advanced_bullet"),
            id("cgm:shell")
    );

    private static final Set<ResourceLocation> PRESERVE = Set.of(
            // Launchers and throwable explosives are not loose ammunition.
            id("tac:rpg7_missile"),
            id("tac:light_grenade"),
            id("tac:baseball_grenade"),
            id("cgm:missile"),
            id("cgm:grenade"),
            id("cgm:stun_grenade")
    );

    private DeceasedCraftAmmoPolicy() {
    }

    public static boolean isVerifiedLooseAmmo(ResourceLocation itemId) {
        return itemId != null && VERIFIED_LOOSE_AMMO.contains(itemId);
    }

    public static boolean mustPreserve(ResourceLocation itemId) {
        return itemId != null && PRESERVE.contains(itemId);
    }

    public static int verifiedLooseAmmoCount() {
        return VERIFIED_LOOSE_AMMO.size();
    }

    public static int preservedSpecialItemCount() {
        return PRESERVE.size();
    }

    private static ResourceLocation id(String value) {
        return new ResourceLocation(value);
    }
}
