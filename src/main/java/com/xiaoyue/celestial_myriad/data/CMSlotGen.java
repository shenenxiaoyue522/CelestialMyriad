package com.xiaoyue.celestial_myriad.data;

import com.xiaoyue.celestial_myriad.CelestialMyriad;
import dev.xkmc.l2library.compat.curios.CurioEntityBuilder;
import dev.xkmc.l2library.compat.curios.SlotCondition;
import dev.xkmc.l2library.serial.config.RecordDataProvider;
import net.minecraft.data.DataGenerator;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class CMSlotGen extends RecordDataProvider {

    public CMSlotGen(DataGenerator generator) {
        super(generator, "Celestial Myriad Slot Provider");
    }

    @Override
    public void add(BiConsumer<String, Record> map) {
        map.accept(CelestialMyriad.MODID + "/curios/entities/player", new CurioEntityBuilder(
                new ArrayList<>(List.of(new ResourceLocation("player"))),
                new ArrayList<>(List.of("charm", "ring", "necklace")),
                SlotCondition.of()
        ));
    }
}
