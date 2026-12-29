package com.xiaoyue.celestial_myriad.content.item;

import com.xiaoyue.celestial_invoker.invoker.config.ConfigHolderEntry;
import com.xiaoyue.celestial_invoker.invoker.config.value.IntConfigEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import com.xiaoyue.celestial_myriad.content.magic.PlayerMana;
import com.xiaoyue.celestial_myriad.content.menu.DevouringJarMenu;
import com.xiaoyue.celestial_myriad.mixin.ItemEntityAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DevouringJar extends Item {

    public static final int LIMIT = 10;
    public static final String MARKS = "MarkedItems";

    @ConfigHolderEntry(category = "mana")
    public static IntConfigEntry manaPerStack = IntConfigEntry.define("Magic Jar Mana", 3, 0, 100000,
            "Mana restored per stack destroyed by a magic devouring jar");

    @SubscribeTooltip(id = "devouring_jar")
    public static TooltipHolder tooltips = TooltipHolder.define(
            TooltipEntry.define("Right-click to edit marks (%s/%s)."),
            TooltipEntry.define("Destroys marked item types on pickup, regardless of item data."),
            TooltipEntry.define("Restores %s mana per stack destroyed."),
            TooltipEntry.define("Click an item to mark it"),
            TooltipEntry.define("Click a mark to remove it"),
            TooltipEntry.define("Full • Click a mark to remove it"));

    private final boolean magic;

    public DevouringJar(Properties props, boolean magic) {
        super(props.stacksTo(1));
        this.magic = magic;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            player.openMenu(new SimpleMenuProvider((id, inv, p) -> new DevouringJarMenu(id, inv, stack), stack.getHoverName()));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        var marks = stack.getTagElement(MARKS);
        lines.add(tooltips.get(0).withColor(ChatFormatting.AQUA, marks == null ? 0 : marks.size(), LIMIT));
        lines.add(tooltips.get(1).withGray());
        if (magic) lines.add(tooltips.get(2).withGray(TooltipEntry.num(manaPerStack.get())));
    }

    public static void copyMarks(ItemStack from, ItemStack to) {
        if (!(from.getItem() instanceof DevouringJar) || !(to.getItem() instanceof DevouringJar)) return;
        var marks = from.getTagElement(MARKS);
        if (marks != null) to.addTagElement(MARKS, marks.copy());
    }

    public static boolean devour(ServerPlayer player, ItemEntity drop) {
        if (player.isSpectator() || !drop.isAlive() || drop.hasPickUpDelay() || drop.getItem().isEmpty()) return false;
        var target = ((ItemEntityAccessor) drop).celestialMyriad$getTarget();
        if (target != null && !target.equals(player.getUUID())) return false;
        var inv = player.getInventory();
        String id = null;
        boolean matched = false;
        for (int i = 0; i <= inv.items.size(); i++) {
            var stack = i == inv.items.size() ? player.getOffhandItem() : inv.items.get(i);
            if (!(stack.getItem() instanceof DevouringJar jar)) continue;
            var marks = stack.getTagElement(MARKS);
            if (marks == null) continue;
            if (id == null) id = BuiltInRegistries.ITEM.getKey(drop.getItem().getItem()).toString();
            if (!marks.contains(id)) continue;
            matched = true;
            if (jar.magic) {
                var mana = PlayerMana.get(player);
                if (mana.mana < mana.maxMana()) mana.addMana(manaPerStack.get());
                break;
            }
        }
        if (!matched) return false;
        player.take(drop, drop.getItem().getCount());
        drop.discard();
        return true;
    }
}
