package com.xiaoyue.celestial_myriad.content.menu;

import com.xiaoyue.celestial_myriad.content.item.ManaWand;
import com.xiaoyue.celestial_myriad.register.CMBlocks;
import com.xiaoyue.celestial_myriad.register.CMObjects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.state.BlockState;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.HashMap;
import java.util.Set;

public class EnchantmentDeskMenu extends ItemCombinerMenu {

    private ItemStack preview = ItemStack.EMPTY;

    public EnchantmentDeskMenu(int id, Inventory inv) {
        this(id, inv, ContainerLevelAccess.NULL);
    }

    public EnchantmentDeskMenu(int id, Inventory inv, ContainerLevelAccess access) {
        super(CMObjects.ENCHANTMENT_DESK.get(), id, inv, access);
    }

    @Override
    protected ItemCombinerMenuSlotDefinition createInputSlotDefinitions() {
        return ItemCombinerMenuSlotDefinition.create()
                .withSlot(0, 24, 25, stack -> equipment(stack) && stack.isEnchanted())
                .withSlot(1, 70, 25, EnchantmentDeskMenu::equipment)
                .withResultSlot(2, 136, 25).build();
    }

    private static boolean equipment(ItemStack stack) {
        if (stack.isEmpty() || stack.is(Items.BOOK) || stack.is(Items.ENCHANTED_BOOK)) return false;
        return stack.getMaxDamage() > 0 || Equipable.get(stack) != null || stack.getEnchantmentValue() > 0
                || stack.getItem().isEnchantable(stack) || stack.getItem() instanceof ICurioItem
                || stack.getItem() instanceof ManaWand;
    }

    @Override
    protected boolean canMoveIntoInputSlots(ItemStack stack) {
        return equipment(stack);
    }

    private static boolean compatible(Enchantment enchantment, Set<Enchantment> existing) {
        for (var other : existing) {
            if (other != enchantment && !enchantment.isCompatibleWith(other)) return false;
        }
        return true;
    }

    private ItemStack transfer(ItemStack source) {
        var target = inputSlots.getItem(1);
        if (!equipment(source) || source.getCount() != 1 || !source.isEnchanted() || !equipment(target)) return ItemStack.EMPTY;
        var result = target.copyWithCount(1);
        var existing = new HashMap<>(target.getAllEnchantments());
        var tags = result.getEnchantmentTags();
        var remaining = source.getEnchantmentTags();
        int count = remaining.size();
        // 直接移动附魔条目，保留模组附加的数据和无法识别的附魔。
        var it = remaining.iterator();
        while (it.hasNext()) {
            var entry = (CompoundTag) it.next();
            var id = EnchantmentHelper.getEnchantmentId(entry);
            if (id == null) continue;
            var enchantment = BuiltInRegistries.ENCHANTMENT.get(id);
            int level = EnchantmentHelper.getEnchantmentLevel(entry);
            if (enchantment == null || existing.getOrDefault(enchantment, 0) >= level) continue;
            if (!enchantment.canEnchant(result) || !compatible(enchantment, existing.keySet())) continue;
            tags.removeIf(tag -> id.equals(EnchantmentHelper.getEnchantmentId((CompoundTag) tag)));
            tags.add(entry);
            existing.put(enchantment, level);
            it.remove();
        }
        if (remaining.size() == count) return ItemStack.EMPTY;
        if (remaining.isEmpty()) source.removeTagKey("Enchantments");
        result.addTagElement("Enchantments", tags);
        return result;
    }

    @Override
    public void createResult() {
        preview = transfer(inputSlots.getItem(0).copy());
    }

    public ItemStack preview() {
        return resultSlots.isEmpty() ? preview : ItemStack.EMPTY;
    }

    public int cost() {
        return inputSlots.getItem(1).isEnchanted() ? 30 : 10;
    }

    public boolean canTransfer() {
        return !preview().isEmpty() && (player.getAbilities().instabuild || player.experienceLevel >= cost());
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id != 0 || player != this.player || player.level().isClientSide() || player.isSpectator()
                || !player.isAlive() || !stillValid(player) || !canTransfer()) return false;
        var source = inputSlots.getItem(0).copy();
        var result = transfer(source);
        if (!ItemStack.matches(result, preview)) {
            preview = result;
            return false;
        }
        if (!player.getAbilities().instabuild) {
            int level = player.experienceLevel;
            player.giveExperienceLevels(-cost());
            if (player.experienceLevel >= level) return false;
        }
        resultSlots.setItem(0, result);
        inputSlots.removeItem(1, 1);
        inputSlots.setItem(0, source);
        access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE,
                SoundSource.BLOCKS, 1.0F, 1.0F));
        broadcastChanges();
        return true;
    }

    @Override
    protected boolean mayPickup(Player player, boolean hasStack) {
        return hasStack;
    }

    @Override
    protected void onTake(Player player, ItemStack stack) {
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != resultSlots && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide()) clearContainer(player, resultSlots);
    }

    @Override
    protected boolean isValidBlock(BlockState state) {
        return state.is(CMBlocks.ENCHANTMENT_DESK.get());
    }
}
