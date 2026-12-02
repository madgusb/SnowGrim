package ac.grim.grimac.utils.data.packetentity;

import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.utils.math.GrimMath;
import com.github.retrooper.packetevents.protocol.entity.type.EntityType;
import com.github.retrooper.packetevents.util.Vector3d;

import java.util.UUID;

public class PacketEntityPearl extends PacketEntity {
    public final int ownerId;

    // последняя позиция/скорость, пришедшие от сервера, и серверный тик, когда они пришли
    public double sx, sy, sz;
    public double vx, vy, vz;
    public long syncTick;

    private static final boolean ADVANCE_VELOCITY = true;

    public PacketEntityPearl(GrimPlayer player, UUID uuid, EntityType type, double x, double y, double z, int ownerId) {
        super(player, uuid, type, x, y, z);
        this.ownerId = ownerId;
        this.sx = x;
        this.sy = y;
        this.sz = z;
    }

    public void syncPosition(boolean relative, double dx, double dy, double dz, long tick) {
        if (relative) {
            sx += dx;
            sy += dy;
            sz += dz;
        } else {
            sx = dx;
            sy = dy;
            sz = dz;
        }
        syncTick = tick;
    }

    public void syncVelocity(double x, double y, double z, long tick) {
        vx = x;
        vy = y;
        vz = z;
        syncTick = tick;
    }

    // позиция через ticks серверных тиков после последней синхронизации (без коллизий)
    public Vector3d extrapolate(GrimPlayer player, int ticks) {
        double x = sx, y = sy, z = sz;
        double mx = vx, my = vy, mz = vz;

        if (ADVANCE_VELOCITY) {
            double drag = inWater(player, x, y, z) ? 0.8 : 0.99;
            mx *= drag;
            my = my * drag - 0.03;
            mz *= drag;
        }

        for (int i = 0; i < ticks; i++) {
            double drag = inWater(player, x, y, z) ? 0.8 : 0.99;
            x += mx;
            y += my;
            z += mz;
            mx *= drag;
            my = my * drag - 0.03;
            mz *= drag;
        }

        return new Vector3d(x, y, z);
    }

    public double distanceTo(GrimPlayer player, Vector3d pos, long teleportTick) {
        int elapsed = (int) (teleportTick - syncTick);
        double best = Double.MAX_VALUE;

        for (int t = Math.max(0, elapsed - 1); t <= elapsed + 1; t++) {
            Vector3d e = extrapolate(player, t);
            double dx = e.getX() - pos.getX();
            double dy = e.getY() - pos.getY();
            double dz = e.getZ() - pos.getZ();
            best = Math.min(best, Math.sqrt(dx * dx + dy * dy + dz * dz));
        }

        return best;
    }

    // вода определяется в позиции начала тика, как в ThrowableEntity.tick() из кода майнкрафт
    private boolean inWater(GrimPlayer player, double x, double y, double z) {
        int bx = GrimMath.floor(x), by = GrimMath.floor(y), bz = GrimMath.floor(z);

        double level = player.compensatedWorld.getWaterFluidLevelAt(bx, by, bz);
        if (level > 0 && by + level > y) return true;

        return y + 0.25 > by + 1 && player.compensatedWorld.getWaterFluidLevelAt(bx, by + 1, bz) > 0;
    }
}
