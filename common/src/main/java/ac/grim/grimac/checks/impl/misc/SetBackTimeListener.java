package ac.grim.grimac.checks.impl.misc;

import ac.grim.grimac.checks.Check;
import ac.grim.grimac.checks.CheckData;
import ac.grim.grimac.checks.type.PostPredictionCheck;
import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.utils.anticheat.update.PredictionComplete;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@CheckData(name = "SetBackTimeListener", description = "Time' SetBack Move's Listener")
public class SetBackTimeListener extends Check implements PostPredictionCheck {
    private static final ConcurrentHashMap<UUID, Long> unBlockTime = new ConcurrentHashMap<>();
    private static final long USE_WINDOW = TimeUnit.SECONDS.toNanos(1);

    private volatile boolean hasUsed;
    private volatile long lastUseTime;

    public SetBackTimeListener(GrimPlayer player) {
        super(player);
    }

    @Override
    public void onPredictionComplete(final PredictionComplete predictionComplete) {
        Long unblock = unBlockTime.get(player.getUniqueId());
        if (unblock == null) return;

        if (unblock - System.nanoTime() > 0) {
            player.getSetbackTeleportUtil().executeNonSimulatingSetback();
        } else {
            unBlockTime.remove(player.getUniqueId(), unblock);
        }
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        if (event.getPacketType() == PacketType.Play.Server.OPEN_WINDOW) {
            if (hasUsed && System.nanoTime() - lastUseTime < USE_WINDOW) {
                player.isUseExemptGui = true;
            }
        } else if (event.getPacketType() == PacketType.Play.Server.CLOSE_WINDOW) {
            player.isUseExemptGui = false;
        }
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacketType() == PacketType.Play.Client.USE_ITEM
                || event.getPacketType() == PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT
                || event.getPacketType() == PacketType.Play.Client.INTERACT_ENTITY) {
            lastUseTime = System.nanoTime();
            hasUsed = true;
        } else if (event.getPacketType() == PacketType.Play.Client.CLOSE_WINDOW) {
            player.isUseExemptGui = false;
        }
    }

    public static boolean addSetBack(UUID uuid, long nanos) {
        long block = System.nanoTime() + nanos;
        long result = unBlockTime.merge(uuid, block, (old, neu) -> neu - old > 0 ? neu : old);
        return result == block;
    }
}
