package io.github.alexf6.garage.client;

import static io.github.alexf6.garage.client.ModelKit.cube;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;

/** Taxi: el modelo del {@link TwingoModels Twingo} con el letrero en el techo; el damero de la puerta va en la textura. */
final class TaxiModels {

    static final float MODEL_SCALE = TwingoModels.MODEL_SCALE;

    static final ModelLayerLocation BODY = ModelKit.layer("taxi", "body");
    static final ModelLayerLocation TRIM = ModelKit.layer("taxi", "trim");
    static final ClientVehicles.ModelDef DEF = new ClientVehicles.ModelDef(BODY, TRIM, TwingoModels.Part::new,
            TwingoModels::createBodyLayer, TaxiModels::createTrimLayer);

    private static LayerDefinition createTrimLayer() {
        MeshDefinition mesh = TwingoModels.trimMesh();
        mesh.getRoot().getChild(TwingoModels.CHASSIS).addOrReplaceChild("roof_sign", cube(100, 236)
                .addBox(-9.0F, -48.0F, -4.0F, 18, 5, 6), PartPose.ZERO);
        return LayerDefinition.create(mesh, 256, 256);
    }

    private TaxiModels() {}
}
