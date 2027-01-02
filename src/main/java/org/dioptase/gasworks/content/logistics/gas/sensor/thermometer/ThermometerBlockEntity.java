package org.dioptase.gasworks.content.logistics.gas.sensor.thermometer;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;
import cute.ame.celsius.Fluid.Helper.SensorReadings;
import net.createmod.catnip.lang.Lang;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.dioptase.gasworks.content.logistics.gas.sensor.SensorBlockEntity;
import org.dioptase.gasworks.foundation.util.GasworksLang;

import java.util.List;

public class ThermometerBlockEntity extends SensorBlockEntity {
    public ThermometerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {

    }

    //From Create: Power Grid
    private ChatFormatting color(float temperature) {
        var color = ChatFormatting.GREEN;
        if(temperature > 150) {
            color = ChatFormatting.RED;
        } else if(temperature > 125) {
            color = ChatFormatting.YELLOW;
        }
        return color;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        CreateLang.translate("gui.gauge.info_header").forGoggles(tooltip);
        GasworksLang.translate("gui.thermometer.title")
                .style(ChatFormatting.GRAY)
                .forGoggles(tooltip);

        if (!this.readable || !SensorReadings.isReadable(this.reading)) {
            GasworksLang.translate("gui.gauge.unreadable")
                    .style(ChatFormatting.DARK_GRAY)
                    .forGoggles(tooltip);
        } else {
            var temperatureText = GasworksLang.number(this.reading);
            temperatureText
                    .add(Component.literal(" °C"))
                    .style(color((float) this.reading))
                    .forGoggles(tooltip);
        }
        return true;
    }
}
