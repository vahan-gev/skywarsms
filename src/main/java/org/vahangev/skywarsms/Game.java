package org.vahangev.skywarsms;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Random;
public class Game {
    private String mode;
    private String template_name;
    private String map_name;
    private int max_players;
    private List<Location> playerSpawnLocations;
    private List<Location> chestLocations;
    private List<Player> players;
    private String game_state;
    private Location joinBlockLocation;
    private SkyWarsMS plugin;
    private WorldHelper worldHelper;
    private BukkitTask startGameTask;

    Game(SkyWarsMS plugin, WorldHelper worldHelper, String mode, String template_name, String map_name,
            int max_players, List<Location> playerSpawnLocations, List<Location> chestLocations,
            Location joinBlockLocation) {
        this.plugin = plugin;
        this.worldHelper = worldHelper;
        this.mode = mode;
        this.template_name = template_name;
        this.map_name = map_name;
        this.max_players = max_players;
        this.playerSpawnLocations = playerSpawnLocations;
        this.chestLocations = chestLocations;
        this.players = new ArrayList<>();
        this.game_state = "Awaiting";
        this.joinBlockLocation = joinBlockLocation;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getTemplateName() {
        return template_name;
    }

    public String getMapName() {
        return map_name;
    }

    public int getMaxPlayers() {
        return max_players;
    }

    public List<Location> getPlayerSpawnLocations() {
        return playerSpawnLocations;
    }

    public List<Location> getChestLocations() {
        return chestLocations;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public void setPlayers(List<Player> players) {
        this.players = players;
    }

    public boolean addPlayer(Player player) {
        if (Objects.equals(game_state, "Awaiting")) {
            if (!players.contains(player) && max_players >= players.size() + 1) {
                players.add(player);
                if (player.getFireTicks() > 0) {
                    player.setFireTicks(0);
                }
                World gameWorld = Bukkit.getWorld(map_name);
                gameWorld.setTime(0);
                player.teleport(playerSpawnLocations.get(players.size() - 1));
                player.sendMessage(ChatColor.GREEN + "You joined the game: " + ChatColor.YELLOW + map_name);
                player.getInventory().clear();

                ItemStack leave = new ItemStack(Material.RED_DYE);
                ItemMeta leaveItemMeta = leave.getItemMeta();
                assert leaveItemMeta != null;
                leaveItemMeta.setDisplayName(ChatColor.RED + "Leave");
                leave.setItemMeta(leaveItemMeta);
                player.getInventory().setItem(8, leave);
                player.setExp(0);
                player.setHealth(20);
                player.setFoodLevel(20);
                player.setGameMode(GameMode.SURVIVAL);
                player.getActivePotionEffects().clear();
                player.getInventory().setHeldItemSlot(0);
                for(Player p : players) {
                    p.sendMessage(ChatColor.YELLOW + "Player " + ChatColor.RED + player.getName() + ChatColor.YELLOW + " joined" + ChatColor.GREEN + " [" + players.size() + "/" + max_players + "]");
                }
                if (players.size() >= 2) {
                    for (Player p : players) {
                        p.sendMessage(ChatColor.YELLOW + "Game starting in 5 seconds...");
                    }
                    startGameTask = Bukkit.getScheduler().runTaskLater(plugin, this::startGame, 100L);
                }
                return true;
            } else {
                player.sendMessage(ChatColor.RED + "Maximum number of players reached");
                return false;
            }
        } else {
            player.sendMessage(ChatColor.RED + "Game is in progress");
            return false;
        }

    }

    public void fillChests(List<Location> chestLocations) {
        Random random = new Random();

        List<ItemStack> armorItems = Arrays.asList(
                new ItemStack(Material.IRON_HELMET),
                new ItemStack(Material.IRON_CHESTPLATE),
                new ItemStack(Material.IRON_LEGGINGS),
                new ItemStack(Material.IRON_BOOTS));
        List<ItemStack> weaponItems = Arrays.asList(
                new ItemStack(Material.IRON_SWORD),
                new ItemStack(Material.DIAMOND_SWORD),
                new ItemStack(Material.STONE_SWORD));
        List<ItemStack> bowItems = Arrays.asList(
                new ItemStack(Material.BOW),
                new ItemStack(Material.ARROW, 16));
        List<ItemStack> foodItems = Arrays.asList(
                new ItemStack(Material.COOKED_BEEF, 4),
                new ItemStack(Material.GOLDEN_APPLE),
                new ItemStack(Material.BREAD, 3));
        List<ItemStack> miscItems = Arrays.asList(
                new ItemStack(Material.OAK_PLANKS, 32),
                new ItemStack(Material.OAK_LOG, 16),
                new ItemStack(Material.STONE, 16),
                new ItemStack(Material.TNT, 2),
                new ItemStack(Material.WATER_BUCKET),
                new ItemStack(Material.LAVA_BUCKET));

        for (int i = 0; i < chestLocations.size(); i += 3) {
            for (int j = 0; j < 3 && (i + j) < chestLocations.size(); j++) {
                Block block = chestLocations.get(i + j).getBlock();
                if (block.getState() instanceof Chest) {
                    Chest chest = (Chest) block.getState();
                    Inventory chestInventory = chest.getInventory();
                    chestInventory.clear();

                    if (j == 0) {
                        chestInventory.addItem(getRandomItems(armorItems, 2, random));
                        chestInventory.addItem(getRandomItems(weaponItems, 1, random));
                        chestInventory.addItem(getRandomItems(bowItems, 2, random));
                        chestInventory.addItem(getRandomItems(miscItems, 1, random));
                    } else if (j == 1) {
                        chestInventory.addItem(getRandomItems(foodItems, 2, random));
                        chestInventory.addItem(getRandomItems(miscItems, 1, random));
                    } else if (j == 2) {
                        chestInventory.addItem(getRandomItems(weaponItems, 1, random));
                        chestInventory.addItem(getRandomItems(miscItems, 1, random));
                    }
                }
            }
        }
    }

    private ItemStack[] getRandomItems(List<ItemStack> items, int amount, Random random) {
        ItemStack[] selectedItems = new ItemStack[amount];
        for (int i = 0; i < amount; i++) {
            selectedItems[i] = items.get(random.nextInt(items.size()));
        }
        return selectedItems;
    }

    public void loadSign() {
        Block block = Objects.requireNonNull(Bukkit.getWorld("world")).getBlockAt(joinBlockLocation);
        BlockState state = block.getState();
        if (!(state instanceof Sign)) {
            return;
        }
        Sign sign = (Sign) state;
        sign.setLine(0, ChatColor.AQUA + "" + ChatColor.BOLD + "SkyWars");
        sign.setLine(1, ChatColor.GOLD + map_name);
        sign.setLine(2, ChatColor.RED + game_state);
        sign.setLine(3, ChatColor.AQUA + "" + ChatColor.BOLD + "[JOIN]");
        sign.update();
    }

    public void changeState(String state) {
        game_state = state;
        loadSign();
    }

    public void startGame() {
        changeState("Active");

        World gameWorld = Bukkit.getWorld(map_name);
        if (gameWorld == null) {
            plugin.getLogger().severe("Game world " + map_name + " doesn't exist when starting game!");
            changeState("Awaiting");
            for (Player player : new ArrayList<>(players)) {
                player.sendMessage(ChatColor.RED + "Failed to start game: World not loaded!");
                removePlayer(player);
            }
            return;
        }

        for (Player player : players) {
            player.sendTitle(ChatColor.GREEN + "Game Has Started", ChatColor.YELLOW + "Good Luck!", 10, 20, 10);
            player.getInventory().clear();
            fillChests(chestLocations);
        }
    }

    private void updateSpawnLocationsWorld(World newWorld) {
        for (int i = 0; i < playerSpawnLocations.size(); i++) {
            Location oldLoc = playerSpawnLocations.get(i);
            Location newLoc = new Location(newWorld, oldLoc.getX(), oldLoc.getY(), oldLoc.getZ(),
                    oldLoc.getYaw(), oldLoc.getPitch());
            playerSpawnLocations.set(i, newLoc);
        }

        for (int i = 0; i < chestLocations.size(); i++) {
            Location oldLoc = chestLocations.get(i);
            Location newLoc = new Location(newWorld, oldLoc.getX(), oldLoc.getY(), oldLoc.getZ());
            chestLocations.set(i, newLoc);
        }
    }

    public void endGame() {
        changeState("Restoring");

        for (Player player : new ArrayList<>(players)) {
            removePlayer(player);
        }

        plugin.getLogger().info("Deleting game world and preparing fresh copy for next game...");
        if(players.isEmpty()) {
            worldHelper.deleteGameWorld(map_name);
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            try {
                plugin.getLogger().info("Cloning fresh world from template for next game...");
                World newWorld = worldHelper.cloneWorld(template_name, map_name);

                if (newWorld != null) {
                    updateSpawnLocationsWorld(newWorld);

                    plugin.getLogger().info("Fresh world ready for next game: " + map_name);
                    changeState("Awaiting");
                } else {
                    plugin.getLogger().severe("Failed to clone world after game ended!");
                    changeState("Error");
                }
            } catch (Exception e) {
                plugin.getLogger().severe("Error preparing world for next game: " + e.getMessage());
                e.printStackTrace();
                changeState("error");
            }
        }, 60L);
    }

    public void removePlayer(Player player) {
        players.remove(player);
        World defaultWorld = Bukkit.getWorlds().getFirst();
        player.teleport(defaultWorld.getSpawnLocation());
        player.getInventory().clear();
        player.setExp(0);
        player.setHealth(20);
        player.setFoodLevel(20);
        player.setGameMode(GameMode.SURVIVAL);
        player.getActivePotionEffects().clear();
        player.getInventory().setHeldItemSlot(0);
        if (player.getFireTicks() > 0) {
            player.setFireTicks(0);
        }

        if (players.size() < 2 && getGameState().equals("Awaiting")) {
            if (startGameTask != null && !startGameTask.isCancelled()) {
                startGameTask.cancel();
                startGameTask = null;
                for (Player p : players) {
                    p.sendMessage(ChatColor.RED + "Game start cancelled - not enough players!");
                }
            }
        }

        if (Objects.equals(game_state, "Active")) {
            if (players.size() == 1) {
                changeState("Restoring");
                players.getFirst().sendTitle(ChatColor.GREEN + "" + ChatColor.BOLD + "You Won!",
                        ChatColor.RED + "You were the last one standing", 10, 20, 10);
                Bukkit.getScheduler().runTaskLater(plugin, this::endGame, 100L);
            }

            if (players.isEmpty()) {
                changeState("Restoring");
                Bukkit.getScheduler().runTaskLater(plugin, this::endGame, 100L);
            }
        }
    }

    public void broadcastMessage(String message) {
        for (Player player : players) {
            player.sendMessage(message);
        }
    }

    public String getGameState() {
        return game_state;
    }

    public Location getJoinBlockLocation() {
        return joinBlockLocation;
    }

}