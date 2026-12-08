package dev.lumifox.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class LumiFoxEntity extends PathfinderMob implements GeoEntity {
    private static final float MAX_WAG_STRENGTH = 0.75F;
    private static final float WAG_SPEED = 0.75F;
    private static final float TWO_PI = (float) (Math.PI * 2.0D);
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.vixen.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.vixen.walk");
    private static final RawAnimation WALK_BACK = RawAnimation.begin().thenLoop("animation.vixen.walkback");
    private static final RawAnimation WALK_JUMP_UP = RawAnimation.begin().thenPlayAndHold("animation.vixen.walkjumpup");
    private static final RawAnimation WALK_JUMP_DOWN = RawAnimation.begin().thenPlayAndHold("animation.vixen.walkjumpdown");
    private static final RawAnimation SPRINT = RawAnimation.begin().thenLoop("animation.vixen.sprint");
    private static final RawAnimation SPRINT_JUMP_UP = RawAnimation.begin().thenPlayAndHold("animation.vixen.sprintjumpup");
    private static final RawAnimation SPRINT_JUMP_DOWN = RawAnimation.begin().thenPlayAndHold("animation.vixen.sprintjumpdown");
    private static final RawAnimation CLIMB = RawAnimation.begin().thenLoop("animation.vixen.climb");
    private static final RawAnimation FLY = RawAnimation.begin().thenLoop("animation.vixen.fly");
    private static final RawAnimation ELYTRA = RawAnimation.begin().thenLoop("animation.vixen.elytra");
    private static final RawAnimation BLOCK_HOLD = RawAnimation.begin().thenLoop("animation.vixen.blockhold");
    private static final RawAnimation SWIM = RawAnimation.begin().thenLoop("animation.vixen.swim");
    private static final RawAnimation CROUCH = RawAnimation.begin().thenLoop("animation.vixen.crouch");
    private static final RawAnimation CROUCH_WALK = RawAnimation.begin().thenLoop("animation.vixen.crouchwalk");
    private static final RawAnimation CROUCH_FALL = RawAnimation.begin().thenPlayAndHold("animation.vixen.crouchfall");
    private static final RawAnimation CROUCH_JUMP_UP = RawAnimation.begin().thenPlayAndHold("animation.vixen.crouchjumpup");
    private static final RawAnimation JUMP_UP = RawAnimation.begin().thenPlayAndHold("animation.vixen.jumpup");
    private static final RawAnimation JUMP_DOWN = RawAnimation.begin().thenPlayAndHold("animation.vixen.jumpdown");
    private static final RawAnimation SLEEP = RawAnimation.begin().thenPlayAndHold("animation.vixen.sleep");

    private static final RawAnimation WAG = RawAnimation.begin().thenPlay("animation.vixen.wag");
    private static final RawAnimation TAIL_WAG = RawAnimation.begin().thenLoop("animation.vixen.tailWag");
    private static final RawAnimation SIT = RawAnimation.begin().thenPlay("animation.vixen.sit");
    private static final RawAnimation W_SIT = RawAnimation.begin().thenPlay("animation.vixen.wSit");
    private static final RawAnimation W_SLEEP = RawAnimation.begin().thenPlay("animation.vixen.wSleep");
    private static final RawAnimation ATTACK_L = RawAnimation.begin().thenPlay("animation.vixen.attackL");
    private static final RawAnimation ATTACK_R = RawAnimation.begin().thenPlay("animation.vixen.attackR");
    private static final RawAnimation MINE_L = RawAnimation.begin().thenPlay("animation.vixen.mineL");
    private static final RawAnimation MINE_R = RawAnimation.begin().thenPlay("animation.vixen.mineR");
    private static final RawAnimation EAT_L = RawAnimation.begin().thenPlay("animation.vixen.eatL");
    private static final RawAnimation EAT_R = RawAnimation.begin().thenPlay("animation.vixen.eatR");
    private static final RawAnimation DRINK_L = RawAnimation.begin().thenPlay("animation.vixen.drinkL");
    private static final RawAnimation DRINK_R = RawAnimation.begin().thenPlay("animation.vixen.drinkR");
    private static final RawAnimation BLOCK_L = RawAnimation.begin().thenPlay("animation.vixen.blockL");
    private static final RawAnimation BLOCK_R = RawAnimation.begin().thenPlay("animation.vixen.blockR");
    private static final RawAnimation BOW_L = RawAnimation.begin().thenPlay("animation.vixen.bowL");
    private static final RawAnimation BOW_R = RawAnimation.begin().thenPlay("animation.vixen.bowR");
    private static final RawAnimation LOAD_L = RawAnimation.begin().thenPlay("animation.vixen.loadL");
    private static final RawAnimation LOAD_R = RawAnimation.begin().thenPlay("animation.vixen.loadR");
    private static final RawAnimation CROSS_L = RawAnimation.begin().thenPlay("animation.vixen.crossL");
    private static final RawAnimation CROSS_R = RawAnimation.begin().thenPlay("animation.vixen.crossR");
    private static final RawAnimation SPEAR_L = RawAnimation.begin().thenPlay("animation.vixen.spearL");
    private static final RawAnimation SPEAR_R = RawAnimation.begin().thenPlay("animation.vixen.spearR");

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    private int tailPhysicsTick = Integer.MIN_VALUE;
    private boolean tailPhysicsInitialized;
    private Vec3 oldBodyRotation = Vec3.ZERO;
    private Vec3 oldTailRotation = Vec3.ZERO;
    private Vec3 newTailRotation = Vec3.ZERO;
    private float oldWagTime;
    private float newWagTime;
    private float oldWagStrength;
    private float newWagStrength;
    private float walkAnimationSpeed = 0.5F;
    private float walkBackAnimationSpeed = 0.5F;

    public LumiFoxEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.1D) {
            @Override
            public void start() {
                super.start();
                LumiFoxEntity.this.setSprinting(true);
            }

            @Override
            public void stop() {
                super.stop();
                LumiFoxEntity.this.setSprinting(false);
            }
        });
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "vixen_locomotion", 2, this::locomotionAnimation));
        controllers.add(new AnimationController<>(this, "vixen_actions", 0, state -> PlayState.STOP)
                .triggerableAnim("wag", WAG)
                .triggerableAnim("tail_wag", TAIL_WAG)
                .triggerableAnim("sit", SIT)
                .triggerableAnim("w_sit", W_SIT)
                .triggerableAnim("w_sleep", W_SLEEP)
                .triggerableAnim("attack_l", ATTACK_L)
                .triggerableAnim("attack_r", ATTACK_R)
                .triggerableAnim("mine_l", MINE_L)
                .triggerableAnim("mine_r", MINE_R)
                .triggerableAnim("eat_l", EAT_L)
                .triggerableAnim("eat_r", EAT_R)
                .triggerableAnim("drink_l", DRINK_L)
                .triggerableAnim("drink_r", DRINK_R)
                .triggerableAnim("block_l", BLOCK_L)
                .triggerableAnim("block_r", BLOCK_R)
                .triggerableAnim("bow_l", BOW_L)
                .triggerableAnim("bow_r", BOW_R)
                .triggerableAnim("load_l", LOAD_L)
                .triggerableAnim("load_r", LOAD_R)
                .triggerableAnim("cross_l", CROSS_L)
                .triggerableAnim("cross_r", CROSS_R)
                .triggerableAnim("spear_l", SPEAR_L)
                .triggerableAnim("spear_r", SPEAR_R)
                .triggerableAnim("fly", FLY));
        controllers.add(new AnimationController<>(this, "vixen_debug", 0, state -> PlayState.STOP)
                .triggerableAnim("debug_jumpup", JUMP_UP)
                .triggerableAnim("debug_walkjumpup", WALK_JUMP_UP)
                .triggerableAnim("debug_sprintjumpup", SPRINT_JUMP_UP)
                .triggerableAnim("debug_crouchjumpup", CROUCH_JUMP_UP)
                .triggerableAnim("debug_jumpdown", JUMP_DOWN)
                .triggerableAnim("debug_walkjumpdown", WALK_JUMP_DOWN)
                .triggerableAnim("debug_sprintjumpdown", SPRINT_JUMP_DOWN)
                .triggerableAnim("debug_crouchfall", CROUCH_FALL)
                .triggerableAnim("debug_sleep", SLEEP));
    }

    private PlayState locomotionAnimation(AnimationState<LumiFoxEntity> state) {
        state.setControllerSpeed(1.0F);
        if (this.isSleeping()) {
            return state.setAndContinue(SLEEP);
        }
        if (this.onClimbable()) {
            return state.setAndContinue(CLIMB);
        }
        if (this.isFallFlying()) {
            return state.setAndContinue(ELYTRA);
        }
        if (this.isInWaterOrBubble()) {
            return state.setAndContinue(SWIM);
        }
        double verticalSpeed = this.getDeltaMovement().y;
        if (verticalSpeed > 0.18D) {
            if (this.isSprinting()) {
                state.setControllerSpeed(0.8F);
                return state.setAndContinue(SPRINT_JUMP_UP);
            }
            if (this.isCrouching()) return state.setAndContinue(CROUCH_JUMP_UP);
            return state.setAndContinue(state.isMoving() ? WALK_JUMP_UP : JUMP_UP);
        }
        if (verticalSpeed < -0.18D) {
            if (this.isSprinting()) {
                state.setControllerSpeed(0.8F);
                return state.setAndContinue(SPRINT_JUMP_DOWN);
            }
            if (this.isCrouching()) return state.setAndContinue(CROUCH_FALL);
            return state.setAndContinue(state.isMoving() ? WALK_JUMP_DOWN : JUMP_DOWN);
        }
        if (this.isUsingItem()) {
            return state.setAndContinue(BLOCK_HOLD);
        }
        if (this.isCrouching()) {
            return state.setAndContinue(state.isMoving() ? CROUCH_WALK : CROUCH);
        }
        if (this.isSprinting()) {
            state.setControllerSpeed(0.8F);
            return state.setAndContinue(SPRINT);
        }
        if (state.isMoving()) {
            if (rotateY(this.getDeltaMovement(), this.yBodyRot).z < -0.02D) {
                state.setControllerSpeed(this.walkBackAnimationSpeed);
                return state.setAndContinue(WALK_BACK);
            }
            state.setControllerSpeed(this.walkAnimationSpeed);
            return state.setAndContinue(WALK);
        }
        return state.setAndContinue(IDLE);
    }

    @Override
    public void tick() {
        super.tick();

        float horizontalSpeed = (float) this.getDeltaMovement().horizontalDistance();
        float targetWalkSpeed = Mth.clamp(horizontalSpeed * 4.0F, 0.5F, 2.0F);
        float targetWalkBackSpeed = Mth.clamp(horizontalSpeed * 6.0F, 0.5F, 2.0F);

        this.walkAnimationSpeed = Mth.lerp(0.5F, this.walkAnimationSpeed, targetWalkSpeed);
        this.walkBackAnimationSpeed = Mth.lerp(0.5F, this.walkBackAnimationSpeed, targetWalkBackSpeed);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.level().isClientSide && player.getItemInHand(hand).isEmpty()) {
            this.triggerAnim("vixen_actions", "wag");
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    /**
     * Port of Vixen's Figura tail.lua motion. The renderer calls this once per
     * entity tick after reading the animated Target bone, then interpolates it
     * with the current render partial tick.
     *
     * @return the Actual tail bone rotation in radians
     */
    public Vec3 updateTailPhysics(Vec3 targetRotationDegrees, Vec3 targetAnimationDegrees, float partialTick) {
        Pose pose = this.getPose();
        float bodyPitch = 0.0F;
        float waterStrength = 1.0F;
        float wagWalkSpeed = 1.0F;

        if (pose == Pose.SWIMMING) {
            bodyPitch = -90.0F - this.getXRot();
            waterStrength = 0.5F;
        } else if (pose == Pose.FALL_FLYING || pose == Pose.SPIN_ATTACK) {
            bodyPitch = -90.0F - this.getXRot();
            wagWalkSpeed = 0.0F;
        }

        float bodyYaw = this.yBodyRot;
        Vec3 bodyRotation = new Vec3(bodyPitch, bodyYaw, 0.0D);
        Vec3 localVelocity = rotateY(this.getDeltaMovement(), bodyYaw);
        Vec3 rawVelocity = rotateX(localVelocity, bodyPitch);

        if (!this.tailPhysicsInitialized) {
            this.oldBodyRotation = bodyRotation;
            this.oldTailRotation = targetRotationDegrees;
            this.newTailRotation = targetRotationDegrees;
            this.tailPhysicsInitialized = true;
        }

        if (this.tailPhysicsTick != this.tickCount) {
            this.tailPhysicsTick = this.tickCount;
            float yawDelta = Mth.wrapDegrees((float) (bodyRotation.y - this.oldBodyRotation.y));
            Vec3 bodyDelta = new Vec3(bodyRotation.x - this.oldBodyRotation.x, yawDelta, 0.0D);
            this.oldBodyRotation = bodyRotation;
            this.oldTailRotation = this.newTailRotation;
            this.newTailRotation = this.newTailRotation.add(bodyDelta);

            boolean tailAnimated = targetAnimationDegrees.lengthSqr() > 1.0E-4D;
            boolean tailWagged = Math.abs(targetAnimationDegrees.y) > 1.0E-3D
                    || Math.abs(targetAnimationDegrees.z) > 1.0E-3D;

            Vec3 velocityRotation = new Vec3(
                    Mth.clamp((float) rawVelocity.y, -1.0F, 1.0F) * 90.0F
                            - Mth.clamp((float) rawVelocity.z, -0.5F, 0.5F) * 90.0F,
                    rawVelocity.x * 45.0D,
                    0.0D);
            Vec3 target = targetRotationDegrees.add(tailAnimated ? targetAnimationDegrees : velocityRotation);
            target = new Vec3(clampAngle((float) target.x, -45.0F, 60.0F),
                    clampAngle((float) target.y, -60.0F, 60.0F), target.z);

            float lerpStrength = tailAnimated ? 0.5F : 0.1F;
            this.newTailRotation = new Vec3(
                    cosineLerpAngle((float) this.newTailRotation.x, (float) target.x, 90.0F, lerpStrength),
                    cosineLerpAngle((float) this.newTailRotation.y, (float) target.y, 180.0F, lerpStrength),
                    this.newTailRotation.z);

            float speed = Mth.clamp((float) localVelocity.z, -0.5F, 0.5F);
            this.oldWagTime = this.newWagTime;
            this.newWagTime += Mth.clamp(Mth.sqrt(Mth.abs(speed / 0.32F)), 0.0F, 1.0F)
                    * WAG_SPEED * waterStrength * wagWalkSpeed;
            if (this.newWagTime > TWO_PI) {
                this.newWagTime -= Mth.TWO_PI;
                this.oldWagTime -= Mth.TWO_PI;
            }

            if (tailWagged) {
                wagWalkSpeed = 0.1F;
            }
            this.oldWagStrength = this.newWagStrength;
            this.newWagStrength = Mth.lerp(0.1F, this.newWagStrength,
                    speed * waterStrength * wagWalkSpeed);
        }

        float x = Mth.rotLerp(partialTick, (float) this.oldTailRotation.x, (float) this.newTailRotation.x);
        float y = Mth.rotLerp(partialTick, (float) this.oldTailRotation.y, (float) this.newTailRotation.y);
        float z = Mth.rotLerp(partialTick, (float) this.oldTailRotation.z, (float) this.newTailRotation.z);
        float wagTime = Mth.lerp(partialTick, this.oldWagTime, this.newWagTime);
        float wagStrength = Mth.lerp(partialTick, this.oldWagStrength, this.newWagStrength);
        float wagRotation = (float) Math.toDegrees(Math.cos(wagTime)) * wagStrength * MAX_WAG_STRENGTH;
        return new Vec3(Math.toRadians(x), Math.toRadians(y + wagRotation), Math.toRadians(z));
    }

    private static Vec3 rotateY(Vec3 vector, float degrees) {
        double radians = Math.toRadians(degrees);
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        return new Vec3(vector.x * cos + vector.z * sin, vector.y,
                vector.z * cos - vector.x * sin);
    }

    private static Vec3 rotateX(Vec3 vector, float degrees) {
        double radians = Math.toRadians(degrees);
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        return new Vec3(vector.x, vector.y * cos - vector.z * sin,
                vector.y * sin + vector.z * cos);
    }

    private static float clampAngle(float angle, float min, float max) {
        return Mth.clamp(Mth.wrapDegrees(angle), min, max);
    }

    private static float cosineLerpAngle(float from, float to, float range, float minDelta) {
        float distance = Mth.wrapDegrees(to - from);
        float delta = (1.0F - Mth.cos(Mth.clamp(distance / range, -1.0F, 1.0F) * Mth.PI)) * 0.5F;
        delta = Math.max(minDelta, delta);
        return from + distance * delta;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }
}
