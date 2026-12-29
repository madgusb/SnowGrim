package ac.grim.grimac.checks.impl.aura;

import ac.grim.grimac.checks.Check;
import ac.grim.grimac.checks.CheckData;
import ac.grim.grimac.checks.type.PacketCheck;
import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.utils.collisions.datatypes.SimpleCollisionBox;
import ac.grim.grimac.utils.data.packetentity.PacketEntity;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerFlying;
import org.jetbrains.annotations.NotNull;

@CheckData(name = "AuraPoint", experimental = true)
public class AuraPoint extends Check implements PacketCheck {
    private boolean rotated;
    private Double lastDiff = null;

    public AuraPoint(@NotNull GrimPlayer player) {
        super(player);
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (WrapperPlayClientPlayerFlying.isFlying(event.getPacketType())) {
            WrapperPlayClientPlayerFlying flying = new WrapperPlayClientPlayerFlying(event);

            if (flying.hasRotationChanged()) {
                rotated = true;
            }
        }

        if (event.getPacketType() == PacketType.Play.Client.INTERACT_ENTITY) {
            WrapperPlayClientInteractEntity packet = new WrapperPlayClientInteractEntity(event);

            if (packet.getAction() == WrapperPlayClientInteractEntity.InteractAction.ATTACK) {
                PacketEntity entity = player.compensatedEntities.getEntity(packet.getEntityId());

                if (entity != null && rotated) {
                    double[] offset = getRotationOffset(entity);

                    double yawDiff = Math.abs(offset[0]);
                    double pitchDiff = Math.abs(offset[1]);
                    double totalDiff = Math.hypot(yawDiff, pitchDiff);

                    if (lastDiff != null && totalDiff == lastDiff) {
                        flagAndAlert();
                    }

                    lastDiff = totalDiff;
                    rotated = false;
                }
            }
        }
    }

    private double[] getRotationOffset(PacketEntity entity) {
        SimpleCollisionBox box = entity.getPossibleCollisionBoxes();

        double dx = (box.minX + box.maxX) / 2.0 - player.x;
        double centerY = (box.minY + box.maxY) / 2.0;
        double dz = (box.minZ + box.maxZ) / 2.0 - player.z;
        double horizontal = Math.hypot(dx, dz);

        double needYaw = Math.toDegrees(Math.atan2(dz, dx)) - 90.0;
        double yawDiff = ((player.yaw - needYaw) % 360.0 + 540.0) % 360.0 - 180.0;

        double pitchDiff = Double.MAX_VALUE;
        for (double eyeHeight : player.getPossibleEyeHeights()) {
            double dy = centerY - (player.y + eyeHeight);
            double needPitch = -Math.toDegrees(Math.atan2(dy, horizontal));
            double diff = player.pitch - needPitch;

            if (Math.abs(diff) < Math.abs(pitchDiff)) {
                pitchDiff = diff;
            }
        }

        return new double[]{yawDiff, pitchDiff};
    }
}
