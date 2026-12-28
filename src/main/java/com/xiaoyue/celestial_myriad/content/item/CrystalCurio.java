package com.xiaoyue.celestial_myriad.content.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.DoubleConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.IntConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_myriad.register.CMAttributes;
import com.xiaoyue.celestial_myriad.register.CMItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;
import java.util.UUID;

public class CrystalCurio extends Item implements ICurioItem {

    @ConfigHolderEntry(category = "curios")
    public static DoubleConfigEntry charmRatio = DoubleConfigEntry.define("Charm Attack Ratio", 0.5, 0, 10,
            "Fraction of attack damage added to damaging spells");

    @ConfigHolderEntry(category = "curios")
    public static IntConfigEntry ringMana = IntConfigEntry.define("Ring Max Mana", 50, 0, 100000,
            "Extra maximum mana from the crystal ring");

    @ConfigHolderEntry(category = "curios")
    public static IntConfigEntry necklaceRegen = IntConfigEntry.define("Necklace Regen Percent", 20, 0, 1000,
            "Extra base mana regeneration in percent");

    @SubscribeTooltip(id = "crystal_charm")
    public static TooltipEntry tooltip = TooltipEntry.define("Adds %s of your attack damage to damaging spells.");

    public CrystalCurio(Properties props) {
        super(props.stacksTo(1));
    }

    @Override
    public boolean canEquip(SlotContext ctx, ItemStack stack) {
        if (!(ctx.entity() instanceof Player player)) return false;
        var equipped = CuriosApi.getCuriosInventory(player).resolve().flatMap(inv -> inv.findFirstCurio(this));
        if (equipped.isEmpty()) return true;
        var slot = equipped.get().slotContext();
        return slot.identifier().equals(ctx.identifier()) && slot.index() == ctx.index();
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext ctx, UUID uuid, ItemStack stack) {
        Multimap<Attribute, AttributeModifier> map = LinkedHashMultimap.create();
        if (this == CMItems.CRYSTAL_RING.get()) {
            map.put(CMAttributes.MAX_MANA.get(), new AttributeModifier(uuid, getDescriptionId(),
                    ringMana.get(), AttributeModifier.Operation.ADDITION));
        }
        if (this == CMItems.CRYSTAL_NECKLACE.get()) {
            map.put(CMAttributes.MANA_REGEN.get(), new AttributeModifier(uuid, getDescriptionId(),
                    necklaceRegen.get() / 100.0, AttributeModifier.Operation.MULTIPLY_BASE));
        }
        return map;
    }

    public static float spellDamage(Player player, Item seal, float damage) {
        var inv = CuriosApi.getCuriosInventory(player).resolve().orElse(null);
        if (inv == null) return damage;
        if (inv.findFirstCurio(CMItems.CRYSTAL_CHARM.get()).isPresent()) {
            damage += (float) (player.getAttributeValue(Attributes.ATTACK_DAMAGE) * charmRatio.get());
        }
        if (inv.findFirstCurio(stack -> stack.getItem() instanceof SpellRing ring && ring.matches(seal)).isPresent()) {
            damage = (float) (damage * (1 + SpellRing.damageRatio.get()));
        }
        return damage;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        if (this == CMItems.CRYSTAL_CHARM.get()) {
            lines.add(tooltip.withGray(TooltipEntry.per(charmRatio.get())));
        }
    }
}
