package io.papermc.paper.fakeplayer.display;

import io.papermc.paper.fakeplayer.online.OnlineCountService;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

/**
 * /online command returning the real-player count and server capacity.
 */
public final class OnlineCommand implements CommandExecutor {

    private final OnlineCountService countService;

    public OnlineCommand(OnlineCountService countService) {
        this.countService = countService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage("在线: " + countService.getOnlineCount() + "/" + countService.getMaxPlayers());
        return true;
    }
}
