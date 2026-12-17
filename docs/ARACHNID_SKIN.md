# Arachnid skin (alpha.86)

Removed the gender selection and rendering changes from alpha.84/85. Old appearance NBT is read using the original schema; normal appearance saves discard the obsolete Gender key. No race, ability, player skin or other data is reset. Network protocol 16 requires matching clients.

Arachnid now uses the same optional Body Colour editor as Goblin: sample a bare skin pixel, adjust colour and tolerance, preview, Done. Default is charcoal-brown. Only matching pixels receive the recolour, with a restrained texture shade sampled from Minecraft's own spider abdomen texture; custom skin shading and other pixels remain unchanged. No forced eyes, mandibles or replacement skin. Disable removes the effect. Acquired undead continues to use existing undead tint behaviour. No external dependencies or bundled third-party artwork. Local build and in-game validation required.
