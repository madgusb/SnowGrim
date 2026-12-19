package ac.grim.grimac.checks.impl.autoclicker;

import ac.grim.grimac.checks.Check;
import ac.grim.grimac.checks.CheckData;
import ac.grim.grimac.checks.type.PacketCheck;
import ac.grim.grimac.player.GrimPlayer;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import org.jetbrains.annotations.NotNull;

@CheckData(name = "AutoClickerB", experimental = true)
public class AutoClickerB extends Check implements PacketCheck {
    public static final long MAX_DELTA = 500_000L;

    private Long lastClick = null;
    private Long lastDelay = null;

    public AutoClickerB(@NotNull GrimPlayer player) {
        super(player);
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.CLICK_WINDOW) return;

        final long now = System.nanoTime();

        if (lastClick != null) {
            long delay = now - lastClick;

            if (delay >= AutoClickerA.MAX_DIFF && lastDelay != null) {
                long delta = Math.abs(delay - lastDelay);

                if (delta < MAX_DELTA) {
                    if (flagAndAlert(String.format("delay=%.3fms, delta=%.3fms",
                            delay / 1_000_000.0,
                            delta / 1_000_000.0))) {
                        // Cancel the packet
                        if (shouldModifyPackets()) {
                            event.setCancelled(true);
                            player.onPacketCancel();
                        }
                    }
                }
            }
            lastDelay = delay;
        }

        lastClick = now;
    }
}
