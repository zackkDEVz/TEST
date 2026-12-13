package com.videogameds.net;

import com.videogameds.DsItem;
import com.videogameds.client.PictoClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

/** Mensagem do chat de desenho. Cliente -> servidor (valida) -> todos os clientes. */
public class PictoMessage {
    public static final int BW = 224, BH = 80, BYTES = BW * BH / 8;

    public final int room;
    public final String sender;
    public final String text;
    public final byte[] bitmap; // pode ser null

    public PictoMessage(int room, String sender, String text, byte[] bitmap) {
        this.room = room; this.sender = sender; this.text = text; this.bitmap = bitmap;
    }

    public static void encode(PictoMessage m, FriendlyByteBuf b) {
        b.writeByte(m.room);
        b.writeUtf(m.sender, 40);
        b.writeUtf(m.text, 100);
        b.writeBoolean(m.bitmap != null);
        if (m.bitmap != null) b.writeByteArray(m.bitmap);
    }

    public static PictoMessage decode(FriendlyByteBuf b) {
        int room = b.readByte();
        String sender = b.readUtf(40);
        String text = b.readUtf(100);
        byte[] bm = b.readBoolean() ? b.readByteArray(BYTES) : null;
        return new PictoMessage(room, sender, text, bm);
    }

    public static void handle(PictoMessage m, Supplier<NetworkEvent.Context> sup) {
        NetworkEvent.Context ctx = sup.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sp = ctx.getSender();
            if (sp != null) {
                if (m.room < 0 || m.room > 3 || !holdsDs(sp)) return;
                if (m.bitmap != null && m.bitmap.length != BYTES) return;
                String text = m.text.length() > 100 ? m.text.substring(0, 100) : m.text;
                ModNetwork.CH.send(PacketDistributor.ALL.noArg(),
                        new PictoMessage(m.room, sp.getGameProfile().getName(), text, m.bitmap));
            } else {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> PictoClient.receive(m));
            }
        });
        ctx.setPacketHandled(true);
    }

    private static boolean holdsDs(ServerPlayer p) {
        for (ItemStack s : p.getInventory().items) if (s.getItem() instanceof DsItem) return true;
        for (ItemStack s : p.getInventory().offhand) if (s.getItem() instanceof DsItem) return true;
        return false;
    }
}
