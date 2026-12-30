package ac.grim.grimac.punishengine;

import ac.grim.grimac.GrimAPI;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public final class BanWaveManager {
    public static final BanWaveManager INSTANCE = new BanWaveManager();

    private static final long MILLIS_PER_TICK = 50L;

    private final List<Wave> waves = new ArrayList<>();

    private BanWaveManager() {
    }

    public synchronized boolean add(UUID uuid, Runnable punishment, long maxTicks) {
        for (Wave wave : waves) {
            if (wave.entries.containsKey(uuid)) return false;
        }

        long now = System.nanoTime();
        long max = TimeUnit.MILLISECONDS.toNanos(maxTicks * MILLIS_PER_TICK);
        long min = max / 2;

        Wave target = null;
        for (Wave wave : waves) {
            long left = wave.executeAt - now;
            if (left < min || left > max) continue;
            if (target == null || wave.executeAt < target.executeAt) target = wave;
        }

        if (target == null) {
            target = new Wave(now + max);
            waves.add(target);
            schedule(target, maxTicks);
        }

        target.entries.put(uuid, punishment);
        return true;
    }

    private void schedule(Wave wave, long ticks) {
        GrimAPI.INSTANCE.getScheduler().getGlobalRegionScheduler().runDelayed(
                GrimAPI.INSTANCE.getGrimPlugin(),
                () -> execute(wave),
                Math.max(1L, ticks)
        );
    }

    private void execute(Wave wave) {
        List<Map.Entry<UUID, Runnable>> entries;
        synchronized (this) {
            waves.remove(wave);
            entries = new ArrayList<>(wave.entries.entrySet());
        }

        for (Map.Entry<UUID, Runnable> entry : entries) {
            try {
                entry.getValue().run();
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        }
    }

    private static final class Wave {
        private final long executeAt;
        private final Map<UUID, Runnable> entries = new LinkedHashMap<>();

        private Wave(long executeAt) {
            this.executeAt = executeAt;
        }
    }
}
