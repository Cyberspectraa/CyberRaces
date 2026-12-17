# Gender cosmetics (alpha.85)

The creator and Appearance Mirror persist the cosmetic Gender selection. Existing characters remain Unspecified. Female selects a subtle native torso profile, built from original cuboids and mapped to the player's existing body/jacket UVs. Male, Non-binary and Unspecified retain the normal model. Race, stats, abilities, hitbox, skin and arm type remain unchanged. The model follows the animated torso and is visible in the creator preview and normal third-person rendering. It hides under chest equipment and while invisible; no armour reshaping, physics, extra sound or forced skin replacement. If a known Female Gender Mod installation is present, our torso profile is suppressed to avoid duplicate geometry.

Design reference: Female Gender Mod 5.1.1, authors WildfireRomeo, celeste and pupnewfster, https://github.com/FemaleGenderMod/FemaleGenderMod (uploaded archive metadata: LGPL-3.0, Minecraft 26.4 NeoForge). No upstream code, classes, textures or geometry were incorporated. The supplied binary is not compatible with Forge 1.20.1. Original CyberRaces geometry uses existing Forge model and render-layer APIs.

Local compile and in-game checks required: both skin arm types, different skins and jacket layers, creator/mirror, remote players, swimming/crouching, race scaling, armour and resource reloads. No changes to protocol beyond alpha.84.
