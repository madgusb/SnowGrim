package ac.grim.grimac.utils.data.packetentity;

import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.utils.math.Vector3dm;
import com.github.retrooper.packetevents.protocol.entity.type.EntityType;
import com.github.retrooper.packetevents.util.Vector3d;
import lombok.Getter;

import java.util.UUID;

public class PacketEntityHook extends PacketEntityUnHittable {
    public int owner;
    public int attached = -1;

    @Getter
    public Vector3dm simPos;
    public Vector3dm simVel;
    public boolean simInitialized = false;
    public boolean simInGround = false;

    public PacketEntityHook(GrimPlayer player, UUID uuid, EntityType type, double x, double y, double z, int owner) {
        super(player, uuid, type, x, y, z);
        this.owner = owner;
        this.simPos = new Vector3dm(x, y, z);
        this.simVel = new Vector3dm();
        this.simInitialized = true;
    }

    public void tickSimulation(GrimPlayer player) {
        if (!simInitialized) {
            Vector3d serverPos = trackedServerPosition.getPos();
            simPos = new Vector3dm(serverPos.getX(), serverPos.getY(), serverPos.getZ());
            simVel = new Vector3dm();
            simInitialized = true;
        }

        if (attached != -1) {
            PacketEntity hooked = player.compensatedEntities.getEntity(attached);
            if (hooked != null) {
                Vector3d hookedPos = hooked.trackedServerPosition.getPos();
                simPos = new Vector3dm(hookedPos.getX(), hookedPos.getY() + 0.8, hookedPos.getZ());
                simVel = new Vector3dm();
                return;
            }
        }

        if (simInGround) {
            simVel = new Vector3dm();
            return;
        }

        simVel.setY(simVel.getY() - 0.03);
        simPos.add(simVel);
        simVel.multiply(0.92, 0.92, 0.92);
    }

}
