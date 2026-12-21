package com.h4rnf.autonomedrones.client;

import com.h4rnf.autonomedrones.AutonomousDrones;
import com.h4rnf.autonomedrones.entity.DroneEntity;
import com.h4rnf.autonomedrones.drone.DroneRole;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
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

    private final ModelPart root, chassis, camera, sensor, battery;
    private final ModelPart[] arms = new ModelPart[4];
    private final ModelPart[] rotors = new ModelPart[4];
    private final ModelPart cargo, drill, shield, repairTool, builderTool;

    public DroneModel(ModelPart root) {
        this.root = root;
        chassis = root.getChild("chassis");
        camera = chassis.getChild("camera");
        sensor = chassis.getChild("sensor");
        battery = chassis.getChild("battery");
        arms[0] = root.getChild("arm_front_left");
        arms[1] = root.getChild("arm_front_right");
        arms[2] = root.getChild("arm_back_left");
        arms[3] = root.getChild("arm_back_right");
        rotors[0] = root.getChild("rotor_front_left");
        rotors[1] = root.getChild("rotor_front_right");
        rotors[2] = root.getChild("rotor_back_left");
        rotors[3] = root.getChild("rotor_back_right");
        cargo = root.getChild("cargo_module");
        drill = root.getChild("drill_module");
        shield = root.getChild("defense_module");
        repairTool = root.getChild("repair_module");
        builderTool = root.getChild("builder_module");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition chassis = root.addOrReplaceChild("chassis",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -1.5F, -4.5F, 7.0F, 3.0F, 9.0F)
                        .texOffs(0, 13).addBox(-2.5F, -2.3F, -3.5F, 5.0F, 1.0F, 7.0F)
                        .texOffs(28, 0).addBox(-2.5F, -0.5F, -2.5F, 5.0F, 1.0F, 5.0F),
                PartPose.offset(0.0F, 18.0F, 0.0F));

        chassis.addOrReplaceChild("camera",
                CubeListBuilder.create().texOffs(28, 7)
                        .addBox(-1.5F, -1.0F, -1.0F, 3.0F, 2.0F, 1.5F),
                PartPose.offset(0.0F, 0.0F, -4.4F));
        chassis.addOrReplaceChild("sensor",
                CubeListBuilder.create().texOffs(28, 12)
                        .addBox(-1.0F, -3.0F, -1.0F, 2.0F, 1.5F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        chassis.addOrReplaceChild("battery",
                CubeListBuilder.create().texOffs(28, 17)
                        .addBox(-2.0F, 1.0F, -2.5F, 4.0F, 1.5F, 5.0F),
                PartPose.ZERO);

        String[] armNames = {"arm_front_left", "arm_front_right", "arm_back_left", "arm_back_right"};
        String[] rotorNames = {"rotor_front_left", "rotor_front_right", "rotor_back_left", "rotor_back_right"};
        float[][] positions = {{-5.0F, 17.0F, -3.5F}, {5.0F, 17.0F, -3.5F},
                {-5.0F, 17.0F, 3.5F}, {5.0F, 17.0F, 3.5F}};
        float[] rotations = {-0.55F, 0.55F, 0.55F, -0.55F};
        for (int i = 0; i < 4; i++) {
            root.addOrReplaceChild(armNames[i],
                    CubeListBuilder.create().texOffs(0, 23)
                            .addBox(-0.8F, -0.5F, -0.8F, 1.6F, 1.0F, 5.0F),
                    PartPose.offsetAndRotation(positions[i][0], positions[i][1], positions[i][2],
                            rotations[i], 0.0F, 0.0F));
            root.addOrReplaceChild(rotorNames[i],
                    CubeListBuilder.create().texOffs(16, 23)
                            .addBox(-2.5F, -0.35F, -0.45F, 5.0F, 0.7F, 0.9F)
                            .texOffs(16, 26).addBox(-0.45F, -0.35F, -2.5F, 0.9F, 0.7F, 5.0F),
                    PartPose.offset(positions[i][0] * 1.45F, 16.7F, positions[i][2] * 1.45F));
        }

        root.addOrReplaceChild("cargo_module",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F),
                PartPose.offset(0.0F, 22.0F, 0.0F));
        root.addOrReplaceChild("drill_module",
                CubeListBuilder.create().texOffs(40, 9)
                        .addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 4.0F)
                        .texOffs(48, 9).addBox(-0.5F, -3.0F, -4.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 18.0F, -3.0F));
        root.addOrReplaceChild("defense_module",
                CubeListBuilder.create().texOffs(40, 16)
                        .addBox(-0.5F, -3.0F, -0.5F, 1.0F, 6.0F, 1.0F)
                        .texOffs(44, 16).addBox(-2.0F, -2.0F, -0.5F, 4.0F, 4.0F, 1.0F),
                PartPose.offset(-5.0F, 18.0F, 0.0F));
        root.addOrReplaceChild("repair_module",
                CubeListBuilder.create().texOffs(40, 24)
                        .addBox(-0.5F, -3.5F, -0.5F, 1.0F, 7.0F, 1.0F)
                        .texOffs(44, 24).addBox(-2.0F, 2.0F, -1.0F, 4.0F, 1.0F, 2.0F),
                PartPose.offset(5.0F, 18.0F, 0.0F));
        root.addOrReplaceChild("builder_module",
                CubeListBuilder.create().texOffs(52, 16)
                        .addBox(-1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 4.0F)
                        .texOffs(52, 22).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 1.0F, 2.0F),
                PartPose.offset(5.0F, 18.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer,
                               int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    @Override
    public void setupAnim(DroneEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float spin = ageInTicks * 2.6F;
        for (int i = 0; i < rotors.length; i++) {
            rotors[i].yRot = (i % 2 == 0 ? spin : -spin);
        }
        chassis.xRot = Mth.sin(ageInTicks * 0.10F) * 0.025F;
        chassis.yRot = Mth.sin(ageInTicks * 0.07F) * 0.035F;
        camera.xRot = Mth.sin(ageInTicks * 0.08F) * 0.08F;
        sensor.visible = entity.getRole() == DroneRole.SCOUT;
        cargo.visible = entity.getRole() == DroneRole.TRANSPORT;
        drill.visible = entity.getRole() == DroneRole.MINER;
        shield.visible = entity.getRole() == DroneRole.DEFENDER;
        repairTool.visible = entity.getRole() == DroneRole.REPAIR;
        builderTool.visible = entity.getRole() == DroneRole.BUILDER;
        drill.xRot = drill.visible ? Mth.sin(ageInTicks * 0.35F) * 0.18F : 0.0F;
        repairTool.xRot = repairTool.visible ? Mth.sin(ageInTicks * 0.25F) * 0.12F : 0.0F;
        builderTool.xRot = builderTool.visible ? Mth.sin(ageInTicks * 0.22F) * 0.18F : 0.0F;
    }
}
