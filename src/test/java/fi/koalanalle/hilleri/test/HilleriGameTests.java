package fi.koalanalle.hilleri.test;

import fi.koalanalle.hilleri.HilleriMod;
import fi.koalanalle.hilleri.entity.FlowerDiet;
import fi.koalanalle.hilleri.entity.Hilleri;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.gamerules.GameRuleMap;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Runs on a real dedicated GameTest server; never included in the distributed jar. */
@Mod("hilleri_tests")
public final class HilleriGameTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS = DeferredRegister.create(Registries.TEST_FUNCTION, "hilleri");
    private static final Set<String> BIOMES = Set.of("meadow", "cherry_grove", "windswept_hills", "windswept_forest",
            "forest", "flower_forest", "birch_forest", "old_growth_birch_forest", "plains", "sunflower_plains", "taiga");

    public HilleriGameTests(IEventBus bus) {
        FUNCTIONS.register("feeding", () -> HilleriGameTests::feeding);
        FUNCTIONS.register("saved_digestion", () -> HilleriGameTests::savedDigestion);
        FUNCTIONS.register("breeding", () -> HilleriGameTests::breeding);
        FUNCTIONS.register("foraging", () -> HilleriGameTests::foraging);
        FUNCTIONS.register("griefing_disabled", () -> HilleriGameTests::griefingDisabled);
        FUNCTIONS.register("biomes_and_registration", () -> HilleriGameTests::biomesAndRegistration);
        FUNCTIONS.register("flower_colors", () -> HilleriGameTests::flowerColors);
        FUNCTIONS.register("shelter", () -> HilleriGameTests::shelter);
        FUNCTIONS.register("swimming", () -> HilleriGameTests::swimming);
        FUNCTIONS.register("movement_speed", () -> HilleriGameTests::movementSpeed);
        FUNCTIONS.register(bus);
        bus.addListener(HilleriGameTests::registerTests);
    }

    private static void registerTests(RegisterGameTestsEvent event) {
        GameRuleMap rules = GameRuleMap.of();
        rules.set(GameRules.SPAWN_MOBS, false);
        rules.set(GameRules.MOB_GRIEFING, true);
        Holder<TestEnvironmentDefinition<?>> normal = event.registerEnvironment(HilleriMod.id("normal"),
                new TestEnvironmentDefinition.SetGameRules(rules), new TestEnvironmentDefinition.SetDifficulty(Difficulty.NORMAL));
        GameRuleMap noGrief = GameRuleMap.copyOf(rules);
        noGrief.set(GameRules.MOB_GRIEFING, false);
        Holder<TestEnvironmentDefinition<?>> protectedWorld = event.registerEnvironment(HilleriMod.id("no_grief"),
                new TestEnvironmentDefinition.SetGameRules(noGrief));
        for (String name : new String[]{"feeding", "saved_digestion", "breeding", "foraging", "griefing_disabled",
                "biomes_and_registration", "flower_colors", "shelter", "swimming", "movement_speed"}) {
            var environment = name.equals("griefing_disabled") ? protectedWorld : normal;
            var data = new TestData<>(environment, Level.OVERWORLD, HilleriMod.id("test_pen"), 500, 0, true,
                    Rotation.NONE, false, 1, 1, true, 16);
            event.registerTest(HilleriMod.id(name), new FunctionGameTestInstance(
                    ResourceKey.create(Registries.TEST_FUNCTION, HilleriMod.id(name)), data));
        }
    }

    private static void floor(GameTestHelper helper) {
        for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) helper.setBlock(x, 0, z, Blocks.GRASS_BLOCK);
    }

    private static Hilleri animal(GameTestHelper helper, boolean noAi) {
        floor(helper);
        Hilleri hilleri = helper.spawn(HilleriMod.HILLERI.get(), 5.5F, 1, 7.5F);
        hilleri.setNoAi(noAi);
        return hilleri;
    }

    private static Player player(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 pos = helper.absoluteVec(new Vec3(8.5, 1, 7.5));
        player.snapTo(pos.x, pos.y, pos.z, 0, 0);
        return player;
    }

    private static int itemCount(GameTestHelper helper, Item item) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                        new net.minecraft.world.phys.AABB(helper.absoluteVec(Vec3.ZERO),
                                helper.absoluteVec(new Vec3(16, 6, 16))), e -> e.getItem().is(item))
                .stream().mapToInt(e -> e.getItem().getCount()).sum();
    }

    private static void feeding(GameTestHelper helper) {
        Hilleri hilleri = animal(helper, true);
        Player player = player(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.POPPY, 3));
        hilleri.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(hilleri.isTame() && hilleri.isOwnedBy(player), "One flower must tame and set the owner");
        helper.assertTrue(player.getMainHandItem().getCount() == 2, "Feeding must consume exactly one flower");
        helper.assertTrue(!hilleri.isInLove(), "Taming is separate from subsequent breeding feeds");
        hilleri.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(hilleri.isInLove(), "Feeding a tamed adult must produce love hearts");
        helper.runAtTickTime(119, () -> helper.assertTrue(itemCount(helper, Items.DYE.red()) == 0, "Digestion must not finish early"));
        helper.runAtTickTime(122, () -> {
            helper.assertTrue(itemCount(helper, Items.DYE.red()) == 2, "Each eaten flower must produce its own dye after 120 ticks");
            helper.assertTrue(!hilleri.isHungry(), "Recently fed animals must not forage");
            helper.succeed();
        });
    }

    private static CompoundTag save(Hilleri hilleri) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, hilleri.registryAccess());
        hilleri.saveWithoutId(output);
        return output.buildResult();
    }

    private static void savedDigestion(GameTestHelper helper) {
        Hilleri original = animal(helper, true);
        Player player = player(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CORNFLOWER));
        original.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.runAtTickTime(60, () -> {
            CompoundTag saved = save(original);
            original.discard();
            Hilleri restored = HilleriMod.HILLERI.get().create(helper.getLevel(), EntitySpawnReason.LOAD);
            helper.assertTrue(restored != null, "Entity must deserialize");
            restored.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
            helper.getLevel().addFreshEntity(restored);
            helper.assertTrue(restored.isTame() && restored.getOwnerReference().matches(player), "Ownership must survive reload");
            helper.assertTrue(!restored.isHungry(), "Hunger cooldown must survive reload");
        });
        helper.runAtTickTime(119, () -> helper.assertTrue(itemCount(helper, Items.DYE.blue()) == 0, "Reload must preserve remaining digestion time"));
        helper.runAtTickTime(123, () -> {
            helper.assertTrue(itemCount(helper, Items.DYE.blue()) == 1, "Reload must preserve exactly one pending blue dye");
            helper.succeed();
        });
    }

    private static void breeding(GameTestHelper helper) {
        Hilleri first = animal(helper, false);
        Hilleri second = helper.spawn(HilleriMod.HILLERI.get(), 6.5F, 1, 7.5F);
        Player owner = player(helper);
        first.tame(owner);
        second.tame(owner);
        owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DANDELION, 2));
        first.mobInteract(owner, InteractionHand.MAIN_HAND);
        second.mobInteract(owner, InteractionHand.MAIN_HAND);
        helper.succeedWhen(() -> {
            var babies = helper.getLevel().getEntitiesOfClass(Hilleri.class, first.getBoundingBox().inflate(8), Hilleri::isBaby);
            helper.assertTrue(babies.size() == 1, "Two fed, tamed adults must breed through vanilla AI");
            helper.assertTrue(babies.getFirst().isTame() && babies.getFirst().getOwnerReference().matches(owner), "Baby must inherit an owner");
            helper.assertTrue(first.getAge() > 0 && second.getAge() > 0, "Parents must enter the vanilla breeding cooldown");
        });
    }

    private static Hilleri hungryAnimal(GameTestHelper helper) {
        Hilleri hilleri = animal(helper, false);
        CompoundTag saved = save(hilleri);
        saved.putInt("HungerTicks", 0);
        hilleri.load(TagValueInput.create(ProblemReporter.DISCARDING, hilleri.registryAccess(), saved));
        return hilleri;
    }

    private static void foraging(GameTestHelper helper) {
        Hilleri hilleri = hungryAnimal(helper);
        helper.setBlock(7, 1, 7, Blocks.DANDELION);
        helper.succeedWhen(() -> {
            helper.assertBlockNotPresent(Blocks.DANDELION, new BlockPos(7, 1, 7));
            helper.assertTrue(itemCount(helper, Items.DYE.yellow()) == 1, "Foraging must consume the flower and later produce yellow dye");
            helper.assertTrue(itemCount(helper, Items.DANDELION) == 0, "Foraging must not also drop the flower");
            helper.assertTrue(!hilleri.isTame() && !hilleri.isHungry(), "Wild foraging must satisfy hunger without taming");
        });
    }

    private static void griefingDisabled(GameTestHelper helper) {
        hungryAnimal(helper);
        helper.setBlock(6, 1, 7, Blocks.POPPY);
        helper.runAtTickTime(300, () -> {
            helper.assertBlockPresent(Blocks.POPPY, new BlockPos(6, 1, 7));
            helper.assertTrue(itemCount(helper, Items.DYE.red()) == 0, "Disabled griefing must prevent autonomous flower consumption");
            helper.succeed();
        });
    }

    private static void biomesAndRegistration(GameTestHelper helper) {
        var registry = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
        for (var biome : registry.listElements().toList()) {
            String path = biome.key().identifier().getPath();
            var settings = biome.value().getModifiedEnvironmentAttributes()
                    .applyModifier(EnvironmentAttributes.NATURAL_MOB_SPAWNS, MobSpawnSettings.EMPTY);
            var spawns = settings.getMobsToSpawn(MobCategory.CREATURE).unwrap().stream()
                    .filter(entry -> entry.value().type() == HilleriMod.HILLERI.get()).toList();
            boolean expected = BIOMES.contains(path);
            helper.assertTrue(biome.is(Hilleri.SPAWN_BIOMES) == expected, "Biome tag mismatch: " + path);
            helper.assertTrue(spawns.size() == (expected ? 1 : 0), "Biome modifier mismatch: " + path);
            if (expected) helper.assertTrue(spawns.getFirst().weight() == 6
                    && spawns.getFirst().value().count().equals(UniformInt.of(1, 2)), "Wrong spawn weight or group size");
        }
        helper.assertTrue(SpawnEggItem.getType(new ItemStack(HilleriMod.SPAWN_EGG.get())) == HilleriMod.HILLERI.get(), "Spawn egg must create Hilleri");
        var nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null && !Hilleri.checkSpawnRules(HilleriMod.HILLERI.get(), nether,
                EntitySpawnReason.NATURAL, new BlockPos(0, 70, 0), nether.getRandom()), "Natural spawning must be Overworld-only");
        helper.succeed();
    }

    private static void flowerColors(GameTestHelper helper) {
        var flowers = net.minecraft.tags.TagKey.create(Registries.ITEM, net.minecraft.resources.Identifier.withDefaultNamespace("flowers"));
        for (var flower : BuiltInRegistries.ITEM.getTagOrEmpty(flowers)) {
            ItemStack stack = new ItemStack(flower);
            helper.assertTrue(FlowerDiet.isFlower(stack), "Every vanilla-tagged flower must be edible");
            helper.assertTrue(FlowerDiet.dyeItem(FlowerDiet.dyeFor(stack)) != Items.AIR, "Flower must yield a registered dye");
        }
        helper.assertTrue(FlowerDiet.dyeItem(FlowerDiet.dyeFor(new ItemStack(Items.WITHER_ROSE))) == Items.DYE.black(), "Wither rose must yield black");
        helper.assertTrue(FlowerDiet.dyeItem(FlowerDiet.dyeFor(new ItemStack(Items.PITCHER_PLANT))) == Items.DYE.cyan(), "Pitcher must yield cyan");
        helper.assertTrue(FlowerDiet.dyeItem(FlowerDiet.dyeFor(new ItemStack(Items.BLUE_ORCHID))) == Items.DYE.lightBlue(), "Orchid must yield light blue");
        helper.assertTrue(!FlowerDiet.isFlower(new ItemStack(Items.WHEAT)), "Nonflowers must not be food");
        helper.succeed();
    }

    private static void shelter(GameTestHelper helper) {
        Hilleri hilleri = animal(helper, false);
        Player owner = player(helper);
        hilleri.tame(owner);
        var zombie = helper.spawn(EntityTypes.ZOMBIE, 2.5F, 1, 7.5F);
        zombie.setNoAi(true);
        zombie.setPermanentlyInvulnerable(true);
        helper.succeedWhen(() -> {
            helper.assertTrue(hilleri.isScared(), "Nearby hostile must trigger fear");
            Vec3 away = owner.position().subtract(zombie.position()).multiply(1, 0, 1).normalize();
            helper.assertTrue(hilleri.position().subtract(owner.position()).dot(away) > 1.0,
                    "Hilleri must move to the side of its owner opposite the monster");
            helper.assertTrue(hilleri.getTarget() == null, "Hilleri must not attack the threat");
        });
    }

    private static void swimming(GameTestHelper helper) {
        floor(helper);
        for (int x = 3; x <= 9; x++) for (int z = 3; z <= 9; z++) {
            helper.setBlock(x, 1, z, Blocks.WATER);
            helper.setBlock(x, 2, z, Blocks.WATER);
        }
        Hilleri hilleri = helper.spawn(HilleriMod.HILLERI.get(), 6.5F, 1, 6.5F);
        helper.runAtTickTime(160, () -> {
            helper.assertTrue(hilleri.isAlive() && hilleri.getHealth() == hilleri.getMaxHealth(), "Swimming must not drown the animal");
            helper.assertTrue(!hilleri.isInWater() || helper.relativeVec(hilleri.position()).y > 2.0,
                    "Float goal must bring Hilleri to the surface or let it leave the water");
            helper.assertTrue(hilleri.getPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.LAVA) < 0
                    && hilleri.getPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.FIRE) < 0,
                    "Navigation must reject lava and fire");
            helper.succeed();
        });
    }

    private static void movementSpeed(GameTestHelper helper) {
        Hilleri hilleri = animal(helper, true);
        var speed = net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED;
        helper.assertTrue(hilleri.getAttributeBaseValue(speed) == 0.46, "New Hilleris must have doubled base speed");
        hilleri.getAttribute(speed).setBaseValue(0.23);
        CompoundTag legacy = save(hilleri);
        legacy.remove("MovementVersion");
        hilleri.load(TagValueInput.create(ProblemReporter.DISCARDING, hilleri.registryAccess(), legacy));
        helper.assertTrue(hilleri.getAttributeBaseValue(speed) == 0.46, "Existing default-speed Hilleris must upgrade");
        hilleri.getAttribute(speed).setBaseValue(0.3);
        CompoundTag custom = save(hilleri);
        custom.remove("MovementVersion");
        hilleri.load(TagValueInput.create(ProblemReporter.DISCARDING, hilleri.registryAccess(), custom));
        helper.assertTrue(hilleri.getAttributeBaseValue(speed) == 0.3, "Custom saved speeds must be preserved");
        helper.succeed();
    }
}

