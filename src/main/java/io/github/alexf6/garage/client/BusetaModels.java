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
 * Buseta urbana hecha con cubos: carrocería teñible ({@code BODY}) y el resto ({@code TRIM}) con techo blanco, puerta
 * de cristal, letrero de ruta, barras y sillas. La textura la dibuja {@code tools/build_city_vehicles.py}, que conoce
 * los mismos recortes. Origen en el suelo ({@code y = 24}) y frente hacia {@code -Z}; todo cuelga de {@code chassis}
 * salvo las ruedas. El conjunto va {@link #SETBACK} px hacia atrás para que el conductor quede dentro de la caja de
 * colisión.
 */
final class BusetaModels {

    static final float MODEL_SCALE = 1.40F;

    static final ModelLayerLocation BODY = ModelKit.layer("buseta", "body");
    static final ModelLayerLocation TRIM = ModelKit.layer("buseta", "trim");
    static final ClientVehicles.ModelDef DEF = new ClientVehicles.ModelDef(BODY, TRIM, Part::new,
            BusetaModels::createBodyLayer, BusetaModels::createTrimLayer);

    private static final String CHASSIS = "chassis";
    private static final String STEERING_WHEEL = "steering_wheel";
    private static final String[] WHEELS = {"wheel_fl", "wheel_fr", "wheel_bl", "wheel_br"};
    private static final int FRONT_WHEELS = 2;
    private static final float SETBACK = 9.0F;
    private static final float FRONT_AXLE = -21.0F;
    private static final float REAR_AXLE = 21.0F;
    private static final float WHEEL_X = 12.6F;
    private static final float WHEEL_RADIUS = 6.0F;
    private static final float ROLL_AT_FULL_STEER = 0.06F;
    private static final float STEERING_WHEEL_RATIO = 1.8F;

    /** Módulos de 16 px en que se reparten los costados, del primero detrás de la puerta a la cola. */
    private static final int[] BAYS = {-28, -12, 4, 20};
    /** Centro de cada fila de sillas de pasajeros. */
    private static final int[] ROWS = {-17, -6, 5, 16, 27};
    private static final int DRIVER_Z = -29;

    private static final ModelKit.IdleVibration IDLE = new ModelKit.IdleVibration(0.8F, 0.003F, 1.7F, 0.05F, 0.3F);
    private static final ModelKit.OctagonWheel WHEEL_RING =
            new ModelKit.OctagonWheel(192, 121, 4.0F, WHEEL_RADIUS, 3.6F, 2.48F);

    private static PartDefinition chassis(MeshDefinition mesh) {
        return mesh.getRoot().addOrReplaceChild(CHASSIS, CubeListBuilder.create(), at(0, 24, SETBACK));
    }

    private static void add(PartDefinition parent, String name, CubeListBuilder box) {
        parent.addOrReplaceChild(name, box, PartPose.ZERO);
    }

    /** La misma pieza a los dos costados: {@code left} es el {@code x} de la izquierda y la otra va en espejo. */
    private static void addSides(PartDefinition parent, String name, CubeListBuilder box, float left, float width) {
        parent.addOrReplaceChild(name + "_l", box, at(left, 0, 0));
        parent.addOrReplaceChild(name + "_r", box, at(-left - width, 0, 0));
    }

    static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition chassis = chassis(mesh);

        // Frente y cola
        add(chassis, "front_panel", cube(123, 101).addBox(-15, -18, -40, 30, 13, 2));
        add(chassis, "front_header", cube(119, 137).addBox(-15, -35, -40, 30, 4, 2));
        add(chassis, "rear_panel", cube(188, 101).addBox(-15, -18, 36, 30, 13, 2));
        add(chassis, "rear_upper", cube(0, 101).addBox(-15, -35, 36, 30, 17, 2));

        // Costados: franja bajo las ventanas, faldones entre ruedas y cornisa
        for (int bay : BAYS) {
            addSides(chassis, "belt_" + bay, cube(58, 76).addBox(0, -20, bay, 2, 6, 16), 13, 2);
            addSides(chassis, "cornice_" + bay, cube(65, 101).addBox(0, -35, bay, 2, 3, 16), 13, 2);
        }
        addSides(chassis, "cornice_front", cube(95, 121).addBox(0, -35, -38, 2, 3, 10), 13, 2);
        addSides(chassis, "skirt_mid_a", cube(25, 76).addBox(0, -14, -14, 2, 9, 14), 13, 2);
        addSides(chassis, "skirt_mid_b", cube(25, 76).addBox(0, -14, 0, 2, 9, 14), 13, 2);
        addSides(chassis, "skirt_rear", cube(102, 101).addBox(0, -14, 28, 2, 9, 8), 13, 2);
        // Bajo la ventanilla del conductor; al otro lado va la puerta
        add(chassis, "driver_side", cube(210, 48).addBox(13, -20, -38, 2, 15, 10));

        return LayerDefinition.create(mesh, 256, 256);
    }

    static LayerDefinition createTrimLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition chassis = chassis(mesh);

        // Piso y techo, en tres tramos, y equipo de aire
        for (int i = 0; i < 3; i++) {
            int z = -38 + i * 25;
            int length = i == 2 ? 24 : 25;
            add(chassis, "floor_" + i, cube(0, 48).addBox(-13, -8, z, 26, 2, length));
            add(chassis, "roof_" + i, cube(103, 48).addBox(-14, -37, z, 28, 2, length));
        }
        add(chassis, "air_unit", cube(118, 76).addBox(-8, -40, 2, 16, 3, 18));

        // Pasos de rueda por dentro y borde negro por fuera
        for (float axle : new float[] {FRONT_AXLE, REAR_AXLE}) {
            String end = axle < 0 ? "front" : "rear";
            addSides(chassis, "well_" + end, cube(187, 76).addBox(0, -13.8F, axle - 7, 1, 6, 14), 8.5F, 1);
            addSides(chassis, "arch_" + end, cube(0, 121).addBox(0, -14.3F, axle - 7, 1, 1, 14), 14.3F, 1);
        }

        // Frente: letrero de ruta, parales, faros, rejilla, bómper, placa y espejos
        add(chassis, "route_sign", cube(184, 137).addBox(-11, -35.5F, -40.6F, 22, 5, 1));
        addSides(chassis, "pillar", cube(31, 121).addBox(0, -31, -40, 2, 13, 2), 13, 2);
        addSides(chassis, "headlight", cube(98, 147).addBox(0, -13, -40.6F, 5, 3, 1), 9, 5);
        add(chassis, "grille", cube(0, 147).addBox(-7, -13, -40.4F, 14, 4, 1));
        add(chassis, "front_bumper", cube(31, 147).addBox(-15.5F, -7, -41.5F, 31, 3, 2));
        add(chassis, "front_plate", cube(111, 147).addBox(-3, -8.5F, -41.8F, 6, 3, 1));
        addSides(chassis, "mirror_arm", cube(118, 0).addBox(0, -29, -40.5F, 3, 1, 1), 15, 3);
        addSides(chassis, "mirror", cube(61, 137).addBox(0, -29.5F, -41, 2, 6, 2), 18, 2);

        // Cola: luneta, pilotos, bómper y placa
        add(chassis, "rear_window", cube(145, 121).addBox(-11, -32, 37.3F, 22, 10, 1));
        addSides(chassis, "taillight", cube(70, 137).addBox(0, -17, 37.4F, 3, 7, 1), 11, 3);
        add(chassis, "rear_bumper", cube(31, 147).addBox(-15.5F, -7, 37.5F, 31, 3, 2));
        add(chassis, "rear_plate", cube(111, 147).addBox(-3, -11, 37.4F, 6, 3, 1));

        // Puesto del conductor
        add(chassis, "dash", cube(0, 137).addBox(-13, -19, -38, 26, 5, 4));
        chassis.addOrReplaceChild(STEERING_WHEEL, cube(79, 137).addBox(-3.5F, -3.5F, -0.5F, 7, 7, 1),
                PartPose.offsetAndRotation(8, -19, -33.5F, -0.6F, 0, 0));
        addSeat(chassis, "driver", 8, DRIVER_Z);

        // Sillas de dos en dos con pasillo, y barras para agarrarse
        for (int row : ROWS) {
            addSeat(chassis, "left_" + row, 8, row);
            addSeat(chassis, "right_" + row, -8, row);
        }
        for (int z : new int[] {-23, 0, 22}) {
            addSides(chassis, "pole_" + z, cube(118, 0).addBox(0, -35, z, 1, 27, 1), 2.5F, 1);
        }
        addSides(chassis, "handrail", cube(0, 0).addBox(0, -33, -23, 1, 1, 46), 2.4F, 1);

        // Los cristales al final: así se ve el interior a través de ellos
        for (int bay : BAYS) {
            addSides(chassis, "window_" + bay, cube(127, 0).addBox(0, -32, bay, 1, 12, 16), 13.7F, 1);
        }
        add(chassis, "driver_window", cube(95, 76).addBox(13.7F, -32, -38, 1, 12, 10));
        add(chassis, "door", cube(95, 0).addBox(-14.7F, -32, -38, 1, 27, 10));
        add(chassis, "windshield", cube(40, 121).addBox(-13, -31, -39.5F, 26, 13, 1));

        CubeListBuilder hubs = cube(0, 76)
                .addBox(2.05F, -6, -6, 0, 12, 12)
                .addBox(-2.05F, -6, -6, 0, 12, 12);
        for (int i = 0; i < WHEELS.length; i++) {
            float axle = i < FRONT_WHEELS ? FRONT_AXLE : REAR_AXLE;
            ModelKit.addOctagonWheel(root, WHEELS[i],
                    at(i % 2 == 0 ? WHEEL_X : -WHEEL_X, 24 - WHEEL_RADIUS, axle + SETBACK), WHEEL_RING, hubs);
        }
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void addSeat(PartDefinition chassis, String name, float x, float z) {
        PartDefinition seat = chassis.addOrReplaceChild("seat_" + name, CubeListBuilder.create(), at(x, 0, z));
        add(seat, "base", cube(96, 137).addBox(-3, -11, -2.5F, 6, 3, 5));
        add(seat, "cushion", cube(211, 121).addBox(-4.8F, -13, -4, 9.6F, 2, 8));
        add(seat, "back", cube(120, 121).addBox(-4.8F, -23, 3, 9.6F, 10, 2));
    }

    /** Suspensión y balanceo de la carrocería, ralentí, volante y ruedas. */
    static final class Part extends EntityModel<VehicleRenderState> {
        private final ModelPart chassis;
        private final ModelPart steeringWheel;
        private final ModelPart[] wheels;

        Part(ModelPart root) {
            super(root, RenderTypes::entityTranslucent);
            this.chassis = root.getChild(CHASSIS);
            this.steeringWheel = ModelKit.childOrNull(chassis, STEERING_WHEEL);
            this.wheels = ModelKit.wheels(root, WHEELS);
        }

        @Override
        public void setupAnim(VehicleRenderState state) {
            super.setupAnim(state);
            ModelKit.spinWheels(wheels, state.wheelRoll, state.steer, FRONT_WHEELS);
            if (steeringWheel != null) steeringWheel.zRot = -state.steer * STEERING_WHEEL_RATIO;
            ModelKit.moveChassis(chassis, state, IDLE, 0.3F, ROLL_AT_FULL_STEER, MODEL_SCALE);
        }
    }

    private BusetaModels() {}
}
