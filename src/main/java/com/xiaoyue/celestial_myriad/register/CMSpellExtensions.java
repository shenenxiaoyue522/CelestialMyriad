package com.xiaoyue.celestial_myriad.register;

import com.xiaoyue.celestial_myriad.content.magic.SpellExtension;
import com.xiaoyue.celestial_myriad.content.magic.extension.*;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.ToolActions;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class CMSpellExtensions {

    private static final Map<String, SpellExtension> EXTENSIONS = new LinkedHashMap<>();

    public static final SpellExtension REACH = register(new ReachExtension());
    public static final SpellExtension FORCE = register(new MomentumExtension());
    public static final SpellExtension THRIFT = register(new ThriftExtension());
    public static final SpellExtension POWER = register(new PowerExtension());
    public static final SpellExtension OVERCHARGE = register(new OverchargeExtension());

    public static final MeleeExtension EDGE = register(new MeleeExtension("honed_edge", CMItems.EDGE_SEAL,
            Items.IRON_INGOT, 0xD0DEEC, CMTooltips.edgeTooltip, MeleeExtension.edgeDamage, MeleeExtension.edgeSpeed));
    public static final MeleeExtension GREATER_EDGE = register(new MeleeExtension("warbreaker", CMItems.GREATER_EDGE_SEAL,
            Items.NETHERITE_INGOT, 0xF69A73, CMTooltips.greaterEdgeTooltip,
            MeleeExtension.greaterEdgeDamage, MeleeExtension.greaterEdgeSpeed));
    public static final SwiftMiningExtension HASTE = register(new SwiftMiningExtension());
    public static final RockbreakerExtension HARVEST = register(new RockbreakerExtension());
    public static final ToolActionExtension TILL = register(new ToolActionExtension("tilling", CMItems.TILL_SEAL,
            Items.WHEAT_SEEDS, 0xAAD766, CMTooltips.tillTooltip, ToolActions.HOE_TILL, SoundEvents.HOE_TILL));

    public static <T extends SpellExtension> T register(T ext) {
        if (EXTENSIONS.putIfAbsent(ext.id(), ext) != null) {
            throw new IllegalArgumentException("Duplicate spell extension: " + ext.id());
        }
        return ext;
    }

    @Nullable
    public static SpellExtension byId(String id) {
        return switch (id) {
            case "force" -> FORCE;
            case "edge" -> EDGE;
            case "greater_edge" -> GREATER_EDGE;
            case "haste" -> HASTE;
            case "harvest" -> HARVEST;
            case "till" -> TILL;
            default -> EXTENSIONS.get(id);
        };
    }

    @Nullable
    public static SpellExtension fromSeal(ItemStack stack) {
        if (stack.isEmpty()) return null;
        for (var ext : EXTENSIONS.values()) if (stack.is(ext.seal())) return ext;
        return null;
    }

    public static Collection<SpellExtension> values() {
        return Collections.unmodifiableCollection(EXTENSIONS.values());
    }
}
