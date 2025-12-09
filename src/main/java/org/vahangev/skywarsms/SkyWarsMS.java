package org.vahangev.skywarsms;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class SkyWarsMS extends JavaPlugin {
    String prefix = "SkyWarsMS";
    WorldHelper worldHelper;
    DatabaseManager databaseManager;
    boolean creatorMode = false;
    boolean settingPlayerLocations = false;
    boolean settingChestLocations = false;
    boolean settingSign = false;
    String worldName;
    String templateWorldName;
    List<Location> playerSpawnLocations = new ArrayList<>();
    List<Location> chestLocations = new ArrayList<>();
    List<Game> games;

    @Override
    public void onEnable() {
        System.out.println("[SkyWarsMS] Plugin enabled");
        worldHelper = new WorldHelper(this);
        databaseManager = new DatabaseManager(this, worldHelper);
        loadAllWorlds();
        games = databaseManager.getAllGames();
        for (Game game : games) {
            game.loadSign();
        }
        getServer().getPluginManager().registerEvents(new EventManager(this, worldHelper, databaseManager), this);
        
        SkyWarsTabCompleter tabCompleter = new SkyWarsTabCompleter(this);
        getCommand("sw").setTabCompleter(tabCompleter);
        getCommand("getswgames").setTabCompleter(tabCompleter);
        getCommand("l").setTabCompleter(tabCompleter);
    }

    private void loadAllWorlds() {
        File worldContainer = Bukkit.getWorldContainer();
        File[] worldFolders = worldContainer.listFiles();

        if (worldFolders != null) {
            for (File worldFolder : worldFolders) {
                if (worldFolder.isDirectory() && new File(worldFolder, "level.dat").exists()) {
                    String worldName = worldFolder.getName();
                    WorldCreator creator = new WorldCreator(worldName);

                    World world = Bukkit.createWorld(creator);
                    if (world != null) {
                        getLogger().info("Dynamically loaded world: " + worldName);
                    } else {
                        getLogger().warning("Failed to load world: " + worldName);
                    }
                }
            }
        }
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player) {
            Player player = (Player) sender;
            if (command.getName().equalsIgnoreCase("sw")) {
                if(args.length == 0) {
                    if (player.isOp() || player.hasPermission("skywarsms.sw")) {
                        Inventory inventory = Bukkit.createInventory(null, 27, "SkyWars Manager");
                        ItemStack diamond = new ItemStack(Material.DIAMOND);
                        ItemMeta diamondItemMeta = diamond.getItemMeta();
                        assert diamondItemMeta != null;
                        diamondItemMeta.setDisplayName(ChatColor.AQUA + "Create a new game");
                        diamond.setItemMeta(diamondItemMeta);
                        inventory.setItem(11, diamond);

                        ItemStack axe = new ItemStack(Material.WOODEN_AXE);
                        ItemMeta axeItemMeta = axe.getItemMeta();
                        assert axeItemMeta != null;
                        axeItemMeta.setDisplayName(ChatColor.GRAY + "Destructor3000");
                        axe.setItemMeta(axeItemMeta);
                        inventory.setItem(15, axe);

                        player.openInventory(inventory);
                    } else {
                        player.sendMessage(
                                ChatColor.RED + "[" + prefix + "]" + " You don't have permission to use this command");
                        return false;
                    }
                } else if(args.length == 2) {
                    String subCommand = args[0].toLowerCase();
                    if(!subCommand.equals("join")) return false;
                    String mapName = args[1];
                    if(mapName.equals("random")) {
                        int gamesSize = games.size();
                        Random random = new Random();
                        int min = 0;
                        int max = gamesSize - 1;

                        int randomGameIndex = random.nextInt(max - min + 1) + min;
                        Game randGame = games.get(randomGameIndex);
                        randGame.addPlayer(player);
                    } else {
                        for(Game game : games) {
                            if(mapName.equals(game.getMapName())) {
                                game.addPlayer(player);
                                break;
                            }
                        }
                    }
                } else {
                    player.sendMessage(
                            ChatColor.RED + "[" + prefix + "]" + " Usage: /sw join <map_name>");
                    return false;
                }
            }
            if (command.getName().equalsIgnoreCase("getswgames")) {
                if (player.isOp() || player.hasPermission("skywarsms.getswgames")) {
                    Inventory inventory = Bukkit.createInventory(null, 27, "Join a Game");
                    int index = 0;
                    for (Game game : games) {
                        ItemStack worldBlock = new ItemStack(Material.FEATHER);
                        ItemMeta worldBlockMeta = worldBlock.getItemMeta();
                        assert worldBlockMeta != null;
                        worldBlockMeta.setDisplayName(game.getMapName());
                        worldBlock.setItemMeta(worldBlockMeta);
                        inventory.setItem(index, worldBlock);
                        index++;
                        if (index >= 27)
                            break;
                    }
                    player.openInventory(inventory);
                }
            }

            if (command.getName().equalsIgnoreCase("l")) {
                if (player.isOp() || player.hasPermission("skywarsms.l")) {
                    for (Game game : games) {
                        if (game.getPlayers().contains(player)) {
                            game.removePlayer(player);
                            return true;
                        }
                    }
                    player.sendMessage(ChatColor.RED + "You are not in a game!");
                    return false;
                }
            }
        } else {
            sender.sendMessage(ChatColor.RED + "[" + prefix + "]" + " Only players can use this command");
        }
        return true;
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.close();
        }
        System.out.println("[SkyWarsMS] Plugin disabled");
    }

    public List<Game> getGames() {
        return games;
    }

    public void reloadGames() {
        games = databaseManager.getAllGames();
    }

    public String getPrefix() {
        return prefix;
    }

    public boolean getCreatorMode() {
        return creatorMode;
    }

    public void setCreatorMode(boolean creatorMode) {
        this.creatorMode = creatorMode;
    }

    public void enterCreatorMode(Player player) {
        setCreatorMode(true);
    }

    public boolean addSpawnLocation(Location location) {
        if (playerSpawnLocations.contains(location)) {
            return false;
        }
        playerSpawnLocations.add(location);
        return true;
    }

    public boolean addChestLocation(Location location) {
        if (chestLocations.contains(location)) {
            return false;
        }
        chestLocations.add(location);
        return true;
    }

    public List<Location> getSpawnLocations() {
        return playerSpawnLocations;
    }

    public List<Location> getChestLocations() {
        return chestLocations;
    }

    public boolean getSettingChestLocations() {
        return settingChestLocations;
    }

    public void setSettingChestLocations(boolean settingChestLocations) {
        this.settingChestLocations = settingChestLocations;
    }

    public boolean getSettingPlayerLocations() {
        return settingPlayerLocations;
    }

    public void setSettingPlayerLocations(boolean settingPlayerLocations) {
        this.settingPlayerLocations = settingPlayerLocations;
    }

    public boolean getSettingSign() {
        return settingSign;
    }

    public void setSettingSign(boolean settingSign) {
        this.settingSign = settingSign;
    }

    public String getWorldName() {
        return worldName;
    }

    public void setWorldName(String worldName) {
        this.worldName = worldName;
    }

    public String getTemplateWorldName() {
        return templateWorldName;
    }

    public void setTemplateWorldName(String templateWorldName) {
        this.templateWorldName = templateWorldName;
    }

    public void cleanup() {
        this.playerSpawnLocations.clear();
        this.chestLocations.clear();
        this.settingChestLocations = false;
        this.settingPlayerLocations = false;
        this.settingSign = false;
        this.creatorMode = false;
        this.worldName = null;
        this.templateWorldName = null;
    }
}
