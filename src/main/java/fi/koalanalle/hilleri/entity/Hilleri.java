package fi.koalanalle.hilleri.entity;

import fi.koalanalle.hilleri.HilleriMod;
import fi.koalanalle.hilleri.entity.goal.EatFlowerGoal;
import fi.koalanalle.hilleri.entity.goal.ShelterBehindOwnerGoal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public final class Hilleri extends TamableAnimal {
    public static final int DIGESTION_TICKS = 120;
    public static final int HUNGER_TICKS = 6000;
    public static final double BASE_MOVEMENT_SPEED = 0.46;
    private static final int MAX_MEALS = 32;
    public static final TagKey<Biome> SPAWN_BIOMES = TagKey.create(Registries.BIOME, HilleriMod.id("spawns_hilleri"));
    private static final EntityDataAccessor<Integer> EATING = SynchedEntityData.defineId(Hilleri.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SCARED = SynchedEntityData.defineId(Hilleri.class, EntityDataSerializers.BOOLEAN);
    private final List<Meal> meals = new ArrayList<>();
    private int hungerTicks;
    private @Nullable LivingEntity nearbyThreat;

    public Hilleri(EntityType<? extends Hilleri> type, Level level) {
        super(type, level);
        hungerTicks = 1200 + random.nextInt(1200);
        setPathfindingMalus(PathType.WATER, 8.0F);
        setPathfindingMalus(PathType.LAVA, -1.0F);
        setPathfindingMalus(PathType.FIRE, -1.0F);
        setPathfindingMalus(PathType.DAMAGING, -1.0F);
        setPathfindingMalus(PathType.POWDER_SNOW, -1.0F);
        setPathfindingMalus(PathType.DAMAGE_CAUTIOUS, 16.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 12.0)
                .add(Attributes.MOVEMENT_SPEED, BASE_MOVEMENT_SPEED).add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.6));
        goalSelector.addGoal(2, new ShelterBehindOwnerGoal(this));
        goalSelector.addGoal(3, new AvoidEntityGoal<>(this, LivingEntity.class, 12.0F, 1.2, 1.6, Hilleri::isHostile));
        goalSelector.addGoal(4, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(5, new AvoidEntityGoal<>(this, Player.class, 4.0F, 1.1, 1.4,
                player -> !isTame() && !player.isCrouching()
                        && !isFood(player.getMainHandItem()) && !isFood(player.getOffhandItem())));
        goalSelector.addGoal(5, new AvoidEntityGoal<>(this, LivingEntity.class, 8.0F, 1.1, 1.5,
                other -> !isTame() && (other.getType() == EntityTypes.FOX || other.getType() == EntityTypes.WOLF)));
        goalSelector.addGoal(6, new BreedGoal(this, 1.0));
        goalSelector.addGoal(7, new TemptGoal(this, 1.0, this::isFood, false));
        goalSelector.addGoal(8, new FollowOwnerGoal(this, 1.15, 6.0F, 2.5F));
        goalSelector.addGoal(9, new EatFlowerGoal(this));
        goalSelector.addGoal(10, new FollowParentGoal(this, 1.05));
        goalSelector.addGoal(11, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(12, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(13, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(EATING, 0);
        builder.define(SCARED, false);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(level() instanceof ServerLevel server) || !isAlive()) {
            return;
        }
        if (hungerTicks > 0) hungerTicks--;
        if (getEatingTicks() > 0) entityData.set(EATING, getEatingTicks() - 1);
        for (var iterator = meals.iterator(); iterator.hasNext();) {
            Meal meal = iterator.next();
            if (--meal.ticks <= 0) {
                spawnAtLocation(server, new ItemStack(FlowerDiet.dyeItem(meal.color)));
                playSound(HilleriMod.POOP.get(), 0.25F, 1.1F + random.nextFloat() * 0.2F);
                iterator.remove();
            }
        }
        if (tickCount % 10 == 0) {
            nearbyThreat = level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(14.0),
                            other -> other.isAlive() && isHostile(other) && hasLineOfSight(other))
                    .stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
            entityData.set(SCARED, nearbyThreat != null);
        }
    }

    public static boolean isHostile(LivingEntity other) {
        return other instanceof Enemy || other.getType().getCategory() == MobCategory.MONSTER;
    }

    public @Nullable LivingEntity getNearbyThreat() {
        return nearbyThreat != null && nearbyThreat.isAlive() ? nearbyThreat : null;
    }

    public boolean isHungry() { return hungerTicks <= 0 && meals.isEmpty(); }
    public boolean isScared() { return entityData.get(SCARED); }
    public int getEatingTicks() { return entityData.get(EATING); }
    public void setEatingTicks(int ticks) { entityData.set(EATING, ticks); }

    @Override
    public boolean isFood(ItemStack stack) { return FlowerDiet.isFlower(stack); }

    /** Called on the server only after one flower has actually been consumed. */
    public void swallowFlower(ItemStack flower) {
        if (level().isClientSide()) return;
        meals.add(new Meal(FlowerDiet.dyeFor(flower), DIGESTION_TICKS));
        hungerTicks = HUNGER_TICKS + random.nextInt(1201);
        setEatingTicks(20);
        heal(2.0F);
        playEatingSound();
        gameEvent(GameEvent.EAT);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isFood(stack)) {
            if (level().isClientSide()) return InteractionResult.CONSUME;
            if (meals.size() >= MAX_MEALS) return InteractionResult.SUCCESS_SERVER;
            ItemStack eaten = stack.copyWithCount(1);
            usePlayerItem(player, hand, stack);
            swallowFlower(eaten);
            if (!isTame()) {
                tame(player);
                level().broadcastEntityEvent(this, (byte) 7);
            } else if (isBaby()) {
                ageUp(getSpeedUpSecondsWhenFeeding(-getAge()), true);
            } else if (getAge() == 0 && canFallInLove()) {
                setOrderedToSit(false);
                setInLove(player);
            }
            return InteractionResult.SUCCESS_SERVER;
        }
        if (stack.isEmpty() && isTame() && isOwnedBy(player)) {
            if (!level().isClientSide()) {
                setOrderedToSit(!isOrderedToSit());
                navigation.stop();
                player.sendOverlayMessage(Component.translatable(isOrderedToSit()
                        ? "message.hilleri.waiting" : "message.hilleri.following"));
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean canMate(Animal partner) {
        return isTame() && partner instanceof Hilleri other && other.isTame() && super.canMate(partner);
    }

    @Override
    public @Nullable Hilleri getBreedOffspring(ServerLevel level, AgeableMob partner) {
        Hilleri baby = HilleriMod.HILLERI.get().create(level, EntitySpawnReason.BREEDING);
        if (baby != null && getOwnerReference() != null) {
            baby.setOwnerReference(getOwnerReference());
            baby.setTame(true, true);
        }
        return baby;
    }

    public static boolean checkSpawnRules(EntityType<Hilleri> type, LevelAccessor level,
                                          EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return level instanceof ServerLevelAccessor server && server.getLevel().dimension() == Level.OVERWORLD
                && level.getBiome(pos).is(SPAWN_BIOMES)
                && Animal.checkAnimalSpawnRules(type, level, reason, pos, random);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() { return HilleriMod.AMBIENT.get(); }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return HilleriMod.HURT.get(); }
    @Override
    protected SoundEvent getDeathSound() { return HilleriMod.DEATH.get(); }
    @Override
    protected void playEatingSound() { playSound(HilleriMod.EAT.get(), 0.35F, getVoicePitch()); }
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.GRASS_STEP, 0.06F, 1.4F); }
    @Override
    protected float getSoundVolume() { return 0.3F; }
    @Override
    public int getAmbientSoundInterval() { return 300; }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("HungerTicks", hungerTicks);
        output.putInt("MovementVersion", 2);
        ValueOutput.ValueOutputList saved = output.childrenList("FlowerMeals");
        for (Meal meal : meals) {
            ValueOutput child = saved.addChild();
            child.store("Color", DyeColor.CODEC, meal.color);
            child.putInt("Ticks", meal.ticks);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        // Upgrade already-saved Hilleris using the former default, preserving custom speeds.
        if (input.getIntOr("MovementVersion", 1) < 2
                && Math.abs(getAttributeBaseValue(Attributes.MOVEMENT_SPEED) - 0.23) < 0.000001) {
            getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(BASE_MOVEMENT_SPEED);
        }
        hungerTicks = Math.clamp(input.getIntOr("HungerTicks", 1200), 0, HUNGER_TICKS + 1200);
        meals.clear();
        for (ValueInput child : input.childrenListOrEmpty("FlowerMeals")) {
            if (meals.size() >= MAX_MEALS) break;
            meals.add(new Meal(child.read("Color", DyeColor.CODEC).orElse(DyeColor.PINK),
                    Math.clamp(child.getIntOr("Ticks", DIGESTION_TICKS), 1, DIGESTION_TICKS)));
        }
    }

    private static final class Meal {
        final DyeColor color;
        int ticks;
        Meal(DyeColor color, int ticks) { this.color = color; this.ticks = ticks; }
    }
}
