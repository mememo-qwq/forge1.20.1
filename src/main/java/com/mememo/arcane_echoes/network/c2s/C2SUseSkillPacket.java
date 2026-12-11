package com.mememo.arcane_echoes.network.c2s;

import com.mememo.arcane_echoes.skill.runtime.SkillDispatcher;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class C2SUseSkillPacket {

    private final int slot;

    public C2SUseSkillPacket(int slot) { this.slot = slot; }
    public C2SUseSkillPacket(FriendlyByteBuf buf) { this.slot = buf.readVarInt(); }
    public void encode(FriendlyByteBuf buf) { buf.writeVarInt(slot); }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) SkillDispatcher.dispatch(player, slot);
        });
        ctx.get().setPacketHandled(true);
    }
}