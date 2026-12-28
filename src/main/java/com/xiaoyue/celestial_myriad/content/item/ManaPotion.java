package com.xiaoyue.celestial_myriad.content.item;

import com.xiaoyue.celestial_myriad.content.magic.PlayerMana;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ManaPotion extends Item {

    private final int percent;

    public ManaPotion(Properties props, int percent) {
        super(props);
        this.percent = percent;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var mana = PlayerMana.get(player);
        if (mana.mana >= mana.maxMana()) return InteractionResultHolder.fail(player.getItemInHand(hand));
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!(entity instanceof ServerPlayer player)) return stack;
        var mana = PlayerMana.get(player);
        double max = mana.maxMana();
        if (mana.mana >= max) return stack;
        mana.addMana(max * percent / 100);
        CriteriaTriggers.CONSUME_ITEM.trigger(player, stack);
        player.awardStat(Stats.ITEM_USED.get(this));
        player.gameEvent(GameEvent.DRINK);
        if (player.getAbilities().instabuild) return stack;
        return ItemUtils.createFilledResult(stack, player, Items.GLASS_BOTTLE.getDefaultInstance());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(CMTooltips.manaPotionTooltip.withColor(ChatFormatting.AQUA, percent + "%"));
    }
}
