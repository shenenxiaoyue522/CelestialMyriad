package com.xiaoyue.celestial_myriad.content.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.xiaoyue.celestial_myriad.CMyriadClient;
import com.xiaoyue.celestial_myriad.content.block.byakuya.ByakuyaAltarCoreBlockEntity;
import com.xiaoyue.celestial_myriad.content.block.byakuya.ByakuyaAltarStructure;
import com.xiaoyue.celestial_myriad.content.block.leyline.LeylineAltarBlockEntity;
import com.xiaoyue.celestial_myriad.content.block.leyline.LeylineStructure;
import com.xiaoyue.celestial_myriad.content.block.moon.MoonAltarBlock;
import com.xiaoyue.celestial_myriad.content.block.moon.MoonStructure;
import com.xiaoyue.celestial_myriad.content.block.warp.WarpAltarBlock;
import com.xiaoyue.celestial_myriad.content.block.warp.WarpStructure;
import com.xiaoyue.celestial_myriad.content.client.renderer.item.WandHandPose;
import com.xiaoyue.celestial_myriad.content.magic.PlayerMana;
import com.xiaoyue.celestial_myriad.content.magic.WandSpells;
import com.xiaoyue.celestial_myriad.content.magic.extension.ToolActionExtension;
import com.xiaoyue.celestial_myriad.data.CMTooltips;
import com.xiaoyue.celestial_myriad.register.CMSpellExtensions;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class InfusionWand extends Item {

    public InfusionWand(Properties props) {
        super(props);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new WandHandPose());
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot != EquipmentSlot.MAINHAND) return super.getAttributeModifiers(slot, stack);
        var melee = WandSpells.active(stack).melee();
        if (melee == null) return super.getAttributeModifiers(slot, stack);
        return ImmutableMultimap.of(
                Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Wand damage",
                        melee.attackDamageBonus(), AttributeModifier.Operation.ADDITION),
                Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Wand speed",
                        melee.speed.get() - 4, AttributeModifier.Operation.ADDITION));
    }

    private static boolean isMineable(BlockState state) {
        return state.is(BlockTags.MINEABLE_WITH_PICKAXE) || state.is(BlockTags.MINEABLE_WITH_AXE)
                || state.is(BlockTags.MINEABLE_WITH_SHOVEL) || state.is(BlockTags.MINEABLE_WITH_HOE);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (isMineable(state) && WandSpells.active(stack).has(CMSpellExtensions.HASTE)) return CMSpellExtensions.HASTE.speed();
        return super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return isMineable(state) && WandSpells.active(stack).has(CMSpellExtensions.HARVEST)
                && CMSpellExtensions.HARVEST.canHarvest(state);
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ToolAction action) {
        var loadout = WandSpells.active(stack);
        if (loadout.first() instanceof ToolActionExtension first && first.action == action) return true;
        if (loadout.second() instanceof ToolActionExtension second && second.action == action) return true;
        return loadout.has(CMSpellExtensions.HARVEST) && (action == ToolActions.PICKAXE_DIG || action == ToolActions.AXE_DIG
                || action == ToolActions.SHOVEL_DIG || action == ToolActions.HOE_DIG);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
        var player = ctx.getPlayer();
        if (player == null || !player.isShiftKeyDown()) return InteractionResult.PASS;
        var level = ctx.getLevel();
        var pos = ctx.getClickedPos();
        var be = level.getBlockEntity(pos);
        if (be instanceof ByakuyaAltarCoreBlockEntity core) {
            if (level instanceof ServerLevel server) {
                if (core.isCrafting()) player.displayClientMessage(CMTooltips.altarBusyTooltip.get(), true);
                else ByakuyaAltarStructure.build(server, pos, player);
            }
        } else if (be instanceof LeylineAltarBlockEntity) {
            if (level instanceof ServerLevel server) LeylineStructure.build(server, pos, player);
        } else if (level.getBlockState(pos).getBlock() instanceof WarpAltarBlock) {
            if (level instanceof ServerLevel server) WarpStructure.build(server, pos, player);
        } else if (level.getBlockState(pos).getBlock() instanceof MoonAltarBlock) {
            if (level instanceof ServerLevel server) MoonStructure.build(server, pos, player);
        } else return InteractionResult.PASS;
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        var player = ctx.getPlayer();
        if (player == null || player.isShiftKeyDown()) return InteractionResult.PASS;
        var level = ctx.getLevel();
        var loadout = WandSpells.active(ctx.getItemInHand());
        if (loadout.first() instanceof ToolActionExtension first && first.useOn(ctx)
                || loadout.second() instanceof ToolActionExtension second && second.useOn(ctx)) {
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        var loadout = WandSpells.active(stack);
        var spell = loadout.spell();
        if (spell != null && spell.isOnCooldown(player)) return InteractionResultHolder.fail(stack);
        if (spell != null && (spell.channelInterval() > 0 || spell.chargeTicks() > 0)) {
            if (player.isUsingItem()) return InteractionResultHolder.fail(stack);
            if (level instanceof ServerLevel server) {
                if (spell.chargeTicks() > 0) {
                    if (!spell.hasMana(player, loadout.cost())) return InteractionResultHolder.fail(stack);
                } else if (!spell.cast(server, player, loadout)) return InteractionResultHolder.fail(stack);
                player.startUsingItem(hand);
            }
            return InteractionResultHolder.consume(stack);
        }
        if (level instanceof ServerLevel server) {
            if (spell == null) player.displayClientMessage(CMTooltips.wandEmptyTooltip.get(), true);
            else spell.cast(server, player, loadout);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        var spell = WandSpells.active(stack).spell();
        return spell != null && (spell.channelInterval() > 0 || spell.chargeTicks() > 0) ? Integer.MAX_VALUE : 0;
    }

    @Override
    public boolean canContinueUsing(ItemStack oldStack, ItemStack newStack) {
        return ItemStack.isSameItemSameTags(oldStack, newStack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (!(level instanceof ServerLevel server) || !(entity instanceof Player player)) return;
        var loadout = WandSpells.active(stack);
        var spell = loadout.spell();
        if (spell == null || !player.isAlive() || player.isSpectator()) {
            player.stopUsingItem();
            return;
        }
        int age = player.getTicksUsingItem();
        if (spell.chargeTicks() > 0) {
            if (age == spell.chargeTicks()) {
                server.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 0.8F, 1.6F);
            }
            return;
        }
        if (spell.channelInterval() == 0) {
            player.stopUsingItem();
            return;
        }
        if (age == 0 || age % spell.channelInterval() != 0) return;
        if (PlayerMana.get(player).availableMana() < loadout.cost() || !spell.cast(server, player, loadout)) {
            player.stopUsingItem();
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remaining) {
        if (!(level instanceof ServerLevel server) || !(entity instanceof Player player)) return;
        if (!player.isAlive() || player.isSpectator() || player.getItemInHand(player.getUsedItemHand()) != stack) return;
        var loadout = WandSpells.active(stack);
        var spell = loadout.spell();
        if (spell != null && spell.chargeTicks() > 0) spell.cast(server, player, loadout);
    }

    @Override
    public void onStopUsing(ItemStack stack, LivingEntity entity, int count) {
        if (!(entity instanceof Player player) || player.level().isClientSide()) return;
        var spell = WandSpells.active(stack).spell();
        if (spell != null && spell.channelInterval() > 0) spell.startCooldown(player);
    }

    public static void cycle(Player player, boolean up) {
        var wand = WandSpells.held(player);
        if (wand.isEmpty() || !player.isAlive() || player.isSpectator()) return;
        int start = WandSpells.selected(wand);
        for (int i = 1; i <= WandSpells.SIZE; i++) {
            int slot = Math.floorMod(start + (up ? i : -i), WandSpells.SIZE);
            var loadout = WandSpells.get(wand, slot);
            if (loadout.spell() == null) continue;
            if (slot == start) return;
            if (player.isUsingItem() && player.getItemInHand(player.getUsedItemHand()) == wand) player.stopUsingItem();
            WandSpells.select(wand, slot);
            int interval = loadout.spell().channelInterval();
            if (interval > 0) {
                player.displayClientMessage(CMTooltips.selectedChannelTooltip.get(
                        loadout.spell().title(), loadout.cost() * 20 / interval), true);
            } else {
                player.displayClientMessage(CMTooltips.selectedSpellTooltip.get(
                        loadout.spell().title(), loadout.cost()), true);
            }
            return;
        }
        player.displayClientMessage(CMTooltips.wandEmptyTooltip.get(), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        var loadout = WandSpells.active(stack);
        if (loadout.spell() == null) tooltip.add(CMTooltips.wandEmptyTooltip.withGray());
        else {
            tooltip.add(loadout.spell().title().copy().withStyle(ChatFormatting.AQUA));
            Player player = level != null && level.isClientSide ? CMyriadClient.player() : null;
            loadout.spell().appendTooltip(tooltip, loadout.stats(player));
            if (loadout.first() != null) tooltip.add(loadout.first().seal().getDescription().copy().withStyle(style -> style.withColor(loadout.first().color)));
            if (loadout.second() != null) tooltip.add(loadout.second().seal().getDescription().copy().withStyle(style -> style.withColor(loadout.second().color)));
        }
    }
}
