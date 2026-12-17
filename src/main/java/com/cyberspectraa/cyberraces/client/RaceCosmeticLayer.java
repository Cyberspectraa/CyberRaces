package com.cyberspectraa.cyberraces.client;

import com.cyberspectraa.cyberraces.CyberRaces;
import com.cyberspectraa.cyberraces.character.CharacterAppearance;
import com.cyberspectraa.cyberraces.race.Race;
import com.cyberspectraa.cyberraces.race.DragonVariant;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraftforge.fml.ModList;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class RaceCosmeticLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation FEATURE_TEXTURE =
        new ResourceLocation(CyberRaces.MOD_ID, "textures/entity/feature.png");
    private static final ResourceLocation HORN_TEXTURE =
        new ResourceLocation(CyberRaces.MOD_ID, "textures/entity/horn.png");
    private static final ResourceLocation TIEFLING_TEXTURE =
        new ResourceLocation(CyberRaces.MOD_ID, "textures/entity/tiefling.png");
    private static final ResourceLocation DRAGON_TEXTURE =
        new ResourceLocation(CyberRaces.MOD_ID, "textures/entity/dragon.png");

    private static final boolean EXTERNAL_GENDER_MODEL = ModList.get().isLoaded("female_gender_mod")
            || ModList.get().isLoaded("wildfire_gender");
    private final ModelPart skinRoot;
    private final ModelPart hardRoot;
    private final ModelPart catRoot;
    private final ModelPart wolfRoot;
    private final ModelPart foxRoot;

    public RaceCosmeticLayer(
        RenderLayerParent<T, M> parent,
        ModelPart skinRoot,
        ModelPart hardRoot,
        ModelPart catRoot,
        ModelPart wolfRoot,
        ModelPart foxRoot
    ) {
        super(parent);
        this.skinRoot = skinRoot;
        this.hardRoot = hardRoot;
        this.catRoot = catRoot;
        this.wolfRoot = wolfRoot;
        this.foxRoot = foxRoot;
    }

    @Override
    public void render(
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        T entity,
        float limbSwing,
        float limbSwingAmount,
        float partialTick,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        java.util.Optional<ClientCharacterState.VisualCharacter> resolved =
            entity instanceof AbstractClientPlayer player
                ? ClientCharacterState.resolve(player)
                : ClientCharacterState.resolve(entity.getUUID());

        resolved.ifPresent(visual -> {
            renderGenderProfile(poseStack, buffer, packedLight, entity, visual.appearance());
            renderNpcBodyRecolour(
                poseStack,
                buffer,
                packedLight,
                entity,
                visual.race(),
                visual.appearance(),
                visual.evolutionId()
            );

            renderRace(
                poseStack,
                buffer,
                packedLight,
                entity,
                visual.race(),
                visual.featureStyle(),
                visual.undead() ? undeadFeatureTint(visual.race(), visual.featureColor()) : visual.featureColor(),
                visual.earHeight(),
                visual.earSpread(),
                visual.earTilt(),
                visual.appearance().bodyTargetColor(),
                limbSwing,
                limbSwingAmount,
                ageInTicks,
                visual.evolutionId()
            );
        });
    }

    private void renderGenderProfile(PoseStack stack, MultiBufferSource buffer,
            int light, T entity, CharacterAppearance appearance) {
        if (!(entity instanceof AbstractClientPlayer player)
                || appearance.gender() != CharacterAppearance.Gender.FEMALE
                || EXTERNAL_GENDER_MODEL || entity.isInvisible()
                || !getParentModel().body.visible
                || !entity.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) return;

        // Follow the actual animated torso. Hide beneath chest equipment
        // instead of clipping through arbitrary vanilla/modded armour.
        stack.pushPose();
        try {
            getParentModel().body.translateAndRotate(stack);
            ResourceLocation skin = getTextureLocation(entity);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(skin));
            skinRoot.getChild("feminine_torso").render(stack, consumer, light,
                    OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
            if (player.isModelPartShown(PlayerModelPart.JACKET)) {
                skinRoot.getChild("feminine_torso_jacket").render(stack, consumer, light,
                        OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
            }
        } finally {
            stack.popPose();
        }
    }

    private void renderNpcBodyRecolour(
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        T entity,
        Race race,
        CharacterAppearance appearance,
        String evolutionId
    ) {
        /*
         * Players already use a recoloured base skin through the player-skin
         * mixin. CyberNpc entities instead get a transparent recolour overlay
         * rendered with the exact same parent model instance, so their custom
         * animations stay perfectly aligned.
         */
        if (entity instanceof AbstractClientPlayer) {
            return;
        }

        // A compatible CyberNpc renderer already draws the Slime as a
        // single tinted skin pass. Don't draw overlapping translucent arms
        // again: crossing arms during bow draw caused depth/alpha artifacts
        // on the female slim model. Older NPC renderers still use the overlay.
        if (race == Race.SLIME
                && RaceSkinOverlayManager.isNpcSlimeBaseApplied(
                    entity, getTextureLocation(entity))) {
            return;
        }

        ResourceLocation overlay =
            RaceSkinOverlayManager.getNpcOverlay(
                entity,
                race,
                appearance,
                evolutionId,
                getTextureLocation(entity)
            );

        if (overlay == null) {
            return;
        }

        VertexConsumer consumer = buffer.getBuffer(
            RenderType.entityTranslucent(overlay)
        );

        getParentModel().renderToBuffer(
            poseStack,
            consumer,
            packedLight,
            OverlayTexture.NO_OVERLAY,
            1.0F,
            1.0F,
            1.0F,
            1.0F
        );
    }

    private static int undeadFeatureTint(Race race, int original) {
        // Greenish ears still use the ancestral ear model and animation.
        return switch (race) {
            case ELF, HALFLING, ORC, GOBLIN, FAIRY -> 0x688653;
            default -> original;
        };
    }

    private void renderRace(
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        T entity,
        Race race,
        int feature,
        int featureColor,
        int earHeight,
        int earSpread,
        int earTilt,
        int bodyTargetColor,
        float limbSwing,
        float limbSwingAmount,
        float ageInTicks,
        String evolutionId
    ) {
        switch (race) {
            // AUTO_COLOR ("Skin") samples the player's actual rendered
            // skin, which already carries the evolved Dark Elf recolour
            // through the player skin mixin. Fixed gold/violet tints made
            // the ears visibly differ from the face after evolution.
            // Explicitly selected mirror colours still take precedence.
            case ELF -> renderEars(
                poseStack, buffer, packedLight, entity, race, featureColor,
                "elf_" + ("high_elf".equals(evolutionId) ? "high"
                    : "dark_elf".equals(evolutionId) ? "long"
                    : switch (feature) {
                        case 1 -> "long";
                        case 2 -> "high";
                        default -> "short";
                    }),
                earHeight, earSpread, earTilt
            );

            case HALFLING -> renderEars(
                poseStack, buffer, packedLight, entity, race, featureColor,
                "halfling_" + switch (feature) {
                    case 1 -> "soft";
                    case 2 -> "pointed";
                    default -> "round";
                },
                earHeight, earSpread, earTilt
            );

            case ORC -> renderEars(
                poseStack, buffer, packedLight, entity, race, featureColor,
                "orc_" + switch (feature) {
                    case 1 -> "broad";
                    case 2 -> "swept";
                    default -> "short";
                },
                earHeight, earSpread, earTilt
            );

            // Same behaviour for Hobgoblins: natural ears follow the skin,
            // whereas a custom mirror colour remains a deliberate override.
            case GOBLIN -> renderEars(
                poseStack, buffer, packedLight, entity, race, featureColor,
                "goblin_" + switch (Math.floorMod(feature, 3)) {
                    case 1 -> "long";
                    case 2 -> "swept";
                    default -> "wide";
                },
                earHeight, earSpread, earTilt
            );

            case TIEFLING -> {
                renderHeadPair(
                    poseStack, buffer, packedLight, HORN_TEXTURE,
                    "horns_" + switch (feature) {
                        case 1 -> "swept";
                        case 2 -> "tall";
                        default -> "curved";
                    },
                    1.0F, 1.0F, 1.0F
                );

                float[] color = FeatureColourPalette.rgb(race, featureColor);
                renderTail(
                    poseStack,
                    buffer,
                    packedLight,
                    TIEFLING_TEXTURE,
                    "tiefling_tail",
                    TailStyle.TIEFLING,
                    limbSwing,
                    limbSwingAmount,
                    ageInTicks,
                    color[0],
                    color[1],
                    color[2]
                );
            }

            case DRAGONBORN -> {
                float[] color = FeatureColourPalette.rgb(race, featureColor);

                renderHeadPair(
                    poseStack, buffer, packedLight, DRAGON_TEXTURE,
                    "dragon_" + switch (DragonVariant.horns(feature)) {
                        case 1 -> "crowned";
                        case 2 -> "swept";
                        default -> "horned";
                    },
                    color[0], color[1], color[2]
                );

                renderTail(
                    poseStack,
                    buffer,
                    packedLight,
                    DRAGON_TEXTURE,
                    "dragon_tail",
                    TailStyle.DRAGON,
                    limbSwing,
                    limbSwingAmount,
                    ageInTicks,
                    color[0],
                    color[1],
                    color[2]
                );
            }

            case FAIRY -> renderEars(
                poseStack, buffer, packedLight, entity, race, featureColor,
                "fairy_" + switch (feature) {
                    case 1 -> "sharp";
                    case 2 -> "soft";
                    default -> "classic";
                },
                earHeight, earSpread, earTilt
            );

            case CATFOLK, DOGFOLK, FOXFOLK -> renderBeastfolk(
                poseStack,
                buffer,
                packedLight,
                race,
                feature,
                earHeight,
                earSpread,
                earTilt,
                limbSwing,
                limbSwingAmount,
                ageInTicks
            );

            case HUMAN, DWARF, NYMPH, AASIMAR, BIRDFOLK, SLIME, ARACHNID, UNDEAD -> {
            }
        }

        // The removed elf headpieces and Elder Dwarf beard MUST NOT be
        // looked up. Their old lookups crashed in third-person / F5.
        // Hobgoblin tusks are part of the current baked model and may be
        // toggled off through the cosmetic mirror.
        if ("hobgoblin".equals(evolutionId) && Math.floorDiv(feature, 3) == 0) {
            renderEvolutionHead(poseStack, buffer, packedLight,
                    "hobgoblin_tusks", 0xE4D3AB);
        }
    }

    private void renderEvolutionHead(PoseStack stack, MultiBufferSource buffer,
            int light, String part, int rgb) {
        stack.pushPose();
        getParentModel().head.translateAndRotate(stack);
        VertexConsumer consumer = buffer.getBuffer(
                RenderType.entityCutoutNoCull(FEATURE_TEXTURE));
        ModelPart actual;
        try {
            actual = hardRoot.getChild(part);
        } catch (java.util.NoSuchElementException missingOptionalPart) {
            stack.popPose();
            return; // Stale/optional model components must not crash rendering.
        }
        actual.render(stack, consumer, light,
                OverlayTexture.NO_OVERLAY,
                ((rgb >> 16) & 255) / 255.0F,
                ((rgb >> 8) & 255) / 255.0F,
                (rgb & 255) / 255.0F,
                1.0F);
        stack.popPose();
    }

    private void renderBeastfolk(
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        Race race,
        int variant,
        int earHeight,
        int earSpread,
        int earTilt,
        float limbSwing,
        float limbSwingAmount,
        float ageInTicks
    ) {
        ModelPart root = switch (race) {
            case CATFOLK -> catRoot;
            case DOGFOLK -> wolfRoot;
            case FOXFOLK -> foxRoot;
            default -> throw new IllegalArgumentException("Not Beastfolk: " + race);
        };

        ResourceLocation texture = BeastVariantTextures.texture(race, variant);
        VertexConsumer consumer = buffer.getBuffer(
            RenderType.entityCutoutNoCull(texture)
        );

        renderBeastEars(
            poseStack,
            consumer,
            packedLight,
            root,
            earHeight,
            earSpread,
            earTilt
        );

        renderBeastTail(
            poseStack,
            consumer,
            packedLight,
            root,
            race,
            limbSwing,
            limbSwingAmount,
            ageInTicks
        );
    }

    private void renderBeastEars(
        PoseStack poseStack,
        VertexConsumer consumer,
        int packedLight,
        ModelPart root,
        int earHeight,
        int earSpread,
        int earTilt
    ) {
        ModelPart left = root.getChild("left_ear");
        ModelPart right = root.getChild("right_ear");

        float leftX = left.x;
        float rightX = right.x;
        float leftY = left.y;
        float rightY = right.y;
        float leftRoll = left.zRot;
        float rightRoll = right.zRot;

        float heightOffset = earHeight * 0.25F;
        float spreadOffset = earSpread * 0.22F;
        float tiltRadians = (float) Math.toRadians(earTilt * 3.0F);

        left.y -= heightOffset;
        right.y -= heightOffset;
        left.x += spreadOffset;
        right.x -= spreadOffset;
        left.zRot -= tiltRadians;
        right.zRot += tiltRadians;

        poseStack.pushPose();
        getParentModel().head.translateAndRotate(poseStack);

        left.render(
            poseStack,
            consumer,
            packedLight,
            OverlayTexture.NO_OVERLAY,
            1.0F,
            1.0F,
            1.0F,
            1.0F
        );
        right.render(
            poseStack,
            consumer,
            packedLight,
            OverlayTexture.NO_OVERLAY,
            1.0F,
            1.0F,
            1.0F,
            1.0F
        );

        poseStack.popPose();

        left.x = leftX;
        right.x = rightX;
        left.y = leftY;
        right.y = rightY;
        left.zRot = leftRoll;
        right.zRot = rightRoll;
    }

    private void renderBeastTail(
        PoseStack poseStack,
        VertexConsumer consumer,
        int packedLight,
        ModelPart root,
        Race race,
        float limbSwing,
        float limbSwingAmount,
        float ageInTicks
    ) {
        ModelPart tail = root.getChild("tail");
        float movement = Math.max(0.0F, Math.min(1.0F, limbSwingAmount));

        poseStack.pushPose();
        getParentModel().body.translateAndRotate(poseStack);

        if (race == Race.CATFOLK) {
            // Figura four-joint cat tail, with subtle travelling sway.
            ModelPart[] links = {
                tail, tail.getChild("tail2"),
                tail.getChild("tail2").getChild("tail3"),
                tail.getChild("tail2").getChild("tail3").getChild("tail4")
            };
            float[] oldY = new float[links.length];
            float[] oldX = new float[links.length];
            for (int i = 0; i < links.length; i++) {
                ModelPart part = links[i];
                oldY[i] = part.yRot;
                oldX[i] = part.xRot;
                float offset = i * 0.42F;
                float idle = (float) Math.sin(
                        ageInTicks * 0.065F - offset) * 0.047F;
                float walk = (float) Math.sin(
                        limbSwing * 0.6662F - offset)
                        * movement * 0.058F;
                part.yRot = oldY[i] + idle + walk;
                part.xRot = oldX[i]
                        + (float) Math.cos(
                                ageInTicks * 0.045F - offset)
                        * 0.011F;
            }
            tail.render(
                poseStack,
                consumer,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                1.0F,
                1.0F,
                1.0F,
                1.0F
            );
            for (int i = 0; i < links.length; i++) {
                links[i].yRot = oldY[i];
                links[i].xRot = oldX[i];
            }
        } else {
            float oldY = tail.yRot;
            float oldX = tail.xRot;

            if (race == Race.DOGFOLK) {
                // Single vanilla Wolf tail with a restrained humanoid wag.
                tail.yRot =
                    oldY
                        + (float) Math.sin(ageInTicks * 0.075F) * 0.025F
                        + (float) Math.sin(limbSwing * 0.6662F)
                            * movement
                            * 0.085F;

                tail.xRot =
                    oldX
                        + (float) Math.sin(ageInTicks * 0.040F) * 0.008F;
            } else {
                // Single vanilla Fox tail; keep the heavier tail movement subtle.
                tail.yRot =
                    oldY
                        + (float) Math.sin(ageInTicks * 0.055F) * 0.020F
                        + (float) Math.sin(limbSwing * 0.58F)
                            * movement
                            * 0.040F;

                tail.xRot =
                    oldX
                        + (float) Math.cos(ageInTicks * 0.032F) * 0.008F;
            }

            tail.render(
                poseStack,
                consumer,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                1.0F,
                1.0F,
                1.0F,
                1.0F
            );

            tail.yRot = oldY;
            tail.xRot = oldX;
        }

        poseStack.popPose();
    }

    private void renderEars(
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        T entity,
        Race race,
        int featureColor,
        String baseName,
        int earHeight,
        int earSpread,
        int earTilt
    ) {
        poseStack.pushPose();
        getParentModel().head.translateAndRotate(poseStack);

        ResourceLocation texture;
        float r = 1.0F;
        float g = 1.0F;
        float b = 1.0F;

        if (FeatureColourPalette.usesPlayerSkin(race, featureColor)) {
            texture = getTextureLocation(entity);
        } else {
            texture = FEATURE_TEXTURE;
            float[] color = FeatureColourPalette.rgb(race, featureColor);
            r = color[0];
            g = color[1];
            b = color[2];
        }

        ModelPart left = skinRoot.getChild(baseName + "_left");
        ModelPart right = skinRoot.getChild(baseName + "_right");

        float leftX = left.x;
        float rightX = right.x;
        float leftY = left.y;
        float rightY = right.y;
        float leftRoll = left.zRot;
        float rightRoll = right.zRot;

        float heightOffset = earHeight * 0.25F;
        float spreadOffset = earSpread * 0.22F;
        float tiltRadians = (float) Math.toRadians(earTilt * 3.0F);

        // Positive Height moves the ears upward; positive Spread moves them outward.
        left.y -= heightOffset;
        right.y -= heightOffset;
        left.x += spreadOffset;
        right.x -= spreadOffset;

        // Positive Tilt makes the pair sweep upward symmetrically.
        left.zRot -= tiltRadians;
        right.zRot += tiltRadians;

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));

        left.render(
            poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, r, g, b, 1.0F
        );
        right.render(
            poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, r, g, b, 1.0F
        );

        left.x = leftX;
        right.x = rightX;
        left.y = leftY;
        right.y = rightY;
        left.zRot = leftRoll;
        right.zRot = rightRoll;

        poseStack.popPose();
    }

    private void renderHeadPair(
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        ResourceLocation texture,
        String baseName,
        float r,
        float g,
        float b
    ) {
        poseStack.pushPose();
        getParentModel().head.translateAndRotate(poseStack);

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
        hardRoot.getChild(baseName + "_left").render(
            poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, r, g, b, 1.0F
        );
        hardRoot.getChild(baseName + "_right").render(
            poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, r, g, b, 1.0F
        );

        poseStack.popPose();
    }

    private void renderTail(
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        ResourceLocation texture,
        String name,
        TailStyle style,
        float limbSwing,
        float limbSwingAmount,
        float ageInTicks,
        float r,
        float g,
        float b
    ) {
        ModelPart root = hardRoot.getChild(name);
        ModelPart[] chain = tailChain(root, style);

        float[] previousX = new float[chain.length];
        float[] previousY = new float[chain.length];
        float[] previousZ = new float[chain.length];

        for (int index = 0; index < chain.length; index++) {
            previousX[index] = chain[index].xRot;
            previousY[index] = chain[index].yRot;
            previousZ[index] = chain[index].zRot;
        }

        float movement = Math.max(0.0F, Math.min(1.0F, limbSwingAmount));
        float idlePhase = ageInTicks * tailIdleSpeed(style);
        float walkPhase = limbSwing * 0.6662F;
        float baseSway = tailSway(style);

        for (int index = 0; index < chain.length; index++) {
            float progress = chain.length <= 1
                ? 0.0F
                : index / (float) (chain.length - 1);

            // Each segment receives the motion slightly later than the one
            // before it. That produces a travelling bend instead of rotating
            // the entire tail like one stiff object.
            float idle =
                (float) Math.sin(idlePhase - index * 0.42F)
                    * baseSway
                    * (0.55F + progress * 0.75F);

            float walk =
                (float) Math.sin(walkPhase - index * 0.52F)
                    * baseSway
                    * movement
                    * (0.80F + progress * 0.90F);

            float lift =
                (float) Math.cos(idlePhase * 0.72F - index * 0.30F)
                    * baseSway
                    * 0.12F
                    * (0.45F + progress);

            float roll =
                (float) Math.sin(idlePhase * 0.58F + index * 0.36F)
                    * baseSway
                    * 0.10F
                    * progress;

            chain[index].yRot = previousY[index] + idle + walk;
            chain[index].xRot = previousX[index] + lift;
            chain[index].zRot = previousZ[index] + roll;
        }

        poseStack.pushPose();
        getParentModel().body.translateAndRotate(poseStack);

        VertexConsumer consumer = buffer.getBuffer(
            RenderType.entityCutoutNoCull(texture)
        );

        root.render(
            poseStack,
            consumer,
            packedLight,
            OverlayTexture.NO_OVERLAY,
            r,
            g,
            b,
            1.0F
        );

        poseStack.popPose();

        for (int index = 0; index < chain.length; index++) {
            chain[index].xRot = previousX[index];
            chain[index].yRot = previousY[index];
            chain[index].zRot = previousZ[index];
        }
    }

    private ModelPart[] tailChain(ModelPart root, TailStyle style) {
        return switch (style) {
            case TIEFLING -> {
                ModelPart mid1 = root.getChild("mid1");
                ModelPart mid2 = mid1.getChild("mid2");
                ModelPart mid3 = mid2.getChild("mid3");
                ModelPart tipStem = mid3.getChild("tip_stem");

                yield new ModelPart[] {
                    root,
                    mid1,
                    mid2,
                    mid3,
                    tipStem
                };
            }

            case DRAGON -> {
                ModelPart mid1 = root.getChild("mid1");
                ModelPart mid2 = mid1.getChild("mid2");
                ModelPart mid3 = mid2.getChild("mid3");
                ModelPart lower = mid3.getChild("lower");
                ModelPart tip = lower.getChild("tip");

                yield new ModelPart[] {
                    root,
                    mid1,
                    mid2,
                    mid3,
                    lower,
                    tip
                };
            }

            case CAT, FOX -> {
                ModelPart mid1 = root.getChild("mid1");
                ModelPart mid2 = mid1.getChild("mid2");
                ModelPart mid3 = mid2.getChild("mid3");
                ModelPart tip = mid3.getChild("tip");

                yield new ModelPart[] {
                    root,
                    mid1,
                    mid2,
                    mid3,
                    tip
                };
            }

            case DOG -> {
                ModelPart mid1 = root.getChild("mid1");
                ModelPart mid2 = mid1.getChild("mid2");
                ModelPart tip = mid2.getChild("tip");

                yield new ModelPart[] {
                    root,
                    mid1,
                    mid2,
                    tip
                };
            }
        };
    }

    private float tailIdleSpeed(TailStyle style) {
        return switch (style) {
            case TIEFLING -> 0.085F;
            case DRAGON -> 0.070F;
            case CAT -> 0.105F;
            case DOG -> 0.120F;
            case FOX -> 0.078F;
        };
    }

    private float tailSway(TailStyle style) {
        return switch (style) {
            case TIEFLING -> 0.105F;
            case DRAGON -> 0.072F;
            case CAT -> 0.125F;
            case DOG -> 0.155F;
            case FOX -> 0.095F;
        };
    }

    private enum TailStyle {
        TIEFLING,
        DRAGON,
        CAT,
        DOG,
        FOX
    }

}