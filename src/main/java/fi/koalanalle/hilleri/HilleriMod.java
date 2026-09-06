package fi.koalanalle.hilleri;

import fi.koalanalle.hilleri.entity.Hilleri;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(HilleriMod.ID)
public final class HilleriMod {
    public static final String ID = "hilleri";
    private static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, ID);

    public static final DeferredHolder<EntityType<?>, EntityType<Hilleri>> HILLERI = ENTITIES.registerEntityType(
            "hilleri", Hilleri::new, MobCategory.CREATURE,
            builder -> builder.sized(0.5F, 0.3F).eyeHeight(0.2F).clientTrackingRange(8));
    public static final DeferredItem<SpawnEggItem> SPAWN_EGG = ITEMS.registerItem(
            "hilleri_spawn_egg", SpawnEggItem::new, properties -> properties.spawnEgg(HILLERI.get()));
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT = sound("entity.hilleri.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> HURT = sound("entity.hilleri.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEATH = sound("entity.hilleri.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> EAT = sound("entity.hilleri.eat");
    public static final DeferredHolder<SoundEvent, SoundEvent> POOP = sound("entity.hilleri.poop");

    public HilleriMod(IEventBus bus) {
        ENTITIES.register(bus);
        ITEMS.register(bus);
        SOUNDS.register(bus);
        bus.addListener(HilleriMod::attributes);
        bus.addListener(HilleriMod::spawnPlacements);
        bus.addListener(HilleriMod::creativeTab);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id(name)));
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(HILLERI.get(), Hilleri.createAttributes().build());
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(HILLERI.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Hilleri::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(SPAWN_EGG);
        }
    }
}
