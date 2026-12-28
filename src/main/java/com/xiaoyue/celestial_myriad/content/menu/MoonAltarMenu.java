package com.xiaoyue.celestial_myriad.content.menu;

import com.xiaoyue.celestial_core.register.CCItems;
import com.xiaoyue.celestial_myriad.CelestialMyriad;
import com.xiaoyue.celestial_myriad.content.block.moon.MoonBlessing;
import com.xiaoyue.celestial_myriad.content.block.moon.MoonStructure;
import com.xiaoyue.celestial_myriad.content.network.MoonAttributesPayload;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

public class MoonAltarMenu extends AbstractContainerMenu {

    private final SimpleContainer fragment = new SimpleContainer(1);
    private final ContainerLevelAccess access;
    private final Player owner;
    public final DataSlot count = DataSlot.standalone();
    public final DataSlot fullMoon = DataSlot.standalone();
    public final DataSlot used = DataSlot.standalone();
    public CompoundTag attributes = new CompoundTag();
    private int refresh;

    public MoonAltarMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public MoonAltarMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(CMObjects.MOON_ALTAR.get(), id);
        this.access = access;
        owner = inventory.player;
        addDataSlot(count);
        addDataSlot(fullMoon);
        addDataSlot(used);
        addSlot(new Slot(fragment, 0, 197, 45) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(CCItems.CELESTIAL_FRAGMENT.get());
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, 9 + row * 9 + col, 43 + col * 18, 150 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 43 + col * 18, 208));
        }
    }

    @Override
    public void broadcastChanges() {
        if (owner instanceof ServerPlayer player && player.containerMenu == this) {
            var history = MoonBlessing.history(player);
            count.set(history.size());
            fullMoon.set(MoonBlessing.fullMoon(player.level()) ? 1 : 0);
            used.set(MoonBlessing.used(player.level(), history) ? 1 : 0);
            if (refresh-- <= 0) {
                refresh = 9;
                // 部分模组属性不会随实体同步，列表和数值均取自服务端。
                var values = new CompoundTag();
                for (var attr : ForgeRegistries.ATTRIBUTES) {
                    if (!player.getAttributes().hasAttribute(attr)) continue;
                    values.putDouble(ForgeRegistries.ATTRIBUTES.getKey(attr).toString(), player.getAttributeValue(attr));
                }
                if (!values.equals(attributes)) {
                    attributes = values;
                    CelestialMyriad.HANDLER.toClientPlayer(new MoonAttributesPayload(containerId, values), player);
                }
            }
        }
        super.broadcastChanges();
    }

    public void bless(ServerPlayer player, ResourceLocation id) {
        if (player.containerMenu != this || !player.isAlive() || player.isSpectator() || !stillValid(player)) return;
        if (!fragment.getItem(0).is(CCItems.CELESTIAL_FRAGMENT.get()) || !attributes.contains(id.toString())) return;
        var attr = ForgeRegistries.ATTRIBUTES.getValue(id);
        if (attr == null || !MoonBlessing.grant(player, attr)) return;
        fragment.removeItem(0, 1);
        refresh = 0;
        broadcastChanges();
        var level = player.serverLevel();
        level.playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.8F, 1.4F);
        level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1, player.getZ(), 32, 0.5, 0.8, 0.5, 0.04);
    }

    @Override
    public boolean stillValid(Player player) {
        return owner == player && access.evaluate((level, pos) -> level == player.level()
                && player.distanceToSqr(pos.getCenter()) <= 64 && MoonStructure.matches(level, pos), player.level().isClientSide());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index == 0) {
            if (!moveItemStackTo(stack, 1, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide()) clearContainer(player, fragment);
    }
}
