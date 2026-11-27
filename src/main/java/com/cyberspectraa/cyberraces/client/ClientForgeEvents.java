package com.cyberspectraa.cyberraces.client;

import com.cyberspectraa.cyberraces.CyberRaces;
import com.cyberspectraa.cyberraces.network.CyberRacesNetwork;
import com.cyberspectraa.cyberraces.network.packet.RacialAbilityPacket;
import com.cyberspectraa.cyberraces.race.Race;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;
import com.cyberspectraa.cyberraces.compat.IronSpellsCompat;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
    modid = CyberRaces.MOD_ID,
    bus = Mod.EventBusSubscriber.Bus.FORGE,
    value = Dist.CLIENT
)
public final class ClientForgeEvents {
    private static LocalPlayer arachnidWallHoldPlayer;

    private ClientForgeEvents() {
    }

    @SubscribeEvent
    public static void hideInvisiblePlayers(RenderPlayerEvent.Pre event) {
        // Cancelling the complete renderer hides held items, armor, race
        // cosmetics, and nameplates along with the body during creation.
        if (event.getEntity().isInvisible()) event.setCanceled(true);
    }

    private static void releaseArachnidHold() {
        if (arachnidWallHoldPlayer != null) {
            arachnidWallHoldPlayer.setNoGravity(false);
            arachnidWallHoldPlayer = null;
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null) {
            releaseArachnidHold();
            ClientAbilityState.disableFairyHover();
            return;
        }
        if (arachnidWallHoldPlayer != null
                && arachnidWallHoldPlayer != minecraft.player) {
            releaseArachnidHold();
        }

        var character = ClientCharacterState.resolve(minecraft.player.getUUID());
        Race race = character.map(ClientCharacterState.VisualCharacter::race).orElse(null);
        // The synchronized race is ancestry; acquired Undead overrides V-key actions.
        Race abilityRace = character.map(visual -> visual.undead() ? Race.UNDEAD : visual.race())
                .orElse(null);

        LocalPlayer player = minecraft.player;
        boolean arachnidOnWall = race == Race.ARACHNID
                && (player.horizontalCollision
                    || (player.isShiftKeyDown() && player.level()
                        .getBlockCollisions(player, player.getBoundingBox()
                            .inflate(0.09D, -0.12D, 0.09D))
                        .iterator().hasNext()))
                && !player.isPassenger() && !player.isInWaterOrBubble()
                && !player.isFallFlying() && !player.getAbilities().flying
                && !player.isSpectator();
        if (arachnidOnWall && player.isShiftKeyDown()) {
            // A true ladder-style hold: no vertical velocity OR gravity.
            if (!player.isNoGravity()) {
                player.setNoGravity(true);
                arachnidWallHoldPlayer = player;
            }
            var motion = player.getDeltaMovement();
            player.setDeltaMovement(motion.x, 0.0D, motion.z);
            player.fallDistance = 0.0F;
        } else {
            releaseArachnidHold();
            if (arachnidOnWall) {
                var motion = player.getDeltaMovement();
                player.setDeltaMovement(
                        motion.x, Math.max(motion.y, 0.20D), motion.z);
                player.fallDistance = 0.0F;
            }
        }

        // Fairy is retired: no automatic hovering or local lift physics.
        ClientAbilityState.disableFairyHover();

        if (minecraft.screen != null) {
            return;
        }

        // The mapping exists only after RegisterKeyMappingsEvent; do not
        // assume class loading and registration finish at the same time.
        KeyMapping racialAbility = ClientKeyMappings.RACIAL_ABILITY;
        if (racialAbility == null) return;

        while (racialAbility.consumeClick()) {
            // Consume the click, but do not send a packet or show a message
            // for passive-only, retired, unknown or unavailable abilities.
            if (abilityRace == null || !abilityRace.hasActiveAbility()
                    || (abilityRace == Race.AASIMAR && !IronSpellsCompat.isLoaded())) continue;

            CyberRacesNetwork.sendToServer(new RacialAbilityPacket(false));
        }
    }
}
