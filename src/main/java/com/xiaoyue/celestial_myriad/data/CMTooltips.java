package com.xiaoyue.celestial_myriad.data;

import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipHolder;
import net.minecraft.network.chat.Component;

public class CMTooltips {

    public static TooltipEntry manaTooltip = TooltipEntry.define("Mana cost [%s]");
    public static TooltipEntry cooldownTooltip = TooltipEntry.define("Cooldown [%s]s");
    public static TooltipEntry rangeTooltip = TooltipEntry.define("Range [%s] blocks");
    public static TooltipEntry damageTooltip = TooltipEntry.define("Damage [%s]");
    public static TooltipEntry maxDamageTooltip = TooltipEntry.define("Max damage [%s]");
    public static TooltipEntry speedTooltip = TooltipEntry.define("Speed [%s] blocks/s");

    @SubscribeTooltip(id = "stats")
    public static TooltipHolder statsTooltips = TooltipHolder.define(
            manaTooltip, cooldownTooltip, rangeTooltip, damageTooltip, maxDamageTooltip, speedTooltip);

    public static TooltipEntry materialTooltip = TooltipEntry.define("Crafting material %s");
    public static TooltipEntry reachTooltip = TooltipEntry.define("Increases spell range.");
    public static TooltipEntry forceTooltip = TooltipEntry.define("Boosts projectile and movement speed by %s.");
    public static TooltipEntry thriftTooltip = TooltipEntry.define("Reduces mana cost by %s.");
    public static TooltipEntry powerTooltip = TooltipEntry.define("Damaging spells deal %s more damage.");
    public static TooltipEntry overchargeTooltip = TooltipEntry.define(
            "Increases mana cost by %s and spell damage by %s.");
    public static TooltipEntry edgeTooltip = TooltipEntry.define("Melee damage %s, attack speed %s, spell damage +%s.");
    public static TooltipEntry greaterEdgeTooltip = TooltipEntry.define(
            "Melee damage %s, attack speed %s, spell damage +%s.");
    public static TooltipEntry hasteTooltip = TooltipEntry.define(
            "Mine blocks suited to common tools %s times faster.");
    public static TooltipEntry harvestTooltip = TooltipEntry.define("Harvest blocks with diamond-tier tools.");
    public static TooltipEntry tillTooltip = TooltipEntry.define("Use the wand on soil to till it.");

    @SubscribeTooltip(id = "extensions")
    public static TooltipHolder extensionsTooltips = TooltipHolder.define(
            materialTooltip, reachTooltip, forceTooltip, thriftTooltip, powerTooltip, overchargeTooltip,
            edgeTooltip, greaterEdgeTooltip, hasteTooltip, harvestTooltip, tillTooltip);

    public static TooltipEntry altarBuildTooltip = TooltipEntry.define(
            "Sneak and use an Altar Wand on the core to build the altar.");
    public static TooltipEntry manaPotionTooltip = TooltipEntry.define("Restores %s of your maximum mana.");
    public static TooltipEntry blankPressTooltip = TooltipEntry.define("Combine with a material in the Seal Press.");
    public static TooltipEntry pressMaterialTooltip = TooltipEntry.define("Place the crafting material here.");
    public static TooltipEntry wandEmptyTooltip = TooltipEntry.define("Use a Wand Desk to equip a seal.");
    public static TooltipEntry selectedSpellTooltip = TooltipEntry.define("Selected %s · %s mana");
    public static TooltipEntry selectedChannelTooltip = TooltipEntry.define("Selected %s · %s mana/s");
    public static TooltipEntry noManaTooltip = TooltipEntry.define("Need %s more mana.");

    @SubscribeTooltip(id = "items")
    public static TooltipHolder itemsTooltips = TooltipHolder.define(
            manaPotionTooltip, blankPressTooltip, pressMaterialTooltip, wandEmptyTooltip, altarBuildTooltip,
            selectedSpellTooltip, selectedChannelTooltip, noManaTooltip);

    public static TooltipEntry sourceGearTooltip = TooltipEntry.define("Place enchanted gear here.");
    public static TooltipEntry targetGearTooltip = TooltipEntry.define("Place the gear that will receive the enchantments here.");
    public static TooltipEntry previewGearTooltip = TooltipEntry.define("Transfer preview");
    public static TooltipEntry transferTooltip = TooltipEntry.define("Transfer");
    public static TooltipEntry transferCostTooltip = TooltipEntry.define("Cost: %s levels");
    public static TooltipEntry noTransferTooltip = TooltipEntry.define("No valid enchants");
    public static TooltipEntry takeGearTooltip = TooltipEntry.define("Collect result");

    @SubscribeTooltip(id = "enchantment_desk")
    public static TooltipHolder enchantmentDeskTooltips = TooltipHolder.define(
            sourceGearTooltip, targetGearTooltip, previewGearTooltip, transferTooltip, transferCostTooltip,
            noTransferTooltip, takeGearTooltip);

    public static TooltipEntry fillBlockTooltip = TooltipEntry.define(
            "Hold a single-block building material in your off hand.");
    public static TooltipEntry fillStartTooltip = TooltipEntry.define(
            "First corner: %s · Right-click the opposite corner.");
    public static TooltipEntry fillCancelTooltip = TooltipEntry.define("Selection cleared.");
    public static TooltipEntry fillLimitTooltip = TooltipEntry.define("Select an area of at most %s blocks.");
    public static TooltipEntry fillBoundsTooltip = TooltipEntry.define(
            "The area must be loaded and within the world bounds.");
    public static TooltipEntry fillRefillTooltip = TooltipEntry.define(
            "Placed %s blocks. Refill your off hand and right-click a block to continue.");
    public static TooltipEntry fillDoneTooltip = TooltipEntry.define("Placed %s blocks.");

    @SubscribeTooltip(id = "fill")
    public static TooltipHolder fillTooltips = TooltipHolder.define(
            fillBlockTooltip, fillStartTooltip, fillCancelTooltip, fillLimitTooltip, fillBoundsTooltip,
            fillRefillTooltip, fillDoneTooltip);

    public static TooltipEntry altarEmptyTooltip = TooltipEntry.define("Place the infusion input on the altar core.");
    public static TooltipEntry altarBusyTooltip = TooltipEntry.define("The altar is already infusing.");
    public static TooltipEntry altarCompleteTooltip = TooltipEntry.define("%s is already complete.");
    public static TooltipEntry altarMaterialsTooltip = TooltipEntry.define("Missing materials for %s: %s");
    public static TooltipEntry altarBlockedTooltip = TooltipEntry.define("Insufficient space. Check (%s, %s, %s).");
    public static TooltipEntry altarDeniedTooltip = TooltipEntry.define("Cannot build the altar here.");
    public static TooltipEntry altarTemplateTooltip = TooltipEntry.define("Altar template unavailable.");
    public static TooltipEntry altarBuiltTooltip = TooltipEntry.define("Built %s with %s blocks.");
    public static TooltipEntry altarRequiredTooltip = TooltipEntry.define("Requires at least %s.");

    @SubscribeTooltip(id = "altar")
    public static TooltipHolder altarTooltips = TooltipHolder.define(
            altarEmptyTooltip, altarBusyTooltip, altarCompleteTooltip, altarMaterialsTooltip,
            altarBlockedTooltip, altarDeniedTooltip, altarTemplateTooltip, altarBuiltTooltip,
            altarRequiredTooltip);

    @SubscribeTooltip(id = "altar_levels")
    public static TooltipHolder altarLevelTooltips = TooltipHolder.define(
            TooltipEntry.define("Basic Altar"),
            TooltipEntry.define("Intermediate Altar"),
            TooltipEntry.define("Advanced Altar"));

    public static Component altarLevel(int level) {
        return altarLevelTooltips.get(level - 1).get();
    }

    public static TooltipEntry leylinePausedTooltip = TooltipEntry.define("Redstone signal • Production paused");
    public static TooltipEntry leylineSlotTooltip = TooltipEntry.define("Unused • Place an ore sample on a pedestal");
    public static TooltipEntry leylineNoStoneTooltip = TooltipEntry.define("Paused • Add stone to the barrel.");
    public static TooltipEntry leylineReadyTooltip = TooltipEntry.define("Ready • Waiting for stone");
    public static TooltipEntry leylineSampleTooltip = TooltipEntry.define("Place an ore block on the pedestal.");
    public static TooltipEntry leylineStartTooltip = TooltipEntry.define("%s • Starting next cycle");
    public static TooltipEntry leylineGrowthTooltip = TooltipEntry.define("%s · %s");
    public static TooltipEntry leylineTimeTooltip = TooltipEntry.define("%ss left");
    public static TooltipEntry leylineFullTooltip = TooltipEntry.define("Ready • Make room in the barrel");

    @SubscribeTooltip(id = "leyline")
    public static TooltipHolder leylineTooltips = TooltipHolder.define(
            leylinePausedTooltip, leylineSlotTooltip, leylineNoStoneTooltip, leylineReadyTooltip,
            leylineSampleTooltip, leylineStartTooltip, leylineGrowthTooltip, leylineTimeTooltip,
            leylineFullTooltip);

    // 按 Direction#get2DDataValue 排列
    @SubscribeTooltip(id = "leyline_directions")
    public static TooltipHolder leylineDirectionTooltips = TooltipHolder.define(
            TooltipEntry.define("South · "),
            TooltipEntry.define("West · "),
            TooltipEntry.define("North · "),
            TooltipEntry.define("East · "));

    public static TooltipEntry warpIncompleteTooltip = TooltipEntry.define(
            "Incomplete altar. Sneak and use an Altar Wand on the core to finish it.");
    public static TooltipEntry warpTravelTooltip = TooltipEntry.define("Warp");
    public static TooltipEntry warpPearlTooltip = TooltipEntry.define("Insert a Warp Pearl");
    public static TooltipEntry warpReadyTooltip = TooltipEntry.define("This dimension · Feet XYZ");
    public static TooltipEntry warpInvalidTooltip = TooltipEntry.define("Enter valid coordinates");
    public static TooltipEntry warpUnsafeTooltip = TooltipEntry.define("Destination obstructed");
    public static TooltipEntry warpCostTooltip = TooltipEntry.define("Mana %s / %s");
    public static TooltipEntry warpManaTooltip = TooltipEntry.define("Need %s more mana");

    @SubscribeTooltip(id = "warp")
    public static TooltipHolder warpTooltips = TooltipHolder.define(
            warpIncompleteTooltip, warpTravelTooltip, warpPearlTooltip, warpReadyTooltip, warpInvalidTooltip,
            warpUnsafeTooltip, warpCostTooltip, warpManaTooltip);

    public static TooltipEntry moonTitleTooltip = TooltipEntry.define("Full Moon Blessing");
    public static TooltipEntry moonConfirmTooltip = TooltipEntry.define("Bless");
    public static TooltipEntry moonWaitTooltip = TooltipEntry.define("Await a full moon at night");
    public static TooltipEntry moonUsedTooltip = TooltipEntry.define("Already blessed this full moon");
    public static TooltipEntry moonLimitTooltip = TooltipEntry.define("All 10 blessings received");
    public static TooltipEntry moonFragmentTooltip = TooltipEntry.define("Insert 1 Celestial Fragment");
    public static TooltipEntry moonSelectTooltip = TooltipEntry.define("Select an attribute");
    public static TooltipEntry moonReadyTooltip = TooltipEntry.define("Permanent ×1.05 · Costs 1 fragment");
    public static TooltipEntry moonPreviewTooltip = TooltipEntry.define("%s → %s");
    public static TooltipEntry moonUnchangedTooltip = TooltipEntry.define("No change at the current value");
    public static TooltipEntry moonCountTooltip = TooltipEntry.define("Blessings %s/%s");

    @SubscribeTooltip(id = "moon")
    public static TooltipHolder moonTooltips = TooltipHolder.define(
            moonTitleTooltip, moonConfirmTooltip, moonWaitTooltip, moonUsedTooltip, moonLimitTooltip,
            moonFragmentTooltip, moonSelectTooltip, moonReadyTooltip, moonPreviewTooltip,
            moonUnchangedTooltip, moonCountTooltip);

    public static TooltipEntry deskControlsTooltip = TooltipEntry.define("L: fit / R: remove");
    public static TooltipEntry deskWandTooltip = TooltipEntry.define("Place the wand here.");
    public static TooltipEntry deskSealTooltip = TooltipEntry.define("Place a seal here to install it.");
    public static TooltipEntry deskMainTooltip = TooltipEntry.define("Main spell · Slot %s");
    public static TooltipEntry deskExtensionTooltip = TooltipEntry.define("Extension · Slot %s");
    public static TooltipEntry deskNeedsMainTooltip = TooltipEntry.define("Install a seal in the top slot of this column first.");
    public static TooltipEntry deskInstallTooltip = TooltipEntry.define(
            "Place a matching seal in the left input, then left-click here.");
    public static TooltipEntry deskIncompatibleTooltip = TooltipEntry.define(
            "This extension is incompatible with the current loadout.");
    public static TooltipEntry deskSelectTooltip = TooltipEntry.define("Left-click to select");
    public static TooltipEntry deskRemoveTooltip = TooltipEntry.define("Right-click to retrieve");
    public static TooltipEntry deskRemoveExtensionsTooltip = TooltipEntry.define("Remove extensions first");

    @SubscribeTooltip(id = "desk")
    public static TooltipHolder deskTooltips = TooltipHolder.define(
            deskControlsTooltip, deskWandTooltip, deskSealTooltip, deskMainTooltip, deskExtensionTooltip,
            deskNeedsMainTooltip, deskInstallTooltip, deskIncompatibleTooltip, deskSelectTooltip,
            deskRemoveTooltip, deskRemoveExtensionsTooltip);

    public static TooltipEntry jeiCoreTooltip = TooltipEntry.define(
            "Place on the core and use the Radiant Crystal Wand.");
    public static TooltipEntry jeiPedestalTooltip = TooltipEntry.define("Place on a separate pedestal in any order.");
    public static TooltipEntry jeiLeylineTooltip = TooltipEntry.define("Leyline Altar");
    public static TooltipEntry jeiLeylineTimeTooltip = TooltipEntry.define("→ %ss →");
    public static TooltipEntry jeiInfusionTooltip = TooltipEntry.define("Byakuya Infusion");
    public static TooltipEntry jeiLevelTooltip = TooltipEntry.define("Minimum altar tier");
    public static TooltipEntry jeiManaTooltip = TooltipEntry.define("Mana cost");

    @SubscribeTooltip(id = "jei")
    public static TooltipHolder jeiTooltips = TooltipHolder.define(
            jeiCoreTooltip, jeiPedestalTooltip, jeiLeylineTooltip, jeiLeylineTimeTooltip,
            jeiInfusionTooltip, jeiLevelTooltip, jeiManaTooltip);
}
