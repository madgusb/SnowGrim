package ac.grim.grimac.checks.impl.autoclicker;

import ac.grim.grimac.checks.Check;
import ac.grim.grimac.checks.CheckData;
import ac.grim.grimac.checks.type.PacketCheck;
import ac.grim.grimac.player.GrimPlayer;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import org.jetbrains.annotations.NotNull;

@CheckData(name = "AutoClickerA", experimental = true)
public class AutoClickerA extends Check implements PacketCheck {
    public static final long MAX_DIFF = 1_000_000L;

    private Long lastClick = null;

    public AutoClickerA(@NotNull GrimPlayer player) {
        super(player);
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.CLICK_WINDOW) return;

        final long now = System.nanoTime();

        if (lastClick != null) {
            long diff = now - lastClick;

            if (diff < MAX_DIFF) {
                if (flagAndAlert(String.format("diff=%.3fms",
                        diff / 1_000_000.0))) {
                    // Cancel the packet
                    if (shouldModifyPackets()) {
                        event.setCancelled(true);
                        player.onPacketCancel();
                    }
                }
            }
        }

        lastClick = now;
    }
}
