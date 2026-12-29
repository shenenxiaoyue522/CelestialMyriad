package com.xiaoyue.celestial_myriad.content.menu;

import com.xiaoyue.celestial_myriad.content.item.DevouringJar;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class DevouringJarMenu extends AbstractContainerMenu {

    private final ItemStack jar;
    private final SimpleContainer marks = new SimpleContainer(DevouringJar.LIMIT);

    public DevouringJarMenu(int id, Inventory inv, ItemStack jar) {
        super(CMObjects.DEVOURING_JAR.get(), id);
        this.jar = jar;
        var tag = jar.getTagElement(DevouringJar.MARKS);
        if (tag != null) {
            for (String key : tag.getAllKeys()) {
                int slot = tag.getInt(key);
                if (slot < 0 || slot >= DevouringJar.LIMIT) continue;
                var name = ResourceLocation.tryParse(key);
                var item = name == null ? Items.BARRIER : BuiltInRegistries.ITEM.getOptional(name).orElse(Items.BARRIER);
                marks.setItem(slot, new ItemStack(item));
            }
        }
        for (int i = 0; i < DevouringJar.LIMIT; i++) {
            addSlot(new Slot(marks, i, 40 + i % 5 * 20, 19 + i / 5 * 19) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }

                @Override
                public boolean mayPickup(Player player) {
                    return false;
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inv, 9 + row * 9 + col, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) addSlot(new Slot(inv, col, 8 + col * 18, 142));
    }

    @Override
    public boolean stillValid(Player player) {
        return !jar.isEmpty() && (player.getMainHandItem() == jar || player.getOffhandItem() == jar);
    }

    @Override
    public void clicked(int index, int button, ClickType type, Player player) {
        if (player.level().isClientSide() || !stillValid(player) || index < 0 || index >= slots.size()) return;
        if (type != ClickType.PICKUP && type != ClickType.QUICK_MOVE) return;
        var stack = getSlot(index).getItem();
        if (stack.isEmpty() || stack == jar) return;
        var tag = jar.getOrCreateTagElement(DevouringJar.MARKS);
        if (index < DevouringJar.LIMIT) {
            tag.getAllKeys().removeIf(key -> tag.getInt(key) == index);
            if (tag.isEmpty()) jar.removeTagKey(DevouringJar.MARKS);
            marks.setItem(index, ItemStack.EMPTY);
        } else {
            String key = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
            if (tag.contains(key) || tag.size() >= DevouringJar.LIMIT) return;
            for (int i = 0; i < DevouringJar.LIMIT; i++) {
                if (!marks.getItem(i).isEmpty()) continue;
                tag.putInt(key, i);
                marks.setItem(i, new ItemStack(stack.getItem()));
                break;
            }
        }
        player.getInventory().setChanged();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
