package de.enginegames.electronicsmod.registry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.enginegames.electronicsmod.ElectronicsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, ElectronicsMod.MOD_ID);

    /** Primary component value (Ohm, Farad, Ampere, state of charge...). */
    public static final RegistryObject<DataComponentType<Double>> VALUE = COMPONENTS.register("value",
            () -> DataComponentType.<Double>builder().persistent(Codec.DOUBLE).networkSynchronized(ByteBufCodecs.DOUBLE).build());

    /** Soldering iron tip temperature in °C. */
    public static final RegistryObject<DataComponentType<Integer>> HEAT = COMPONENTS.register("heat",
            () -> DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    /** Multimeter measuring mode. */
    public static final RegistryObject<DataComponentType<Integer>> METER_MODE = COMPONENTS.register("meter_mode",
            () -> DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    /** Position of the black (COM) multimeter probe. */
    public static final RegistryObject<DataComponentType<Probe>> PROBE = COMPONENTS.register("probe",
            () -> DataComponentType.<Probe>builder().persistent(Probe.CODEC).networkSynchronized(Probe.STREAM_CODEC).build());

    public record Probe(BlockPos pos, int terminal) {
        public static final Codec<Probe> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(Probe::pos),
                Codec.INT.fieldOf("terminal").forGetter(Probe::terminal)).apply(i, Probe::new));
        public static final StreamCodec<io.netty.buffer.ByteBuf, Probe> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, Probe::pos, ByteBufCodecs.VAR_INT, Probe::terminal, Probe::new);
    }

    private ModDataComponents() {
    }
}
