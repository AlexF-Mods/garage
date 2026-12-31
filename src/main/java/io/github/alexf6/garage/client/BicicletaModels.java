package io.github.alexf6.garage.client;

import static io.github.alexf6.garage.client.ModelKit.at;
import static io.github.alexf6.garage.client.ModelKit.cube;

import io.github.alexf6.garage.client.VehicleRenderer.VehicleRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/**
 * Bicicleta de paseo hecha con cubos: cuadro, horquilla y guardabarros teñibles ({@code BODY}); ruedas de radios,
 * canasta de mimbre, sillín, manubrio y pedales ({@code TRIM}). Los tubos del cuadro son prismas inclinados entre dos
 * puntos (ver {@link #tube}). La textura la dibuja {@code tools/build_city_vehicles.py}. Origen en el suelo y frente
 * hacia {@code -Z}.
 */
final class BicicletaModels {

    static final float MODEL_SCALE = 0.60F;

    static final ModelLayerLocation BODY = ModelKit.layer("bicicleta", "body");
    static final ModelLayerLocation TRIM = ModelKit.layer("bicicleta", "trim");
    static final ClientVehicles.ModelDef DEF = new ClientVehicles.ModelDef(BODY, TRIM, Part::new,
            BicicletaModels::createBodyLayer, BicicletaModels::createTrimLayer);

    private static final String LEAN_ROOT = "lean_root";
    private static final String STEERING = "steering";
    private static final String FRONT_WHEEL = "front_wheel";
    private static final String REAR_WHEEL = "rear_wheel";
    private static final String CRANK = "crank";

    private static final float AXLE_Y = -9.4F;
    private static final float FRONT_AXLE_Z = -15.0F;
    private static final float REAR_AXLE_Z = 14.0F;
    /** Eje de la dirección: la horquilla, el manubrio, la canasta y la rueda delantera giran sobre él. */
    private static final float HEAD_Y = -21.0F;
    private static final float HEAD_Z = -10.5F;
    private static final float CRANK_Y = -8.0F;
    private static final float CRANK_Z = 1.0F;
    /** Media vuelta de pedal por vuelta de rueda: al ser simétricos, no se nota cuando el giro vuelve a empezar. */
    private static final float CRANK_RATIO = 0.5F;

    private static final ModelKit.OctagonWheel WHEEL_RING =
            new ModelKit.OctagonWheel(0, 37, 1.5F, 9.0F, 7.9F, 3.73F);

    private static PartDefinition leanRoot(MeshDefinition mesh) {
        return mesh.getRoot().addOrReplaceChild(LEAN_ROOT, CubeListBuilder.create(), at(0, 24, 0));
    }

    private static PartDefinition steering(PartDefinition leanRoot) {
        return leanRoot.addOrReplaceChild(STEERING, CubeListBuilder.create(), at(0, HEAD_Y, HEAD_Z));
    }

    /** Tubo de sección cuadrada {@code thick} que va del punto (y1, z1) al (y2, z2) en el plano {@code x}. */
    private static void tube(PartDefinition parent, String name, CubeListBuilder skin, float x, float thick,
                             float y1, float z1, float y2, float z2) {
        float dy = y2 - y1;
        float dz = z2 - z1;
        float length = (float) Math.sqrt(dy * dy + dz * dz);
        parent.addOrReplaceChild(name, skin.addBox(-thick / 2, -thick / 2, 0, thick, thick, length),
                PartPose.offsetAndRotation(x, y1, z1, (float) Math.atan2(-dy, dz), 0, 0));
    }

    static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = leanRoot(mesh);

        tube(root, "head_tube", cube(38, 0), 0, 1.7F, -23.5F, -10.9F, -17.0F, -9.9F);
        tube(root, "top_tube", cube(38, 0), 0, 1.3F, -21.0F, -10.5F, -19.0F, 4.4F);
        tube(root, "down_tube", cube(38, 0), 0, 1.5F, -18.0F, -10.2F, CRANK_Y, CRANK_Z);
        tube(root, "seat_tube", cube(38, 0), 0, 1.4F, CRANK_Y, CRANK_Z, -21.5F, 5.2F);
        for (int side = -1; side <= 1; side += 2) {
            tube(root, "chain_stay_" + side, cube(38, 0), side * 1.5F, 0.8F, CRANK_Y, CRANK_Z, AXLE_Y, REAR_AXLE_Z);
            tube(root, "seat_stay_" + side, cube(38, 0), side * 1.4F, 0.7F, -18.8F, 4.4F, AXLE_Y, REAR_AXLE_Z);
        }
        // Guardabarros trasero, en tres tramos alrededor de la rueda
        tube(root, "rear_fender_a", cube(38, 0), 0, 2.4F, -14.5F, 5.0F, -19.3F, 8.8F);
        tube(root, "rear_fender_b", cube(38, 0), 0, 2.3F, -19.3F, 8.8F, -20.4F, 14.5F);
        tube(root, "rear_fender_c", cube(38, 0), 0, 2.4F, -20.4F, 14.5F, -18.0F, 20.0F);

        PartDefinition steering = steering(root);
        for (int side = -1; side <= 1; side += 2) {
            tube(steering, "fork_" + side, cube(38, 0), side * 1.4F, 0.9F, 3.6F, 0.4F, AXLE_Y - HEAD_Y, FRONT_AXLE_Z - HEAD_Z);
        }
        steering.addOrReplaceChild("fork_crown", cube(38, 0).addBox(-1.9F, 2.8F, -0.6F, 3.8F, 1.2F, 1.8F), PartPose.ZERO);
        tube(steering, "front_fender_a", cube(38, 0), 0, 2.4F, 1.0F, -1.6F, 0.7F, -6.2F);
        tube(steering, "front_fender_b", cube(38, 0), 0, 2.3F, 0.7F, -6.2F, 3.4F, -11.0F);
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition createTrimLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = leanRoot(mesh);

        // Tija, sillín de cuero, parrilla trasera y luz
        tube(root, "seat_post", cube(81, 0), 0, 1.0F, -21.0F, 5.1F, -24.0F, 6.0F);
        root.addOrReplaceChild("saddle", cube(36, 54).addBox(-2.5F, -25.2F, 4.0F, 5, 2, 5), PartPose.ZERO);
        root.addOrReplaceChild("saddle_nose", cube(57, 54).addBox(-1.2F, -25.0F, 0.5F, 2.4F, 1.5F, 4), PartPose.ZERO);
        root.addOrReplaceChild("rack", cube(82, 37).addBox(-3, -22.6F, 9, 6, 0.8F, 10), PartPose.ZERO);
        for (int side = -1; side <= 1; side += 2) {
            tube(root, "rack_stay_" + side, cube(81, 0), side * 2.4F, 0.6F, -22, 16.5F, AXLE_Y, REAR_AXLE_Z);
        }
        root.addOrReplaceChild("rear_light", cube(112, 54).addBox(-1, -20.6F, 19.4F, 2, 2, 1), PartPose.ZERO);

        // Pedales: plato, bielas opuestas y pedal en cada punta
        PartDefinition crank = root.addOrReplaceChild(CRANK, cube(115, 37)
                .addBox(1.9F, -2.5F, -2.5F, 0.3F, 5, 5), at(0, CRANK_Y, CRANK_Z));
        crank.addOrReplaceChild("arms", cube(81, 0)
                .addBox(2.3F, 0, -0.5F, 0.8F, 5, 1)
                .addBox(-3.1F, -5, -0.5F, 0.8F, 5, 1)
                .addBox(-2.4F, -0.5F, -0.5F, 4.8F, 1, 1), PartPose.ZERO);
        crank.addOrReplaceChild("pedals", cube(84, 54)
                .addBox(3.1F, 4.3F, -1.2F, 3, 1, 2.4F)
                .addBox(-6.1F, -5.3F, -1.2F, 3, 1, 2.4F), PartPose.ZERO);
        root.addOrReplaceChild("chain", cube(21, 37)
                .addBox(1.95F, -11.2F, 1.0F, 0.2F, 0.7F, 13)
                .addBox(1.95F, -7.4F, 1.0F, 0.2F, 0.7F, 13), PartPose.ZERO);

        CubeListBuilder spokes = cube(0, 0).addBox(-0.1F, -9, -9, 0.2F, 18, 18);
        CubeListBuilder hub = cube(81, 0).addBox(-1.4F, -1, -1, 2.8F, 2, 2);
        ModelKit.addOctagonWheel(root, REAR_WHEEL, at(0, AXLE_Y, REAR_AXLE_Z), WHEEL_RING, spokes);
        root.getChild(REAR_WHEEL).addOrReplaceChild("hub", hub, PartPose.ZERO);

        // Todo lo que gira con el manubrio
        PartDefinition steering = steering(root);
        ModelKit.addOctagonWheel(steering, FRONT_WHEEL, at(0, AXLE_Y - HEAD_Y, FRONT_AXLE_Z - HEAD_Z), WHEEL_RING, spokes);
        steering.getChild(FRONT_WHEEL).addOrReplaceChild("hub", hub, PartPose.ZERO);
        tube(steering, "stem", cube(81, 0), 0, 1.1F, -2.0F, -0.3F, -7.5F, -1.2F);
        steering.addOrReplaceChild("bar", cube(0, 64).addBox(-7, -8, -1.6F, 14, 1, 1), PartPose.ZERO);
        for (int side = -1; side <= 1; side += 2) {
            tube(steering, "bar_end_" + side, cube(81, 0), side * 7.2F, 1.0F, -7.5F, -1.4F, -7.2F, 1.4F);
            tube(steering, "grip_" + side, cube(71, 54), side * 7.2F, 1.4F, -7.2F, 1.2F, -6.9F, 5.0F);
        }
        steering.addOrReplaceChild("bell", cube(96, 54).addBox(3.5F, -9.3F, -1.9F, 1.6F, 1.6F, 1.6F), PartPose.ZERO);
        steering.addOrReplaceChild("basket", cube(49, 37).addBox(-4.5F, -7, -10, 9, 7, 7), PartPose.ZERO);
        steering.addOrReplaceChild("basket_rim", cube(0, 54).addBox(-4.8F, -7.6F, -10.3F, 9.6F, 1, 7.6F), PartPose.ZERO);
        steering.addOrReplaceChild("headlight", cube(104, 54).addBox(-1, -5, -11.2F, 2, 2, 1.2F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    /** Ruedas, pedales, giro del manubrio e inclinación en las curvas. */
    static final class Part extends EntityModel<VehicleRenderState> {
        private final ModelPart leanRoot;
        private final ModelPart steering;
        private final ModelPart frontWheel;
        private final ModelPart rearWheel;
        private final ModelPart crank;

        Part(ModelPart root) {
            super(root, RenderTypes::entityCutoutCull);
            this.leanRoot = root.getChild(LEAN_ROOT);
            this.steering = leanRoot.getChild(STEERING);
            this.frontWheel = ModelKit.childOrNull(steering, FRONT_WHEEL);
            this.rearWheel = ModelKit.childOrNull(leanRoot, REAR_WHEEL);
            this.crank = ModelKit.childOrNull(leanRoot, CRANK);
        }

        @Override
        public void setupAnim(VehicleRenderState state) {
            super.setupAnim(state);
            leanRoot.zRot = state.lean;
            steering.yRot = state.steer;
            if (frontWheel != null) frontWheel.xRot = state.wheelRoll;
            if (rearWheel != null) rearWheel.xRot = state.wheelRoll;
            if (crank != null) crank.xRot = state.wheelRoll * CRANK_RATIO;
        }
    }

    private BicicletaModels() {}
}
