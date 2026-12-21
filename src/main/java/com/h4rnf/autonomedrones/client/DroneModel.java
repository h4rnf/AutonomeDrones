package com.h4rnf.autonomedrones.client;

import com.h4rnf.autonomedrones.AutonomousDrones;
import com.h4rnf.autonomedrones.entity.DroneEntity;
import com.h4rnf.autonomedrones.drone.DroneRole;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class DroneModel extends EntityModel<DroneEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            new ResourceLocation(AutonomousDrones.MOD_ID, "drone"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart eye;
    private final ModelPart leftRotor;
    private final ModelPart rightRotor;
    private final ModelPart tail;
    private final ModelPart antenna, cargo, drill, shield, repairArm, builderArm;

    public DroneModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body");
        eye = body.getChild("eye");
        leftRotor = root.getChild("left_rotor");
        rightRotor = root.getChild("right_rotor");
        tail = root.getChild("tail");
        antenna = root.getChild("antenna");
        cargo = root.getChild("cargo");
        drill = root.getChild("drill");
        shield = root.getChild("shield");
        repairArm = root.getChild("repair_arm");
        builderArm = root.getChild("builder_arm");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -2.5F, -3.0F, 8.0F, 5.0F, 6.0F),
                PartPose.offset(0.0F, 18.0F, 0.0F));
        body.addOrReplaceChild("eye",
                CubeListBuilder.create().texOffs(0, 12).addBox(-1.5F, -1.5F, -0.6F, 3.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, -3.1F));
        root.addOrReplaceChild("left_rotor",
                CubeListBuilder.create().texOffs(0, 18).addBox(-3.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F),
                PartPose.offset(-5.0F, 17.0F, 0.0F));
        root.addOrReplaceChild("right_rotor",
                CubeListBuilder.create().texOffs(0, 18).addBox(-3.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F),
                PartPose.offset(5.0F, 17.0F, 0.0F));
        root.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(16, 12).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F),
                PartPose.offset(0.0F, 18.0F, 3.0F));
        root.addOrReplaceChild("antenna",
                CubeListBuilder.create().texOffs(20, 12).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offset(0.0F, 15.0F, 0.0F));
        root.addOrReplaceChild("cargo",
                CubeListBuilder.create().texOffs(0, 22).addBox(-3.0F, -2.0F, -2.0F, 6.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, 23.0F, 0.0F));
        root.addOrReplaceChild("drill",
                CubeListBuilder.create().texOffs(20, 18).addBox(-1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 5.0F),
                PartPose.offset(0.0F, 18.0F, -3.0F));
        root.addOrReplaceChild("shield",
                CubeListBuilder.create().texOffs(20, 24).addBox(-2.0F, -3.0F, -0.5F, 4.0F, 6.0F, 1.0F),
                PartPose.offset(-5.0F, 18.0F, -1.0F));
        root.addOrReplaceChild("repair_arm",
                CubeListBuilder.create().texOffs(0, 22).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 8.0F, 1.0F),
                PartPose.offset(5.0F, 18.0F, 0.0F));
        root.addOrReplaceChild("builder_arm",
                CubeListBuilder.create().texOffs(20, 18).addBox(-1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 4.0F),
                PartPose.offset(5.0F, 18.0F, 0.0F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer,
                               int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        root.render(poseStack, vertexConsumer, packedLight, packedOverlay,
                red, green, blue, alpha);
    }

    @Override
    public void setupAnim(DroneEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float spin = ageInTicks * 1.7F;
        leftRotor.yRot = spin;
        rightRotor.yRot = -spin;
        body.xRot = Mth.sin(ageInTicks * 0.12F) * 0.035F;
        eye.xRot = 0.0F;
        tail.yRot = Mth.sin(ageInTicks * 0.08F) * 0.12F;
        DroneRole role = entity.getRole();
        antenna.visible = role == DroneRole.SCOUT;
        cargo.visible = role == DroneRole.TRANSPORT;
        drill.visible = role == DroneRole.MINER;
        shield.visible = role == DroneRole.DEFENDER;
        repairArm.visible = role == DroneRole.REPAIR;
        builderArm.visible = role == DroneRole.BUILDER;
        drill.xRot = role == DroneRole.MINER ? Mth.sin(ageInTicks * 0.25F) * 0.25F : 0.0F;
        builderArm.xRot = role == DroneRole.BUILDER ? Mth.sin(ageInTicks * 0.18F) * 0.3F : 0.0F;
    }
}
