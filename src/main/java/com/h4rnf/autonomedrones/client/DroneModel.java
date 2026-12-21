package com.h4rnf.autonomedrones.client;

import com.h4rnf.autonomedrones.AutonomousDrones;
import com.h4rnf.autonomedrones.entity.DroneEntity;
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

    public DroneModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body");
        eye = body.getChild("eye");
        leftRotor = root.getChild("left_rotor");
        rightRotor = root.getChild("right_rotor");
        tail = root.getChild("tail");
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
    }
}
