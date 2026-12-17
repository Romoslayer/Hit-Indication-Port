# Attribution and license notice

This mod is an **unofficial, modified port** of *Hit Indication*. It is not affiliated with or
endorsed by the original authors.

## Original work

| | |
|---|---|
| **Title** | Hit Indication |
| **Authors** | Hamester ([TheHamester](https://github.com/TheHamester)) and Axovoxel |
| **Source** | <https://github.com/TheHamester/HitIndicator> (branch `1.18.2`, version 2.0, commit `22874ec`) |
| **Mod page** | <https://modrinth.com/mod/hit-indication> |
| **License** | [Creative Commons Attribution-ShareAlike 4.0 International (CC BY-SA 4.0)](https://creativecommons.org/licenses/by-sa/4.0/) |

Localizations included with the original, kept unchanged here except for one renamed key:

- Simplified and Traditional Chinese: HaHaWTH
- Swedish and toki pona: Emik
- Norwegian: Enitoni
- German: Lily
- Pirate Speak: Axovoxel
- Dutch and Russian: from the original repository

The textures, the mod icon and the translations come from the original repository and are used
under the same license.

## This port

Port of version 2.0 to Minecraft 1.20.1, 1.21.1, 26.2, 26.3 and 26.4, for Fabric, NeoForge and Forge, by Romoslayer.

**License:** this port, as an adaptation of a CC BY-SA 4.0 work, is itself licensed under
**CC BY-SA 4.0**. The full license text is in [`LICENSE`](LICENSE) and is included in every jar.
No additional terms or technical restrictions are applied. Anyone may share and adapt it under the
same license, provided they give credit to the original authors and to this port, and indicate
their own changes.

The work is provided as-is, without warranties of any kind, as set out in section 5 of the license.

### Changes from the original

Gameplay behaviour and every config option are kept from version 2.0. Changed:

- **Mod loaders and Minecraft version.** Rewritten from Forge 1.18.2 to Minecraft 26.2/26.3 on
  Fabric, NeoForge and Forge. The code is split into a shared `common` module and thin `fabric`,
  `neoforge` and `forge` modules.
- **Rendering.** Ported from `PoseStack`/`RenderSystem` shader-colour calls to 26.x's
  `GuiGraphicsExtractor` with a 2D pose stack and per-draw ARGB tint. Indicators are drawn as the
  last HUD layer, as before.
- **Networking.** Forge `SimpleChannel` packets replaced with `CustomPacketPayload` records and
  stream codecs (on Forge, an optional payload channel). The channel is optional, so players
  without the mod can still join a server running it.
- **Damage detection.** Forge's `LivingAttackEvent`/`LivingDamageEvent` replaced with each
  loader's post-damage hook (NeoForge `LivingDamageEvent.Post`, Fabric `AFTER_DAMAGE`; Forge 26.x
  still uses `LivingDamageEvent`, now after armor and absorption, plus `ShieldBlockEvent`). Shield
  blocking is read from the game's own blocked-damage result instead of a copy of the old
  `canBlockDamageSource` check, since 26.x reworked shields into the `BlocksAttacks` component;
  likewise "shield about to break" now uses the attacker's `disableBlockingForSeconds` weapon
  property.
- **Critical hits, thrown potions, effects and fatal hits on Fabric.** Fabric has no events for
  some of these, so small mixins (`ServerPlayer#crit`, `AbstractThrownPotion#onHit`,
  `LivingEntity#addEffect` and `LivingEntity#hurtServer`) stand in for NeoForge's
  `CriticalHitEvent`, `ProjectileImpactEvent` and `MobEffectEvent.Added`, and report hits that
  Fabric's `AFTER_DAMAGE` event skips because they leave the entity dying.
- **Potion indicators.** The original predicted, at the moment a potion shattered, which players
  it would hit and how hard (copying the vanilla Instant Damage calculation). The port instead
  reports what the game actually did: the effects it applied and the health it took, gathered
  into one indicator per potion per player each tick. Players the splash did not reach get no
  indicator, lingering potions indicate when their cloud affects someone rather than at impact,
  and the damage percentage is the real health lost. Poison and Wither still count as damage, as
  in the original.
- **Heavy damage scaling.** The size multiplier for "Heavy damage makes indicator larger" is
  `1 + damage% / 125` from 30% of max health (at most 3x), so heavy hits grow and the
  shield-disabling blow draws at twice the size, as the option describes. The original's formula
  shrank them.
- **Indicator display.** Hit direction is computed in double precision (correct far from the
  origin); Edge of Screen indicators are kept fully on screen at any angle; lowering the indicator
  cap applies immediately; turning a category off hides what is already on screen; a crit marker
  no longer replaces a kill marker; malformed indicator packets are ignored.
- **Configuration.** NeoForge keeps `hitindication-client.toml` with the original section and keys,
  and gains NeoForge's built-in config screen. The three toggle keys no longer read their setting
  straight back from the config after saving: a background reload of the file could occasionally
  undo a quick second key press, so the NeoForge build keeps its own copy of those three values
  and, when the file changes, re-reads it on the game thread. Forge uses the same file, keys and
  handling (`ForgeConfigSpec`), without a config screen. Fabric stores the same options in
  `hitindication-client.json`, saved atomically, with a malformed file backed up rather than
  overwritten, and an optional Mod Menu + Cloth Config screen.
- **Translations.** The key-binding category key was renamed to the 26.x format
  (`key.category.hitindication.hitindication`); English config screen titles and tooltips were
  added, taken from the original config comments.
- **Minecraft 1.21.1 builds.** The same code, adapted to Minecraft 1.21.1 (Fabric with Mojang
  mappings, NeoForge 21.1, Forge 52): rendering goes back to `GuiGraphics` with a `PoseStack` and
  shader-colour tint; the Fabric mixins target `LivingEntity#hurt` and `ThrownPotion#onHit`; the
  "shield about to break" check uses the game's own shield-disabling test (`canDisableShield`,
  and on Forge the attacker's weapon); key mappings keep the same category translation key.
- **Minecraft 1.20.1 builds.** The 1.21.1 code, adapted to Minecraft 1.20.1 (Java 17; Fabric with
  Mojang mappings and Fabric API 0.92, Forge 47, NeoForge 47.1): the two messages are written to a
  plain byte buffer (1.20.1 has no payload types), sent on Fabric's per-message channels and on a
  Forge `SimpleChannel` that clients without the mod can ignore; the HUD is a Forge GUI overlay;
  Fabric reports every hit from the end of `LivingEntity#hurt` (Fabric API 0.92 has no damage
  event); the NeoForge jar is built from the Forge sources, so it has no config screen.
- **Mod name.** Shown as "Hit Indication (Port)". The mod descriptions and project pages state that
  it is an unofficial port, not affiliated with or endorsed by the original authors.
