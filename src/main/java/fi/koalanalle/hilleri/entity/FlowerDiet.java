package fi.koalanalle.hilleri.entity;

import fi.koalanalle.hilleri.HilleriMod;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Data packs can assign additional flowers to hilleri:flower_dyes/<color>. */
public final class FlowerDiet {
    private static final TagKey<Item> FLOWERS = TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace("flowers"));
    private static final Map<DyeColor, TagKey<Item>> COLORS = new EnumMap<>(DyeColor.class);

    static {
        for (DyeColor color : DyeColor.values()) {
            COLORS.put(color, TagKey.create(Registries.ITEM, HilleriMod.id("flower_dyes/" + color.getName())));
        }
    }

    private FlowerDiet() {}

    public static boolean isFlower(ItemStack stack) {
        return stack.is(FLOWERS);
    }

    public static Item dyeItem(DyeColor color) {
        return Items.DYE.pick(color);
    }

    public static DyeColor dyeFor(ItemStack flower) {
        for (var entry : COLORS.entrySet()) {
            if (flower.is(entry.getValue())) {
                return entry.getKey();
            }
        }
        // Unknown flowers remain edible; data packs can supply a more specific color.
        return DyeColor.PINK;
    }
}
