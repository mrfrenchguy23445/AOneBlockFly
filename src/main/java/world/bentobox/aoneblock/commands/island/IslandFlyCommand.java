package world.bentobox.aoneblock.commands.island;

import java.util.List;
import java.util.UUID;

import world.bentobox.aoneblock.AOneBlock;
import world.bentobox.aoneblock.listeners.FlyListener;
import world.bentobox.bentobox.api.commands.CompositeCommand;
import world.bentobox.bentobox.api.user.User;

/**
 * Toggles flight for players on islands where they are at least a member.
 */
public class IslandFlyCommand extends CompositeCommand {

    private AOneBlock addon;

    public IslandFlyCommand(CompositeCommand islandCommand, String label, String[] aliases) {
        super(islandCommand, label, aliases);
    }

    @Override
    public void setup() {
        setDescription("aoneblock.commands.fly.description");
        setOnlyPlayer(true);
        setPermission("fly");
        addon = getAddon();
    }

    @Override
    public boolean execute(User user, String label, List<String> args) {
        FlyListener flight = addon.getFlyListener();
        if (flight == null) {
            user.getPlayer().sendMessage("§cIsland flight is not available right now.");
            return false;
        }

        UUID playerId = user.getUniqueId();
        if (flight.isEnabled(playerId)) {
            flight.setEnabled(user.getPlayer(), false);
            return true;
        }

        if (!flight.canFlyAt(user.getPlayer(), user.getLocation())) {
            user.getPlayer().sendMessage("§cYou must be on an island where you are at least a member to use /ob fly.");
            return false;
        }

        flight.setEnabled(user.getPlayer(), true);
        return true;
    }
}
