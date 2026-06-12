package com.ocle_42.randomattribute.net;

import com.ocle_42.randomattribute.RandomAttributes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record ReforgePayload(int inventorySlot, int attributeIndex) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ReforgePayload> TYPE =
            new CustomPacketPayload.Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(RandomAttributes.MOD_NS, "reforge_attribute"));

    public static final StreamCodec<io.netty.buffer.ByteBuf, ReforgePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ReforgePayload::inventorySlot,
            ByteBufCodecs.VAR_INT, ReforgePayload::attributeIndex,
            ReforgePayload::new
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (payload, context) ->
                context.enqueueWork(() ->
                        RandomAttributes.reforgeAttribute(context.player(), payload.inventorySlot(), payload.attributeIndex())));
    }
}
