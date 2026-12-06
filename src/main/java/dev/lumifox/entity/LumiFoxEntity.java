package dev.lumifox.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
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
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class LumiFoxEntity extends PathfinderMob implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.vixen.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.vixen.walk");
    private static final RawAnimation SPRINT = RawAnimation.begin().thenLoop("animation.vixen.sprint");
    private static final RawAnimation SWIM = RawAnimation.begin().thenLoop("animation.vixen.swim");
    private static final RawAnimation CROUCH = RawAnimation.begin().thenLoop("animation.vixen.crouch");
    private static final RawAnimation CROUCH_WALK = RawAnimation.begin().thenLoop("animation.vixen.crouchwalk");
    private static final RawAnimation JUMP_UP = RawAnimation.begin().thenPlay("animation.vixen.jumpup");
    private static final RawAnimation JUMP_DOWN = RawAnimation.begin().thenPlay("animation.vixen.jumpdown");
    private static final RawAnimation SLEEP = RawAnimation.begin().thenPlay("animation.vixen.sleep");

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    public LumiFoxEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.4D));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "vixen_locomotion", 2, this::locomotionAnimation));
    }

    private PlayState locomotionAnimation(AnimationState<LumiFoxEntity> state) {
        if (this.isSleeping()) {
            return state.setAndContinue(SLEEP);
        }
        if (this.isInWaterOrBubble()) {
            return state.setAndContinue(SWIM);
        }
        if (this.getDeltaMovement().y > 0.18D) {
            return state.setAndContinue(JUMP_UP);
        }
        if (this.getDeltaMovement().y < -0.18D) {
            return state.setAndContinue(JUMP_DOWN);
        }
        if (this.isCrouching()) {
            return state.setAndContinue(state.isMoving() ? CROUCH_WALK : CROUCH);
        }
        if (this.isSprinting()) {
            return state.setAndContinue(SPRINT);
        }
        return state.setAndContinue(state.isMoving() ? WALK : IDLE);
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
