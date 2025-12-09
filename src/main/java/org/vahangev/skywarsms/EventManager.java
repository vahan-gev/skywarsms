package org.vahangev.skywarsms;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class EventManager implements Listener {
    private SkyWarsMS plugin;
    private WorldHelper worldHelper;
    private DatabaseManager databaseManager;
    private String stormBreakerName = ChatColor.BLUE + "StormBreaker";
    private String redDyeName = ChatColor.RED + "Next";
    private String magicHoeName = ChatColor.DARK_RED + "Magic Hoe";
    private String greenDyeName = ChatColor.GREEN + "Done";
    private String destructorName = ChatColor.DARK_RED + "Destructor3000";
    List<Game> games;

    EventManager(SkyWarsMS skyWarsMS, WorldHelper worldHelper, DatabaseManager databaseManager) {
        this.plugin = skyWarsMS;
        this.worldHelper = worldHelper;
        this.databaseManager = databaseManager;
        games = plugin.getGames();
    }

    @EventHandler
    public void onPlayerClickOnItem(InventoryClickEvent event) {
        if (event.getRawSlot() == event.getSlot() && event.getView().getTitle().equals("SkyWars Manager")) {
            Player player = (Player) event.getWhoClicked();
            switch (event.getSlot()) {
                case 11:
                    player.closeInventory();
                    plugin.enterCreatorMode(player);
                    Bukkit.getScheduler().runTask(plugin, () -> {
                        World[] worlds = plugin.getServer().getWorlds().toArray(new World[0]);
                        Inventory inventory = Bukkit.createInventory(null, 27, "Select a World");
                        int index = 0;
                        for (World world : worlds) {
                            ItemStack worldBlock = new ItemStack(Material.GRASS_BLOCK);
                            ItemMeta worldBlockMeta = worldBlock.getItemMeta();
                            assert worldBlockMeta != null;
                            worldBlockMeta.setDisplayName(world.getName());
                            worldBlock.setItemMeta(worldBlockMeta);
                            inventory.setItem(index, worldBlock);
                            index++;
                            if (index >= 27)
                                break;
                        }
                        player.openInventory(inventory);

                    });
                    break;
                case 15:
                    ItemStack axe = new ItemStack(Material.WOODEN_AXE);
                    ItemMeta axeItemMeta = axe.getItemMeta();
                    assert axeItemMeta != null;
                    axeItemMeta.setDisplayName(destructorName);
                    axe.setItemMeta(axeItemMeta);
                    player.closeInventory();
                    player.getInventory().addItem(axe);
                    break;
            }
            event.setCancelled(true);
        } else if (event.getRawSlot() == event.getSlot() && event.getView().getTitle().equals("Select a World")) {
            Player player = (Player) event.getWhoClicked();
            String worldName = event.getCurrentItem().getItemMeta().getDisplayName();
            plugin.setTemplateWorldName(worldName);
            plugin.setWorldName(worldName + "_sw");
            event.setCancelled(true);

            if (plugin.getCreatorMode() && !plugin.getSettingPlayerLocations() && !plugin.getSettingChestLocations()) {
                try {
                    World world = worldHelper.cloneWorld(worldName, plugin.getWorldName());

                    if (world != null) {
                        player.sendMessage(
                                ChatColor.GREEN + "[" + plugin.getPrefix() + "]" + " World successfully backed up");
                        player.teleport(world.getSpawnLocation());
                        plugin.setSettingPlayerLocations(true);
                        player.sendMessage(ChatColor.GREEN + "[" + plugin.getPrefix() + "]" + " Use" + ChatColor.BLUE
                                + " StormBreaker " + ChatColor.GREEN
                                + "to set player spawn locations by breaking the blocks");

                        ItemStack stormBreaker = new ItemStack(Material.IRON_AXE);
                        ItemMeta stormBreakerItemMeta = stormBreaker.getItemMeta();
                        assert stormBreakerItemMeta != null;
                        stormBreakerItemMeta.setDisplayName(stormBreakerName);
                        stormBreaker.setItemMeta(stormBreakerItemMeta);

                        ItemStack redDye = new ItemStack(Material.RED_DYE);
                        ItemMeta redDyeItemMeta = redDye.getItemMeta();
                        redDyeItemMeta.setDisplayName(redDyeName);
                        assert redDyeItemMeta != null;
                        redDye.setItemMeta(redDyeItemMeta);

                        player.getInventory().clear();
                        player.getInventory().setItem(0, stormBreaker);
                        player.getInventory().setItem(8, redDye);
                        player.sendMessage(ChatColor.BLUE + "[" + plugin.getPrefix() + "]"
                                + " Whenever you are done just click one the red dye in your inventory");
                    } else {
                        player.sendMessage(ChatColor.RED + "[" + plugin.getPrefix() + "]" + " World failed to backup");
                    }
                } catch (IOException e) {
                    player.sendMessage(ChatColor.RED + "[" + plugin.getPrefix() + "]" + " World failed to backup: "
                            + e.getMessage());
                    plugin.getLogger().severe("Failed to clone world: " + e.getMessage());
                    e.printStackTrace();
                }

                player.closeInventory();
            }
        } else if (event.getRawSlot() == event.getSlot() && event.getView().getTitle().equals("Join a Game")) {
            Player player = (Player) event.getWhoClicked();
            String worldName = event.getCurrentItem().getItemMeta().getDisplayName();
            List<Game> games = plugin.getGames();
            for(Game game : games) {
                if(worldName.equals(game.getMapName())) {
                    game.addPlayer(player);
                    break;
                }
            }
            player.closeInventory();
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        Block block = event.getClickedBlock();
        if (block == null) {
            return;
        }
        BlockState state = block.getState();

        if (block.getType() == Material.CHEST) {
            for (Game game : games) {
                if (game.getPlayers().contains(player) && game.getGameState().equals("Awaiting")) {
                    event.setCancelled(true);
                }
            }
        }

        if (player.getInventory().getItemInMainHand().getType() == Material.RED_DYE
                && player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals(redDyeName)
                && !plugin.getSpawnLocations().isEmpty()) {
            event.setCancelled(true);
            plugin.setSettingPlayerLocations(false);
            plugin.setSettingChestLocations(true);

            ItemStack magicHoe = new ItemStack(Material.IRON_HOE);
            ItemMeta magicHoeItemMeta = magicHoe.getItemMeta();
            assert magicHoeItemMeta != null;
            magicHoeItemMeta.setDisplayName(magicHoeName);
            magicHoe.setItemMeta(magicHoeItemMeta);

            ItemStack greenDye = new ItemStack(Material.GREEN_DYE);
            ItemMeta greenDyeItemMeta = greenDye.getItemMeta();
            assert greenDyeItemMeta != null;
            greenDyeItemMeta.setDisplayName(greenDyeName);
            greenDye.setItemMeta(greenDyeItemMeta);
            player.sendMessage(ChatColor.GREEN + "[" + plugin.getPrefix() + "]" + " Use" + ChatColor.BLUE
                    + " Magic Hoe " + ChatColor.GREEN + "to set chest locations by breaking the blocks");
            player.getInventory().clear();
            player.getInventory().setItem(0, magicHoe);
            player.getInventory().setItem(8, greenDye);
        }

        if (player.getInventory().getItemInMainHand().getType() == Material.GREEN_DYE
                && player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals(greenDyeName)
                && !plugin.getChestLocations().isEmpty()) {
            event.setCancelled(true);

            plugin.setSettingPlayerLocations(false);
            plugin.setSettingChestLocations(false);
            player.getInventory().clear();
            player.sendMessage(ChatColor.GREEN + "[" + plugin.getPrefix() + "]"
                    + " Click the sign that you want to use for joining the game");
            plugin.setSettingSign(true);
            player.teleport(Objects.requireNonNull(plugin.getServer().getWorld("world")).getSpawnLocation());

        }

        if (plugin.getSettingSign()) {
            if (!(state instanceof Sign)) {
                return;
            }
            event.setCancelled(true);
            Sign sign = (Sign) state;
            sign.setLine(0, ChatColor.AQUA + "" + ChatColor.BOLD + "SkyWars");
            sign.setLine(1, ChatColor.GOLD + plugin.getWorldName());
            sign.setLine(2, ChatColor.RED + "Awaiting");
            sign.setLine(3, ChatColor.AQUA + "" + ChatColor.BOLD + "[JOIN]");
            sign.update();
            Game game = new Game(plugin, worldHelper, "insane", plugin.getTemplateWorldName(), plugin.getWorldName(),
                    plugin.getSpawnLocations().size(), plugin.getSpawnLocations(), plugin.getChestLocations(),
                    block.getLocation());
            databaseManager.addGameToDatabase(game);
            player.sendMessage(ChatColor.GREEN + "[" + plugin.getPrefix() + "]" + " Setup was successful!");
            plugin.reloadGames();

            plugin.cleanup();
        }

        if (state instanceof Sign) {
            for (Game game : games) {
                if (isLocationEqual(game.getJoinBlockLocation(), block.getLocation())) {
                    event.setCancelled(true);
                    game.addPlayer(player);
                }
            }
        }

        if (player.getInventory().getItemInMainHand().getType() == Material.RED_DYE && player.getInventory()
                .getItemInMainHand().getItemMeta().getDisplayName().equals(ChatColor.RED + "Leave")) {
            event.setCancelled(true);
            for (Game game : games) {
                if (game.getPlayers().contains(player)) {
                    game.removePlayer(player);
                }
            }
        }
    }

    private boolean isLocationEqual(Location loc1, Location loc2) {
        if (loc1 == null || loc2 == null) {
            return false;
        }
        return loc1.getWorld().equals(loc2.getWorld()) &&
                loc1.getBlockX() == loc2.getBlockX() &&
                loc1.getBlockY() == loc2.getBlockY() &&
                loc1.getBlockZ() == loc2.getBlockZ();
    }

    @EventHandler
    public void onPlayerBreakBlock(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        assert block != null;
        BlockState state = block.getState();
        if (player.getInventory().getItemInMainHand().getType() == Material.IRON_AXE
                && player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals(stormBreakerName)) {
            event.setCancelled(true);
            if (!plugin.addSpawnLocation(event.getBlock().getLocation())) {
                player.sendMessage(ChatColor.RED + "[" + plugin.getPrefix() + "]" + " The location is already set!");
            } else {
                player.sendMessage(ChatColor.GOLD + "[" + plugin.getPrefix() + "]" + " Spawn Location set!");
            }
        }

        if (player.getInventory().getItemInMainHand().getType() == Material.IRON_HOE
                && player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals(magicHoeName)) {
            event.setCancelled(true);
            if(event.getBlock().getType() == Material.CHEST) {
                if (!plugin.addChestLocation(event.getBlock().getLocation())) {
                    player.sendMessage(ChatColor.RED + "[" + plugin.getPrefix() + "]" + " The location is already set!");
                } else {
                    player.sendMessage(ChatColor.GOLD + "[" + plugin.getPrefix() + "]" + " Chest Location set!");
                }
            } else {
                player.sendMessage(ChatColor.RED + "[" + plugin.getPrefix() + "]" + " Please only break a chest!");
            }
        }

        if (state instanceof Sign) {
            for (Game game : games) {
                if (isLocationEqual(game.getJoinBlockLocation(), block.getLocation())) {
                    if (!player.hasPermission("skywarsms.breakgamesign")) {
                        event.setCancelled(true);
                        player.sendMessage(ChatColor.RED + "[" + plugin.getPrefix() + "]"
                                + " You don't have permission to break this block");
                    } else {
                        if (!(player.getInventory().getItemInMainHand().getType() == Material.WOODEN_AXE
                                && player.getInventory().getItemInMainHand().getItemMeta().getDisplayName()
                                        .equals(destructorName))) {
                            event.setCancelled(true);
                            player.sendMessage(ChatColor.RED + "[" + plugin.getPrefix() + "]"
                                    + " You can only break this with " + ChatColor.GOLD + "Destructor3000");
                        }
                    }
                }
            }
        }
    }

    @EventHandler
    public void onPlayerDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItemDrop().getItemStack();

        if (item.getType() == Material.IRON_AXE
                && Objects.requireNonNull(item.getItemMeta()).getDisplayName().equals(stormBreakerName)) {
            event.setCancelled(true);
        }

        if (item.getType() == Material.RED_DYE
                && Objects.requireNonNull(item.getItemMeta()).getDisplayName().equals(redDyeName)) {
            event.setCancelled(true);
        }

        if (item.getType() == Material.IRON_HOE
                && Objects.requireNonNull(item.getItemMeta()).getDisplayName().equals(magicHoeName)) {
            event.setCancelled(true);
        }

        if (item.getType() == Material.GREEN_DYE
                && Objects.requireNonNull(item.getItemMeta()).getDisplayName().equals(greenDyeName)) {
            event.setCancelled(true);
        }

        if (item.getType() == Material.RED_DYE
                && Objects.requireNonNull(item.getItemMeta()).getDisplayName().equals(ChatColor.RED + "Leave")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        for (Game game : games) {
            if (game.getPlayers().contains(player) && game.getGameState().equals("Awaiting")) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        for (Game game : games) {
            if (game.getPlayers().contains(player)) {
                game.removePlayer(player);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;

        Game game = games.stream()
                .filter(g -> g.getPlayers().contains(player))
                .findFirst()
                .orElse(null);

        if (game == null)
            return;

        double finalDamage = event.getFinalDamage();
        double health = player.getHealth();

        if (finalDamage >= health) {
            event.setCancelled(true);
            player.sendTitle(
                    ChatColor.RED + "" + ChatColor.BOLD + "You Died!",
                    ChatColor.YELLOW + "Good luck next time",
                    10, 40, 10);

            String killer = "Unknown";
            if (player.getLastDamageCause() instanceof EntityDamageByEntityEvent entityEvent) {
                if (entityEvent.getDamager() instanceof Player damager) {
                    killer = damager.getName();
                } else if (entityEvent.getDamager() instanceof Projectile projectile &&
                        projectile.getShooter() instanceof Player shooter) {
                    killer = shooter.getName();
                }
            }

            game.broadcastMessage(ChatColor.YELLOW + player.getName() + ChatColor.RED +
                    " was eliminated by " + ChatColor.YELLOW + killer);

            game.removePlayer(player);
            player.playSound(player.getLocation(), Sound.ENTITY_WITHER_DEATH, 1.0f, 1.0f);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerVoidDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;
        if (event.getCause() != EntityDamageEvent.DamageCause.VOID)
            return;

        Game game = games.stream()
                .filter(g -> g.getPlayers().contains(player))
                .findFirst()
                .orElse(null);

        if (game == null)
            return;

        event.setCancelled(true);
        player.sendTitle(
                ChatColor.RED + "" + ChatColor.BOLD + "You Died!",
                ChatColor.YELLOW + "Fell into the void",
                10, 40, 10);
        game.broadcastMessage(ChatColor.YELLOW + player.getName() + ChatColor.RED +
                " fell into the void");
        game.removePlayer(player);
        player.setFallDistance(0);
        player.playSound(player.getLocation(), Sound.ENTITY_WITHER_DEATH, 1.0f, 1.0f);
    }
}
