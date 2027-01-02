package org.dioptase.gasworks.content.logistics.gas.sensor.pressure_gauge;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;
import cute.ame.celsius.Fluid.Helper.SensorReadings;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.dioptase.gasworks.content.logistics.gas.sensor.SensorBlockEntity;
import org.dioptase.gasworks.foundation.util.GasworksLang;

import java.util.List;

public class PressureGaugeBlockEntity extends SensorBlockEntity {
    public PressureGaugeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {

    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        CreateLang.translate("gui.gauge.info_header").forGoggles(tooltip);
        GasworksLang.translate("gui.pressure_gauge.title")
                .style(ChatFormatting.GRAY)
                .forGoggles(tooltip);

        if (!this.readable || !SensorReadings.isReadable(this.reading)) {
            GasworksLang.translate("gui.gauge.unreadable")
                    .style(ChatFormatting.DARK_GRAY)
                    .forGoggles(tooltip);
        } else {
            var temperatureText = GasworksLang.number(this.reading);
            temperatureText
                    .add(Component.literal(" atm"))
                    .forGoggles(tooltip);
        }
        return true;
    }
}
