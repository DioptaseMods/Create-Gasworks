package org.dioptase.gasworks.content.logistics.gas.sensor;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import cute.ame.celsius.Fluid.Helper.SensorReadings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class SensorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {
    private static final float DIAL_STEP = 1.0f / 256.0f;

    public float dialTarget;
    public float dialState;
    public float prevDialState;

    public double reading = SensorReadings.UNREADABLE;
    public boolean readable = false;

    public SensorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("Value", dialTarget);
        compound.putDouble("Reading", reading);
        compound.putBoolean("Readable", readable);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        dialTarget = compound.getFloat("Value");
        readable = compound.getBoolean("Readable");
        if (readable) reading = compound.getDouble("Reading");
        else reading = SensorReadings.UNREADABLE;

        super.read(compound, registries, clientPacket);
    }

    protected void setReadable(boolean readable) {
        this.readable = readable;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level instanceof ServerLevel serverLevel) {
            if ((level.getGameTime() + worldPosition.asLong()) % 5 == 0) {
                if (getBlockState().getBlock() instanceof SensorBlock sensor) {
                    double nextReading = sensor.readAt(serverLevel, worldPosition);

                    float normalizedTarget = (float) ((nextReading - sensor.getDialMin())/(sensor.getDialMax() - sensor.getDialMin()));
                    float nextTarget = Math.clamp(normalizedTarget, 0.0f, 1.1f);

                    if (Math.abs(nextTarget - dialTarget) < DIAL_STEP) {
                        setChanged();
                        sendData();
                    }
                    if (!Double.isNaN(nextReading)) {
                        setReadable(true);
                        if (nextReading != reading || nextTarget != dialTarget) {
                            this.dialTarget = nextTarget;
                            this.reading = nextReading;
                        }
                    } else {
                        this.reading = SensorReadings.UNREADABLE;
                        setReadable(false);
                    }
                    setChanged();
                    sendData();
                }
            }
        }

        prevDialState = dialState;
        dialState += (dialTarget - dialState) * .125f;
        if (dialState > 1 && level.random.nextFloat() < 1 / 2f)
            dialState -= (dialState - 1) * level.random.nextFloat();
    }
}
