package org.vahangev.skywarsms;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class DatabaseManager {
    private final SkyWarsMS plugin;
    private final WorldHelper worldHelper;
    private Connection connection;

    public DatabaseManager(SkyWarsMS plugin, WorldHelper worldHelper) {
        this.plugin = plugin;
        this.worldHelper = worldHelper;
        initializeDatabase();
    }

    private void initializeDatabase() {
        try {
            File dataFolder = plugin.getDataFolder();
            if (!dataFolder.exists()) {
                dataFolder.mkdirs();
            }

            File dbFile = new File(dataFolder, "skywars.db");
            String url = "jdbc:sqlite:" + dbFile.getAbsolutePath();

            connection = DriverManager.getConnection(url);
            createTables();
            plugin.getLogger().info("Database initialized successfully!");
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to initialize database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createTables() throws SQLException {
        String gamesTable = "CREATE TABLE IF NOT EXISTS games_sw (" +
                "map_name TEXT PRIMARY KEY, " +
                "template_name TEXT NOT NULL, " +
                "mode TEXT NOT NULL, " +
                "max_players INTEGER NOT NULL, " +
                "player_spawn_coords TEXT NOT NULL, " +
                "join_block_coord TEXT NOT NULL, " +
                "game_status TEXT NOT NULL, " +
                "chest_positions TEXT NOT NULL" +
                ")";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(gamesTable);
        }
    }

    public void addGameToDatabase(Game game) {
        try {
            String sql = "INSERT OR REPLACE INTO games_sw (map_name, template_name, mode, max_players, player_spawn_coords, join_block_coord, game_status, chest_positions) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, game.getMapName());
                stmt.setString(2, game.getTemplateName());
                stmt.setString(3, game.getMode());
                stmt.setInt(4, game.getMaxPlayers());
                stmt.setString(5, serializeLocations(game.getPlayerSpawnLocations()));
                stmt.setString(6, serializeLocation(game.getJoinBlockLocation()));
                stmt.setString(7, game.getGameState());
                stmt.setString(8, serializeLocations(game.getChestLocations()));
                stmt.executeUpdate();
            }
            plugin.getLogger().info("Game successfully added to database.");
        } catch (SQLException e) {
            plugin.getLogger().severe("Error adding game to database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<Game> getAllGames() {
        List<Game> games = new ArrayList<>();

        try {
            String sql = "SELECT * FROM games_sw";
            try (PreparedStatement stmt = connection.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String mapName = rs.getString("map_name");
                    String templateName = rs.getString("template_name");
                    String mode = rs.getString("mode");
                    int maxPlayers = rs.getInt("max_players");
                    List<Location> spawnLocations = deserializeLocations(rs.getString("player_spawn_coords"));
                    List<Location> chestLocations = deserializeLocations(rs.getString("chest_positions"));
                    Location joinBlock = deserializeLocation(rs.getString("join_block_coord"));
                    Game game = new Game(plugin, worldHelper, mode, templateName, mapName, maxPlayers,
                            spawnLocations, chestLocations, joinBlock);
                    games.add(game);
                }
            }
            plugin.getLogger().info("Fetched " + games.size() + " games from database.");
        } catch (SQLException e) {
            plugin.getLogger().severe("Error fetching games from database: " + e.getMessage());
            e.printStackTrace();
        }

        return games;
    }

    public String serializeLocation(Location location) {
        if (location == null)
            return "";
        return String.format("%s,%f,%f,%f,%f,%f",
                location.getWorld().getName(),
                location.getX(), location.getY(), location.getZ(),
                location.getYaw(), location.getPitch());
    }

    public Location deserializeLocation(String str) {
        if (str == null || str.isEmpty())
            return null;
        String[] parts = str.split(",");
        if (parts.length < 6)
            return null;
        World world = Bukkit.getWorld(parts[0]);
        if (world == null)
            return null;
        try {
            double x = Double.parseDouble(parts[1]);
            double y = Double.parseDouble(parts[2]);
            double z = Double.parseDouble(parts[3]);
            float yaw = Float.parseFloat(parts[4]);
            float pitch = Float.parseFloat(parts[5]);
            return new Location(world, x, y, z, yaw, pitch);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public String serializeLocations(List<Location> locations) {
        if (locations == null || locations.isEmpty())
            return "";
        return locations.stream().map(this::serializeLocation).collect(Collectors.joining("|"));
    }

    public List<Location> deserializeLocations(String str) {
        if (str == null || str.isEmpty())
            return new ArrayList<>();
        return Arrays.stream(str.split("\\|"))
                .map(this::deserializeLocation)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Error closing database: " + e.getMessage());
        }
    }
}
