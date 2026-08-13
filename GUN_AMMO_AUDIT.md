# DeceasedCraft v5.5.5 gun/ammo audit

Audit date: 2026-08-13

Instance inspected: a local DeceasedCraft v5.5.5 installation. Personal paths
and save data are intentionally excluded from this public audit.

The instance identifies itself as `v5.5.5` in `config/bcc-common.toml` and its
Forge log confirms these gun mods:

- Timeless and Classics Guns (`tac-0.3.10.1-1.18.2.jar`, mod version reported
  as `0.3.10-1.18.2`)
- MrCrayfish's Gun Mod (`cgm-1.3.3-1.18.2.jar`, mod version `1.3.3`)

The audit covered `mods/`, `config/`, `defaultconfigs/`, `kubejs/`, `scripts/`
and the relevant gun-mod bytecode. No `openloader/` directory is present.

## Static findings

- TaC loose-ammo classes only configure `Item.Properties`; they add no NBT or
  Capability implementation. `AmmoItem` itself only delegates to `Item`.
- TaC reload discovery compares the exact ammo registry ID and accepts the
  actual inventory stack. Reloading uses `Math.min(stack.getCount(), amount)`
  and `ItemStack.shrink(amount)`, with no 64-count assumption.
- TaC unloading deliberately splits returned rounds at the upstream item's
  original maximum before inserting them into the inventory. Raising the
  inventory merge limit therefore does not create an oversized intermediate.
- CGM `basic_bullet`, `advanced_bullet` and `shell` are stateless `AmmoItem`
  instances with the normal 64 limit. They already follow the generic rule.
- DeceasedCraft removes/hides CGM's `advanced_bullet` and `missile` recipes but
  does not replace the TaC ammo registry IDs. `scripts/Mod/firearms.zs` uses the
  exact TaC IDs below for the pack's crafting paths.

## Loose ammunition classification

`NBT` and `Capability` below describe the item implementation. A final check
for unexpected runtime-added data is still part of the pending in-game matrix.

| Registry ID | Source/class family | Original max | NBT | Capability | Kind | Production rule | Runtime reload test |
|---|---|---:|---|---|---|---|---|
| `tac:b_magnum` | TaC `TimelessAmmoItem` | 60 | none implemented | none implemented | loose round | 127 | pending |
| `tac:round45` | TaC `TimelessAmmoItem` | 60 | none implemented | none implemented | loose round | 127 | pending |
| `tac:46x30` | TaC `TimelessAmmoItem` | 60 | none implemented | none implemented | loose round | 127 | pending |
| `tac:ae50` | TaC `TimelessAmmoItem` | 60 | none implemented | none implemented | loose round | 127 | pending |
| `tac:win_30-30` | TaC `TimelessLRFAmmoItem` | 36 | none implemented | none implemented | loose round | 127 | pending |
| `tac:bullet_308` | TaC `TimelessAmmoItem` | 60 | none implemented | none implemented | loose round | 127 | pending |
| `tac:nato_556_bullet` | TaC `TimelessAmmoItem` | 60 | none implemented | none implemented | loose round | 127 | pending |
| `tac:9mm_round` | TaC `TimelessAmmoItem` | 60 | none implemented | none implemented | loose round | 127 | pending |
| `tac:10_gauge_round` | TaC `TimelessSGAmmoItem` | 36 | none implemented | none implemented | loose shell | 127 | pending |
| `tac:58x42` | TaC `TimelessAmmoItem` | 60 | none implemented | none implemented | loose round | 127 | pending |
| `tac:762x25` | TaC `TimelessAmmoItem` | 60 | none implemented | none implemented | loose round | 127 | pending |
| `tac:762x54` | TaC `TimelessAmmoItem` | 60 | none implemented | none implemented | loose round | 127 | pending |
| `tac:762x39` | TaC `TimelessAmmoItem` | 60 | none implemented | none implemented | loose round | 127 | pending |
| `tac:50bmg` | TaC `TimelessRFAmmoItem` | 30 | none implemented | none implemented | loose round | 127 | pending |
| `tac:lapua338` | TaC `TimelessRFAmmoItem` | 30 | none implemented | none implemented | loose round | 127 | pending |
| `tac:bullet68` | TaC `TimelessAmmoItem` | 60 | none implemented | none implemented | loose round | 127 | pending |
| `tac:57x28` | TaC `TimelessAmmoItem` | 60 | none implemented | none implemented | loose round | 127 | pending |
| `cgm:basic_bullet` | CGM `AmmoItem` | 64 | none implemented | none implemented | loose round | generic 127 | pending |
| `cgm:advanced_bullet` | CGM `AmmoItem` | 64 | none implemented | none implemented | loose round; recipe hidden | generic 127 | pending/not normally obtainable |
| `cgm:shell` | CGM `AmmoItem` | 64 | none implemented | none implemented | loose shell | generic 127 | pending |

## Explicit preservation

These IDs are explicitly preserved before the generic 16/64 rule. This matters
for the CGM items, whose upstream default would otherwise look like an ordinary
64-stack item.

| Registry ID | Original max | Classification | Rule/reason |
|---|---:|---|---|
| `tac:rpg7_missile` | 6 | launcher ammunition | preserve special projectile |
| `tac:light_grenade` | 8 | throwable explosive | preserve special behavior |
| `tac:baseball_grenade` | 4 | throwable explosive | preserve special behavior |
| `cgm:missile` | 64 | launcher ammunition | preserve special projectile |
| `cgm:grenade` | 64 | throwable explosive | preserve special behavior |
| `cgm:stun_grenade` | 64 | throwable explosive | preserve special behavior |

Guns, attachments, scopes and TaC's extended-mag attachment items are not ammo
allowlist entries. Their upstream stack rules remain in control.

## Runtime status

Static compatibility inspection and the production build are complete. The
mandatory copied-world test matrix is **not yet complete**. Do not mark the
rows above as runtime-verified until all of these pass for each ammo family:

- merge/split/shift-click/drop/pickup/save/reload at 127;
- exact reload accounting from a 127 stack and partial stacks;
- unload/eject paths where supported;
- chest and Forge `ItemStackHandler` transfer;
- crafting output merging;
- multiplayer reconnect and client/server synchronization;
- no NBT, tooltip, HUD or Capability corruption.

On any failure, remove only the failing exact ID from the allowlist and record
the result here. Do not broaden or weaken the global policy.
