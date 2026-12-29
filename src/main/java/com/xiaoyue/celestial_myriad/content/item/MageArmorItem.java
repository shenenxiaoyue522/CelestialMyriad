package com.xiaoyue.celestial_myriad.content.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.DoubleConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.IntConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.client.renderer.item.MageArmorRenderer;
import com.xiaoyue.celestial_myriad.register.CMAttributes;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import static net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION;
import static net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_BASE;

public class MageArmorItem extends ArmorItem implements GeoItem {

    public enum Suit {
        SUNDIAL, EMBERWING, GROVE, NEPHIS
    }

    @ConfigHolderEntry(category = "mage_armor")
    public static DoubleConfigEntry damageRatio = DoubleConfigEntry.define("Mage Damage Ratio", 0.1, 0, 10,
            "Extra spell damage per Sundial, Emberwing or Grove piece");

    @ConfigHolderEntry(category = "mage_armor")
    public static IntConfigEntry sundialMana = IntConfigEntry.define("Sundial Mana", 20, 0, 100000,
            "Extra maximum mana per Sundial piece");

    @ConfigHolderEntry(category = "mage_armor")
    public static DoubleConfigEntry sundialRefund = DoubleConfigEntry.define("Sundial Refund Per Piece", 0.05, 0, 0.5,
            "Fraction of spell mana refunded per Sundial piece");

    @ConfigHolderEntry(category = "mage_armor")
    public static DoubleConfigEntry emberwingSpeed = DoubleConfigEntry.define("Emberwing Speed Ratio", 0.05, 0, 1,
            "Extra movement speed per Emberwing piece");

    @ConfigHolderEntry(category = "mage_armor")
    public static DoubleConfigEntry emberwingCooldown = DoubleConfigEntry.define("Emberwing Cooldown Reduction", 0.1, 0, 0.5,
            "Spell cooldown reduction per Emberwing piece");

    @ConfigHolderEntry(category = "mage_armor")
    public static DoubleConfigEntry groveHealth = DoubleConfigEntry.define("Grove Health", 2, 0, 1000,
            "Extra maximum health per Grove piece");

    @ConfigHolderEntry(category = "mage_armor")
    public static DoubleConfigEntry healingRatio = DoubleConfigEntry.define("Mana Healing Per Piece", 0.025, 0, 1,
            "Health restored per mana spent on spells per Grove or Nephis piece");

    @ConfigHolderEntry(category = "mage_armor")
    public static DoubleConfigEntry nephisDamage = DoubleConfigEntry.define("Nephis Damage Ratio", 0.15, 0, 10,
            "Extra spell damage per Nephis piece");

    @ConfigHolderEntry(category = "mage_armor")
    public static IntConfigEntry nephisMana = IntConfigEntry.define("Nephis Mana", 25, 0, 100000,
            "Extra maximum mana per Nephis piece");

    @ConfigHolderEntry(category = "mage_armor")
    public static DoubleConfigEntry nephisRegen = DoubleConfigEntry.define("Nephis Regen Ratio", 0.1, 0, 10,
            "Extra mana regeneration per Nephis piece");

    @ConfigHolderEntry(category = "mage_armor")
    public static DoubleConfigEntry nephisRefund = DoubleConfigEntry.define("Nephis Refund Per Piece", 0.075, 0, 0.5,
            "Fraction of spell mana refunded per Nephis piece");

    @SubscribeTooltip(id = "mage_armor")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Refunds %s of mana spent on spells."),
            TooltipEntry.define("Reduces spell cooldowns by %s."),
            TooltipEntry.define("Restores health equal to %s of the spell's mana cost."),
            TooltipEntry.define("Also restores health equal to %s of the spell's mana cost."));

    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST};
    private static final UUID HAT_ID = UUID.fromString("ed751bf0-87a3-4e88-9765-f930495537fc");
    private static final UUID ROBE_ID = UUID.fromString("c329fc17-2045-485b-b5b7-b51221842ec8");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final Suit suit;

    public MageArmorItem(Properties props, Type type, Suit suit) {
        super(suit == Suit.NEPHIS ? ArmorMaterials.DIAMOND : ArmorMaterials.IRON, type, props);
        this.suit = suit;
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        var base = super.getAttributeModifiers(slot, stack);
        if (slot != getEquipmentSlot()) return base;
        var map = ImmutableMultimap.<Attribute, AttributeModifier>builder().putAll(base);
        var id = slot == EquipmentSlot.HEAD ? HAT_ID : ROBE_ID;
        var name = getDescriptionId();
        double damage = suit == Suit.NEPHIS ? nephisDamage.get() : damageRatio.get();
        map.put(CMAttributes.SPELL_DAMAGE.get(), new AttributeModifier(id, name, damage, MULTIPLY_BASE));
        switch (suit) {
            case SUNDIAL -> map.put(CMAttributes.MAX_MANA.get(), new AttributeModifier(id, name, sundialMana.get(), ADDITION));
            case EMBERWING -> map.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(id, name, emberwingSpeed.get(), MULTIPLY_BASE));
            case GROVE -> map.put(Attributes.MAX_HEALTH, new AttributeModifier(id, name, groveHealth.get(), ADDITION));
            case NEPHIS -> {
                map.put(CMAttributes.MAX_MANA.get(), new AttributeModifier(id, name, nephisMana.get(), ADDITION));
                map.put(CMAttributes.MANA_REGEN.get(), new AttributeModifier(id, name, nephisRegen.get(), MULTIPLY_BASE));
            }
        }
        return map.build();
    }

    @Nullable
    private static Suit worn(Player player, EquipmentSlot slot) {
        if (player.getItemBySlot(slot).getItem() instanceof MageArmorItem armor && armor.getEquipmentSlot() == slot) {
            return armor.suit;
        }
        return null;
    }

    public static int cooldownTicks(Player player, int ticks) {
        double reduction = 0;
        for (var slot : SLOTS) {
            if (worn(player, slot) == Suit.EMBERWING) reduction += emberwingCooldown.get();
        }
        return Math.max(1, (int) Math.round(ticks * (1 - reduction)));
    }

    public static double onSpellCast(Player player, int cost) {
        double refund = 0;
        double healing = 0;
        for (var slot : SLOTS) {
            var suit = worn(player, slot);
            if (suit == Suit.SUNDIAL) refund += sundialRefund.get();
            if (suit == Suit.NEPHIS) refund += nephisRefund.get();
            if (suit == Suit.GROVE || suit == Suit.NEPHIS) healing += healingRatio.get();
        }
        if (healing > 0 && player.getHealth() < player.getMaxHealth()) player.heal((float) (cost * healing));
        return cost * refund;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        switch (suit) {
            case SUNDIAL -> lines.add(tooltips.get(0).withGray(TooltipEntry.per(sundialRefund.get())));
            case EMBERWING -> lines.add(tooltips.get(1).withGray(TooltipEntry.per(emberwingCooldown.get())));
            case GROVE -> lines.add(tooltips.get(2).withGray(TooltipEntry.per(healingRatio.get())));
            case NEPHIS -> {
                lines.add(tooltips.get(0).withGray(TooltipEntry.per(nephisRefund.get())));
                lines.add(tooltips.get(3).withGray(TooltipEntry.per(healingRatio.get())));
            }
        }
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private MageArmorRenderer renderer;

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
                if (renderer == null) renderer = new MageArmorRenderer(MageArmorItem.this);
                renderer.prepForRender(entity, stack, slot, original);
                return renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
