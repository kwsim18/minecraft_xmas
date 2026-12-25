package com.christmas.xmas.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Voxel sleigh model. Coordinates mirror the Bedrock geometry
 * (models/entity/flying_sleigh.geo.json) with model Y negated: in Java entity
 * model space higher Y is down, and the renderer flips Y back to world up.
 */
public class FlyingSleighModel extends EntityModel<FlyingSleighRenderState> {
    public FlyingSleighModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(
                "sleigh",
                CubeListBuilder.create()
                        .texOffs(2, 2).addBox(-6.0F, -9.0F, -10.0F, 12.0F, 4.0F, 20.0F)
                        .texOffs(68, 2).addBox(-6.0F, -11.0F, -12.0F, 12.0F, 2.0F, 2.0F)
                        .texOffs(98, 2).addBox(-6.0F, -15.0F, 8.0F, 12.0F, 6.0F, 2.0F)
                        .texOffs(2, 28).addBox(-5.0F, -10.0F, -8.0F, 10.0F, 1.0F, 16.0F)
                        .texOffs(56, 28).addBox(-7.0F, -11.0F, -9.0F, 1.0F, 2.0F, 18.0F)
                        .texOffs(56, 28).addBox(6.0F, -11.0F, -9.0F, 1.0F, 2.0F, 18.0F)
                        .texOffs(2, 50).addBox(-7.0F, -1.0F, -13.0F, 1.0F, 1.0F, 26.0F)
                        .texOffs(2, 50).addBox(6.0F, -1.0F, -13.0F, 1.0F, 1.0F, 26.0F)
                        .texOffs(58, 50).addBox(-7.0F, -5.0F, -9.0F, 1.0F, 4.0F, 1.0F)
                        .texOffs(58, 50).addBox(6.0F, -5.0F, -9.0F, 1.0F, 4.0F, 1.0F)
                        .texOffs(58, 50).addBox(-7.0F, -5.0F, 7.0F, 1.0F, 4.0F, 1.0F)
                        .texOffs(58, 50).addBox(6.0F, -5.0F, 7.0F, 1.0F, 4.0F, 1.0F),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }
}
