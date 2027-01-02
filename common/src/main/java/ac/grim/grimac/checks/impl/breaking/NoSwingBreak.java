package ac.grim.grimac.checks.impl.breaking;

import ac.grim.grimac.checks.Check;
import ac.grim.grimac.checks.CheckData;
import ac.grim.grimac.checks.type.BlockBreakCheck;
import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.utils.anticheat.update.BlockBreak;
import ac.grim.grimac.utils.nmsutil.BlockBreakSpeed;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import com.github.retrooper.packetevents.protocol.player.DiggingAction;

@CheckData(name = "NoSwingBreak", description = "Did not swing while breaking block", experimental = true)
public class NoSwingBreak extends Check implements BlockBreakCheck {
    private boolean sentAnimation;
    private boolean sentBreak;
    private boolean digging;

    public NoSwingBreak(GrimPlayer playerData) {
        super(playerData);
    }

    @Override
    public void onBlockBreak(BlockBreak blockBreak) {
        if (blockBreak.action != DiggingAction.CANCELLED_DIGGING) {
            sentBreak = true;
        }

        if (player.getClientVersion().isOlderThan(ClientVersion.V_1_21_2)) return;

        if (blockBreak.action == DiggingAction.START_DIGGING) {
            digging = BlockBreakSpeed.getBlockDamage(player, blockBreak.block) < 1;
        } else if (blockBreak.action == DiggingAction.CANCELLED_DIGGING
                || blockBreak.action == DiggingAction.FINISHED_DIGGING) {
            digging = false;
        }
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (isAnimation(event.getPacketType())) {
            sentAnimation = true;
        }

        boolean isTick = isTickPacket(event.getPacketType());

        if (isTick) {
            if ((sentBreak || digging) && !sentAnimation) {
                flagAndAlert();
            }

            sentAnimation = sentBreak = false;
        }
    }
}
