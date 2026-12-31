package io.github.alexf6.garage;

import io.github.alexf6.garage.config.GarageConfig;
import io.github.alexf6.garage.network.SyncedTunings;
import io.github.alexf6.garage.physics.VehicleAnimation;
import io.github.alexf6.garage.physics.VehicleInput;
import io.github.alexf6.garage.physics.VehicleMath;
import io.github.alexf6.garage.physics.VehiclePhysics;
import io.github.alexf6.garage.physics.VehicleTuning;
import io.github.alexf6.garage.upgrade.ModUpgrades;
import io.github.alexf6.garage.upgrade.UpgradeItem;
import io.github.alexf6.garage.upgrade.UpgradeSet;
import io.github.alexf6.garage.upgrade.VehicleUpgrade;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Vehículo motorizado: una sola clase para todos los vehículos del mod, del Yipao a la bicicleta; lo que cambia de uno a otro lo dicta su {@link VehicleSpec}. Sigue el patrón del bote vanilla: el
 * cliente del conductor calcula la física y el servidor recibe la posición; el combustible y el color viven en el
 * servidor y se sincronizan.
 */
public class MotorVehicleEntity extends ChestVehicleEntity {

    private static final int RADIO_MESSAGE_TICKS = 60; // lo que dura el nombre de la pista en la action bar
    private static final int FUEL_HUD_INTERVAL = 40; // la action bar dura ~3 s; se reenvía antes o si cambia
    private static final double DEFAULT_GRAVITY = 0.08; // bloques/tick²
    private static final float STEP_HEIGHT = 1.0F; // sube bloques completos sin saltar
    private static final float WATERCRAFT_STEP_HEIGHT = 0.25F;
    private static final double WATERCRAFT_DRAFT = 0.18; // bloques sumergidos en reposo sobre el agua
    private static final int INTERPOLATION_STEPS = 3;
    private static final int PARKED_DRIVE_INTERVAL = 10; // ticks entre comprobaciones de un vehículo aparcado
    private static final float PEDAL_EXHAUSTION = 0.015F; // por tick; correr gasta 0,028
    private static final Identifier CAMERA_MODIFIER = Identifier.fromNamespaceAndPath(GarageMod.MOD_ID, "long_vehicle");
    private static final double PARKED_MOTION_SQR = 1.0e-6; // (bloques/tick)²

    private static final EntityDataAccessor<Integer> DATA_FUEL =
            SynchedEntityData.defineId(MotorVehicleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_COLOR =
            SynchedEntityData.defineId(MotorVehicleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> DATA_RADIO_TRACK =
            SynchedEntityData.defineId(MotorVehicleEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> DATA_UPGRADES =
            SynchedEntityData.defineId(MotorVehicleEntity.class, EntityDataSerializers.INT);

    private final VehicleSpec spec;
    private final RunOverPusher runOverPusher = new RunOverPusher();

    private VehicleInput input = VehicleInput.NONE;
    private double steerAngle; // ángulo real de dirección (solo en quien simula)
    private float deltaRotation;
    private int lastFuelPercent = -1;
    private int fuelHudPausedUntil; // tick hasta el que el combustible no pisa el mensaje de la radio
    private int hornCooldown;
    private VehicleTuning baseTuning; // manejo de fábrica con el que se calculó upgradedTuning
    private int tuningMask;
    private VehicleTuning upgradedTuning;

    private final VehicleAnimation animation;
    private double forwardSpeed; // observada (bloques/tick); la usan el sonido, la animación y el empuje

    public MotorVehicleEntity(EntityType<? extends MotorVehicleEntity> type, Level level, VehicleSpec spec) {
        super(type, level, spec.containerRows());
        this.spec = spec;
        this.animation = new VehicleAnimation(spec.wheelRadius(), spec.leanPerSteer());
        // Los datos sincronizados se definen en el constructor de Entity, antes de que exista el spec
        this.entityData.set(DATA_COLOR, spec.defaultColor());
    }

    public VehicleSpec spec() {
        return spec;
    }

    /** Manejo de este vehículo con sus mejoras. Se pide varias veces por tick: solo se recalcula si algo cambió. */
    public VehicleTuning tuning() {
        VehicleTuning base = factoryTuning();
        int mask = this.entityData.get(DATA_UPGRADES);
        if (base != baseTuning || mask != tuningMask) {
            baseTuning = base;
            tuningMask = mask;
            upgradedTuning = new UpgradeSet(mask).apply(base);
        }
        return upgradedTuning;
    }

    /** Manejo sin mejoras; en el cliente manda el del servidor al que está conectado, si lo envió. */
    private VehicleTuning factoryTuning() {
        if (level().isClientSide()) {
            VehicleTuning synced = SyncedTunings.get(spec.id());
            if (synced != null) return synced;
        }
        return spec.tuning().get();
    }

    public int defaultColor() {
        return spec.defaultColor();
    }

    /** Velocidad observada como fracción de la máxima, en [0, 1]. */
    public double speedRatio() {
        return VehicleMath.speedRatio(forwardSpeed, tuning().maxSpeed());
    }

    // --- Datos sincronizados -------------------------------------------------------------

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FUEL, 0);
        builder.define(DATA_COLOR, 0); // el color de verdad lo fija el constructor, cuando ya hay spec
        builder.define(DATA_RADIO_TRACK, (byte) 0);
        builder.define(DATA_UPGRADES, 0);
    }

    public int getFuel() {
        return this.entityData.get(DATA_FUEL);
    }

    public void setFuel(int fuel) {
        this.entityData.set(DATA_FUEL, Mth.clamp(fuel, 0, maxFuel()));
    }

    /** Capacidad del tanque en ticks de acelerador; sale de la config, así que solo vale en el servidor. */
    private int maxFuel() {
        return getUpgrades().maxFuel(GarageConfig.get().maxFuel());
    }

    public UpgradeSet getUpgrades() {
        return new UpgradeSet(this.entityData.get(DATA_UPGRADES));
    }

    public void setUpgrades(UpgradeSet upgrades) {
        this.entityData.set(DATA_UPGRADES, upgrades.mask());
        setContainerRows(upgrades.rows(spec.containerRows()));
    }

    public int getColor() {
        return this.entityData.get(DATA_COLOR);
    }

    public void setColor(int rgb) {
        this.entityData.set(DATA_COLOR, rgb & 0xFFFFFF);
    }

    /** Máximo de pistas soportado por {@link #DATA_RADIO_TRACK} (almacenado en {@code byte}). */
    public static final int MAX_RADIO_TRACKS = 127;

    /** Pista de radio activa ({@code 0} = apagada, {@code 1..N} = pista); solo aplica si {@link VehicleSpec#hasRadio()}. */
    public int getRadioTrack() {
        return this.entityData.get(DATA_RADIO_TRACK);
    }

    public void setRadioTrack(int track) {
        int max = spec != null && spec.hasRadio() ? MAX_RADIO_TRACKS : 0;
        this.entityData.set(DATA_RADIO_TRACK, (byte) Mth.clamp(track, 0, max));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (!getUpgrades().isEmpty()) output.store("Upgrades", ModUpgrades.CODEC, getUpgrades());
        output.putInt("Fuel", getFuel());
        output.putInt("Color", getColor());
        if (spec.hasRadio()) output.putInt("RadioTrack", getRadioTrack());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        // Antes que el baúl y el combustible: deciden cuánto cabe en cada uno
        setUpgrades(input.read("Upgrades", ModUpgrades.CODEC).orElse(UpgradeSet.NONE));
        super.readAdditionalSaveData(input);
        setFuel(input.getIntOr("Fuel", 0));
        setColor(input.getIntOr("Color", defaultColor()));
        setRadioTrack(input.getIntOr("RadioTrack", 0));
    }

    // --- Entrada del conductor (la fija el cliente, ver GarageClient) ------------------------

    public void setInput(VehicleInput input) {
        this.input = input;
    }

    // --- Tick y física ---------------------------------------------------------------------

    @Override
    public void tick() {
        if (getHurtTime() > 0) setHurtTime(getHurtTime() - 1);
        if (getDamage() > 0.0F) setDamage(getDamage() - 1.0F);
        if (hornCooldown > 0) hornCooldown--;

        super.tick();

        LivingEntity driver = getControllingPassenger();
        if (isLocalInstanceAuthoritative()) {
            if (driver == null) input = VehicleInput.NONE;
            // Aparcado y quieto: basta comprobar el suelo cada medio segundo en vez de cada tick
            if (!isParked(driver) || this.tickCount % PARKED_DRIVE_INTERVAL == 0) drive();
        } else if (level().isClientSide()) {
            // Sin autoridad local en el cliente (sin conductor), el servidor dicta la posición:
            // limpiar deltaMovement evita que al volver a subir arranque con la velocidad congelada anterior.
            setDeltaMovement(Vec3.ZERO);
        }
        // Después de moverse: si no, en el cliente del conductor el giro y la distancia del tick valen 0
        deltaRotation = Mth.wrapDegrees(getYRot() - this.yRotO);
        observeMotion();

        if (level() instanceof ServerLevel serverLevel) {
            serverTick(serverLevel, driver);
        }
    }

    /** Sin conductor, apoyado en el suelo y sin moverse: no hay física que calcular salvo que le quiten el suelo. */
    private boolean isParked(LivingEntity driver) {
        return driver == null && onGround() && getDeltaMovement().lengthSqr() < PARKED_MOTION_SQR;
    }

    private void drive() {
        VehicleTuning tuning = tuning();
        Vec3 motion = getDeltaMovement();
        boolean onGround = onGround();
        boolean watercraft = spec.watercraft();
        double waterY = watercraft ? findWaterSurfaceY() : Double.NaN;
        boolean inWater = isInWater() || !Double.isNaN(waterY);

        // Primero gira con la velocidad que traía; luego la velocidad se descompone en el rumbo nuevo, así
        // lo que el vehículo no alcanzó a girar queda como velocidad lateral (derrape) y las llantas/casco la absorben
        double speed = VehicleMath.forwardOf(motion.x, motion.z, getYRot());
        steerAngle = VehiclePhysics.nextSteer(steerAngle, input, speed, tuning);
        float yawStep = VehiclePhysics.yawDelta(speed, steerAngle, (watercraft ? inWater : onGround) && input.brake(), tuning);
        yawStep = VehicleMath.directYaw(yawStep, speed, watercraft ? inWater : onGround, input.steering(), spec.directTurnRate());
        setYRot(getYRot() + yawStep);

        double yawRad = Math.toRadians(getYRot());
        double sin = Math.sin(yawRad);
        double cos = Math.cos(yawRad);
        double forward = -motion.x * sin + motion.z * cos;
        double lateral = motion.x * cos + motion.z * sin;
        forward = VehiclePhysics.nextSpeed(forward, input, hasPower(), onGround, inWater, watercraft, tuning);
        lateral = VehiclePhysics.nextLateral(lateral, input, onGround, inWater, watercraft, tuning);

        double buoyVy = watercraft ? VehicleMath.buoyancyVy(motion.y, waterY, getY(), WATERCRAFT_DRAFT) : Double.NaN;
        boolean floating = !Double.isNaN(buoyVy);
        double vy = floating ? buoyVy : (inWater && !watercraft ? -0.04 : motion.y);
        setDeltaMovement(-sin * forward + cos * lateral, vy, cos * forward + sin * lateral);
        if (!floating) applyGravity();
        move(MoverType.SELF, getDeltaMovement());
    }

    /** Altura más alta de la superficie de agua que toca la quilla, o {@code NaN} si no hay agua bajo el casco. */
    private double findWaterSurfaceY() {
        AABB box = getBoundingBox();
        int minX = Mth.floor(box.minX);
        int maxX = Mth.floor(box.maxX);
        int minY = Mth.floor(box.minY);
        int maxY = Mth.floor(box.minY + 0.8);
        int minZ = Mth.floor(box.minZ);
        int maxZ = Mth.floor(box.maxZ);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        double highest = Double.NaN;
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    pos.set(x, y, z);
                    FluidState fluid = level().getFluidState(pos);
                    if (fluid.is(FluidTags.WATER)) {
                        double surface = y + fluid.getHeight(level(), pos);
                        if (Double.isNaN(highest) || surface > highest) highest = surface;
                    }
                }
            }
        }
        return highest;
    }

    /**
     * Velocidad observada a partir del movimiento real (sirve igual en el conductor, en otros jugadores y con
     * interpolación). En el cliente además anima las ruedas, la dirección, la suspensión y la inclinación.
     */
    private void observeMotion() {
        double forward = VehicleMath.forwardOf(getX() - this.xo, getZ() - this.zo, getYRot());
        double longAccel = forward - this.forwardSpeed;
        this.forwardSpeed = forward;
        if (level().isClientSide()) {
            animation.tick(forward, longAccel, deltaRotation, getY() - this.yo, tuning());
        }
    }

    /** Estado de animación visual (ruedas, dirección, inclinación y suspensión); solo avanza en el cliente. */
    public VehicleAnimation animation() {
        return this.animation;
    }

    public double getForwardSpeed() {
        return this.forwardSpeed;
    }

    public boolean isEngineRunning() {
        return getControllingPassenger() != null && hasPower();
    }

    /** Si puede acelerar: le queda combustible, o no lo necesita. */
    private boolean hasPower() {
        return !spec.motorized() || getFuel() > 0;
    }

    private void serverTick(ServerLevel level, LivingEntity driver) {
        runOverPusher.tick(level, this, driver);
        if (spec.motorized()) {
            tickFuel(driver);
        } else {
            tickPedals(driver);
        }
    }

    /** Gasta combustible mientras el conductor acelera o retrocede y le muestra el nivel. */
    private void tickFuel(LivingEntity driver) {
        if (!(driver instanceof ServerPlayer player)) {
            lastFuelPercent = -1;
            return;
        }

        Input keys = player.getLastClientInput();
        if (getFuel() > 0 && (keys.forward() || keys.backward())) {
            setFuel(getFuel() - 1);
        }

        if (this.tickCount < fuelHudPausedUntil) return;

        // Solo manda paquete si cambia el porcentaje o antes de que se borre la action bar
        int percent = VehicleMath.fuelPercent(getFuel(), maxFuel());
        if (percent != lastFuelPercent || this.tickCount % FUEL_HUD_INTERVAL == 0) {
            lastFuelPercent = percent;
            player.sendSystemMessage(Component.translatable("message.garage.fuel", percent), true);
        }
    }

    /** Pedalear cansa, pero menos que correr la misma distancia. */
    private static void tickPedals(LivingEntity driver) {
        if (!(driver instanceof ServerPlayer player)) return;
        Input keys = player.getLastClientInput();
        if (keys.forward() || keys.backward()) player.causeFoodExhaustion(PEDAL_EXHAUSTION);
    }

    @Override
    protected double getDefaultGravity() {
        return DEFAULT_GRAVITY;
    }

    /** El vehículo amortigua las caídas: vanilla pasaría el golpe a los pasajeros (propagateFallToPassengers). */
    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public float maxUpStep() {
        return spec != null && spec.watercraft() ? WATERCRAFT_STEP_HEIGHT : STEP_HEIGHT;
    }

    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.EVENTS;
    }

    @Override
    protected InterpolationHandler createInterpolationHandler() {
        return LinearInterpolationHandler.create(this, INTERPOLATION_STEPS);
    }

    // --- Colisión y golpes (igual que el bote) -----------------------------------------------

    @Override
    public boolean canCollideWith(Entity other) {
        return AbstractBoat.canVehicleCollide(this, other);
    }

    @Override
    public boolean canBeCollidedWith(Entity other) {
        return true;
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    @Override
    public void push(Entity other) {
        if (!level().isClientSide()
                && !other.isPassenger()
                && getControllingPassenger() != null
                && spec.mobsCanBoard()
                && canAddPassenger(other)
                && Math.abs(forwardSpeed) < GarageConfig.get().runOver().pushSpeed()
                && other instanceof LivingEntity
                && !(other instanceof Player)
                && !other.isInWater()
                && other.getBbWidth() < getBbWidth()) {
            other.startRiding(this);
            return;
        }
        super.push(other);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public void animateHurt(float yaw) {
        setHurtDir(-getHurtDir());
        setHurtTime(10);
        setDamage(getDamage() * 11.0F);
    }

    @Override
    protected Item getDropItem() {
        return ModVehicles.item(spec);
    }

    @Override
    public ItemStack getPickResult() {
        return ModVehicles.stack(spec, getColor(), getUpgrades());
    }

    /** Igual que VehicleEntity.destroy, pero el item soltado conserva el color y las mejoras. */
    @Override
    public void destroy(ServerLevel level, Item item) {
        // El override de vanilla pide el ítem, pero aquí siempre es getDropItem(): el ítem sale del spec
        kill(level);
        if (level.getGameRules().get(GameRules.ENTITY_DROPS)) {
            ItemStack stack = ModVehicles.stack(spec, getColor(), getUpgrades());
            stack.set(DataComponents.CUSTOM_NAME, getCustomName());
            spawnAtLocation(level, stack);
        }
    }

    @Override
    public void destroy(ServerLevel level, DamageSource source) {
        destroy(level, getDropItem());
        chestVehicleDestroyed(source, level, this);
    }

    // --- Interacciones: mejoras, combustible, tinte, baúl y subir ---------------------------------------

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 hit) {
        if (player.isSecondaryUseActive()) {
            InteractionResult result = interactWithContainerVehicle(player);
            if (result.consumesAction()) gameEvent(GameEvent.CONTAINER_OPEN, player);
            return result;
        }

        ItemStack held = player.getItemInHand(hand);

        if (held.getItem() instanceof UpgradeItem item) return install(item.upgrade(), held, player);

        if (spec.motorized() && held.is(ItemTags.FURNACE_MINECART_FUEL)) {
            // El tope del tanque es de la config del servidor: el cliente no lo adivina, solo balancea el brazo
            if (level().isClientSide()) return InteractionResult.SUCCESS;
            if (getFuel() >= maxFuel()) return InteractionResult.PASS;
            setFuel(getFuel() + GarageConfig.get().fuelPerItem());
            held.consume(1, player);
            level().playSound(null, getX(), getY(), getZ(),
                    SoundEvents.FIRECHARGE_USE, SoundSource.NEUTRAL, 0.8F, 1.0F);
            return InteractionResult.SUCCESS;
        }

        DyeColor dye = held.get(DataComponents.DYE);
        if (dye != null) {
            int rgb = dye.getTextureDiffuseColor() & 0xFFFFFF;
            if (rgb == getColor()) return InteractionResult.PASS;
            if (!level().isClientSide()) {
                setColor(rgb);
                held.consume(1, player);
                level().playSound(null, getX(), getY(), getZ(),
                        SoundEvents.DYE_USE, SoundSource.NEUTRAL, 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }

        if (!canAddPassenger(player)) return InteractionResult.PASS;
        if (level().isClientSide()) return InteractionResult.SUCCESS;
        return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    /** Monta una mejora y la gasta. Si no sirve o ya está puesta, avisa y la deja en la mano. */
    private InteractionResult install(VehicleUpgrade upgrade, ItemStack held, Player player) {
        if (!(level() instanceof ServerLevel level) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }
        Component name = held.getItemName();
        String problem = getUpgrades().has(upgrade) ? "repeated"
                : !upgrade.fits(spec.containerRows(), spec.watercraft(), spec.motorized()) ? "useless" : null;
        if (problem != null) {
            serverPlayer.sendSystemMessage(Component.translatable("message.garage.upgrade." + problem, name), true);
            return InteractionResult.FAIL;
        }
        setUpgrades(getUpgrades().with(upgrade));
        held.consume(1, player);
        serverPlayer.sendSystemMessage(Component.translatable("message.garage.upgrade.installed", name), true);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.SMITHING_TABLE_USE, SoundSource.NEUTRAL, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY(0.5), getZ(), 16,
                getBbWidth() * 0.4, getBbHeight() * 0.3, getBbWidth() * 0.4, 0.0);
        GarageAchievements.award(serverPlayer, "upgrade");
        if (getUpgrades().isComplete(spec.containerRows(), spec.watercraft(), spec.motorized())) {
            GarageAchievements.award(serverPlayer, "fully_upgraded");
        }
        return InteractionResult.SUCCESS;
    }

    // --- Asientos --------------------------------------------------------------------------

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().size() < spec.seats().size();
    }

    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player player ? player : null;
    }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        if (passenger instanceof ServerPlayer player) moveCameraBack(player);
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (passenger instanceof ServerPlayer player) {
            AttributeInstance camera = player.getAttribute(Attributes.CAMERA_DISTANCE);
            if (camera != null) camera.removeModifier(CAMERA_MODIFIER);
        }
    }

    /** Aleja la cámara exterior en los vehículos largos; el modificador es transitorio y no se guarda con el jugador. */
    private void moveCameraBack(ServerPlayer player) {
        List<Vec3> seats = spec().seats();
        double extra = VehicleMath.extraCameraDistance(seats.getFirst().z, seats.getLast().z);
        AttributeInstance camera = player.getAttribute(Attributes.CAMERA_DISTANCE);
        if (extra <= 0 || camera == null) return;
        camera.addOrUpdateTransientModifier(
                new AttributeModifier(CAMERA_MODIFIER, extra, AttributeModifier.Operation.ADD_VALUE));
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction move) {
        super.positionRider(passenger, move);
        if (passenger instanceof LivingEntity) {
            // El pasajero gira junto con el vehículo, pero puede mirar alrededor
            passenger.setYRot(passenger.getYRot() + deltaRotation);
            passenger.setYHeadRot(passenger.getYHeadRot() + deltaRotation);
            clampRotation(passenger);
        }
    }

    @Override
    public void onPassengerTurned(Entity passenger) {
        clampRotation(passenger);
    }

    private void clampRotation(Entity passenger) {
        passenger.setYBodyRot(getYRot());
        float limit = spec.headTurnLimit();
        float diff = Mth.wrapDegrees(passenger.getYRot() - getYRot());
        float clamped = Mth.clamp(diff, -limit, limit);
        passenger.yRotO += clamped - diff;
        passenger.setYRot(passenger.getYRot() + clamped - diff);
        passenger.setYHeadRot(passenger.getYRot());
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        DismountLocator.Exit exit = DismountLocator.find(this, passenger);
        if (exit == null) return super.getDismountLocationForPassenger(passenger);
        passenger.setPose(exit.pose());
        return exit.spot();
    }

    // --- Bocina y radio ---------------------------------------------------------------------

    public void honk(ServerPlayer player) {
        if (hornCooldown > 0 || getControllingPassenger() != player) return;
        VehicleSpec.Horn horn = spec.horn();
        hornCooldown = horn.cooldownTicks();
        for (float pitch : horn.pitches()) {
            level().playSound(null, getX(), getY(), getZ(), horn.sound(), SoundSource.NEUTRAL,
                    horn.volume(), pitch);
        }
    }

    /**
     * Enciende, cambia de pista o apaga la radio si el jugador la conduce. {@code requestedTrackCount} viene del
     * cliente (no confiable): se acota a {@code [0, MAX_RADIO_TRACKS]}. Con 0 canciones la radio queda apagada.
     * El cliente muestra el mensaje con el estado ya sincronizado; aquí solo se pausa el aviso de combustible.
     */
    public void toggleRadio(ServerPlayer player, int requestedTrackCount) {
        if (!spec.hasRadio() || getControllingPassenger() != player) return;
        int trackCount = Mth.clamp(requestedTrackCount, 0, MAX_RADIO_TRACKS);
        setRadioTrack(VehicleMath.cycleRadioTrack(getRadioTrack(), trackCount));
        fuelHudPausedUntil = this.tickCount + RADIO_MESSAGE_TICKS;
        lastFuelPercent = -1; // al terminar la pausa el combustible vuelve a mostrarse
    }
}
