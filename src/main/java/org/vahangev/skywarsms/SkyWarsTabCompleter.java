package org.vahangev.skywarsms;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class SkyWarsTabCompleter implements TabCompleter {
    private final SkyWarsMS plugin;

    public SkyWarsTabCompleter(SkyWarsMS plugin) {
        this.plugin = plugin;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        String cmdName = command.getName().toLowerCase();
        
        boolean isOp = sender.isOp();
        
        if (cmdName.equals("sw")) {
            if (!isOp && !sender.hasPermission("skywarsms.sw")) {
                return new ArrayList<>();
            }
            
            if (args.length == 1) {
                List<String> completions = Arrays.asList("join").stream()
                        .filter(s -> s.toLowerCase().startsWith(args[0].toLowerCase()))
                        .collect(Collectors.toList());
                return completions;
            } else if (args.length == 2 && args[0].equalsIgnoreCase("join")) {
                List<String> mapNames = new ArrayList<>();
                mapNames.add("random");
                if (plugin.getGames() != null) {
                    mapNames.addAll(plugin.getGames().stream()
                            .map(game -> game.getMapName())
                            .filter(name -> name.toLowerCase().startsWith(args[1].toLowerCase()))
                            .collect(Collectors.toList()));
                }
                return mapNames;
            }
        } else if (cmdName.equals("getswgames")) {
            if (!isOp && !sender.hasPermission("skywarsms.getswgames")) {
                return new ArrayList<>();
            }
        } else if (cmdName.equals("l")) {
            if (!isOp && !sender.hasPermission("skywarsms.l")) {
                return new ArrayList<>();
            }
        }
        
        return new ArrayList<>();
    }
}
