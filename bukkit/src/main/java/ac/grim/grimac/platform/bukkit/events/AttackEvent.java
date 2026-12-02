package ac.grim.grimac.platform.bukkit.events;

import ac.grim.grimac.GrimAPI;
import ac.grim.grimac.player.GrimPlayer;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.Tameable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.projectiles.ProjectileSource;

public class AttackEvent implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent event) {
        try {
            Entity attacker = resolveAttacker(event.getDamager());
            if (attacker == null) return;

            double damage = event.getDamage();
            if (damage <= 0) return;

            if (isProcessing(attacker)) {
                damage *= 0.5;
            }

            Entity victim = event.getEntity();
            if (victim instanceof Player && attacker instanceof Player && !victim.equals(attacker)
                    && isProcessing(victim)) {
                damage *= 2;
            }

            event.setDamage(damage);
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    private boolean isProcessing(Entity entity) {
        if (!(entity instanceof Player player)) return false;
        try {
            GrimPlayer data = GrimAPI.INSTANCE.getPlayerDataManager().getPlayer(player.getUniqueId());
            return data != null && data.punishEngine != null && data.punishEngine.isProcessing();
        } catch (Throwable t) {
            return false;
        }
    }

    private Entity resolveAttacker(Entity damager) {
        if (damager instanceof Projectile projectile) {
            ProjectileSource source = projectile.getShooter();
            return source instanceof Entity entity ? entity : null;
        }

        if (damager instanceof TNTPrimed tnt) {
            return tnt.getSource();
        }

        if (damager instanceof AreaEffectCloud cloud) {
            ProjectileSource source = cloud.getSource();
            return source instanceof Entity entity ? entity : null;
        }

        if (damager instanceof Tameable tameable && tameable.getOwner() instanceof Entity owner) {
            return owner;
        }

        return damager;
    }
}
