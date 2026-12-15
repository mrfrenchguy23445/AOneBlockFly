package world.bentobox.aoneblock.listeners;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

import world.bentobox.aoneblock.AOneBlock;
import world.bentobox.bentobox.database.objects.Island;
import world.bentobox.bentobox.managers.RanksManager;

/**
 * Keeps /ob fly limited to islands where the player is at least a member.
 */
public class FlyListener implements Listener {

    private final AOneBlock addon;
    private final Set<UUID> enabledPlayers = new HashSet<>();

    public FlyListener(AOneBlock addon) {
        this.addon = addon;
    }

    public boolean isEnabled(UUID playerId) {
        return enabledPlayers.contains(playerId);
    }

    public boolean canFlyAt(Player player, Location location) {
        if (location == null || !location.getWorld().equals(addon.getWorld())) {
            return false;
        }
        return addon.getIslands().getProtectedIslandAt(location)
                .map(island -> island.getRank(player.getUniqueId()) >= RanksManager.MEMBER_RANK)
                .orElse(false);
    }

    public void setEnabled(Player player, boolean enabled) {
        if (enabled) {
            enabledPlayers.add(player.getUniqueId());
            player.setAllowFlight(true);
            player.setFlying(true);
            player.sendMessage("§aIsland flight enabled.");
        } else {
            enabledPlayers.remove(player.getUniqueId());
            player.setFlying(false);
            player.setAllowFlight(false);
            player.sendMessage("§eIsland flight disabled.");
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (event.getTo() == null || !isEnabled(event.getPlayer().getUniqueId())) {
            return;
        }
        if (!canFlyAt(event.getPlayer(), event.getTo())) {
            setEnabled(event.getPlayer(), false);
            event.getPlayer().sendMessage("§cFlight was disabled because you left an island where you are a member.");
        }
    }
}
