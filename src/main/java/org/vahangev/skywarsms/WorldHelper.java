package org.vahangev.skywarsms;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class WorldHelper {
    private final SkyWarsMS plugin;

    public WorldHelper(SkyWarsMS plugin) {
        this.plugin = plugin;
    }

    public boolean backupWorld(String worldName, String backupName) {
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            plugin.getLogger().warning("World " + worldName + " not found!");
            return false;
        }

        File worldFolder = world.getWorldFolder();
        File backupFolder = new File(plugin.getDataFolder(), "backups");
        if (!backupFolder.exists())
            backupFolder.mkdirs();

        File backupFile = new File(backupFolder, backupName + ".zip");

        try (FileOutputStream fos = new FileOutputStream(backupFile);
                ZipOutputStream zos = new ZipOutputStream(fos)) {
            zipFolder(worldFolder, worldFolder.getName(), zos);
            plugin.getLogger().info("World " + worldName + " backed up successfully as " + backupName);
        } catch (IOException e) {
            plugin.getLogger().severe("Error backing up world: " + e.getMessage());
            return false;
        }
        return true;
    }

    private void zipFolder(File folder, String baseName, ZipOutputStream zos) throws IOException {
        File[] files = folder.listFiles();
        if (files == null)
            return;

        for (File file : files) {
            if (file.isDirectory()) {
                zipFolder(file, baseName + "/" + file.getName(), zos);
            } else {
                zos.putNextEntry(new ZipEntry(baseName + "/" + file.getName()));
                Files.copy(file.toPath(), zos);
                zos.closeEntry();
            }
        }
    }

    public World cloneWorld(String templateName, String newWorldName) throws IOException {
        File container = Bukkit.getWorldContainer();
        File source = new File(container, templateName);
        File target = new File(container, newWorldName);

        if (!source.exists()) {
            throw new IOException("Template world not found: " + templateName);
        }

        if (target.exists()) {
            plugin.getLogger().info("Removing existing world folder: " + newWorldName);
            deleteFolder(target);
        }

        plugin.getLogger().info("Cloning world from " + templateName + " to " + newWorldName);
        copyFolder(source, target);

        File uidFile = new File(target, "uid.dat");
        if (uidFile.exists()) {
            Files.deleteIfExists(uidFile.toPath());
            plugin.getLogger().info("Deleted uid.dat from cloned world");
        }

        File sessionLock = new File(target, "session.lock");
        if (sessionLock.exists()) {
            Files.deleteIfExists(sessionLock.toPath());
            plugin.getLogger().info("Deleted session.lock from cloned world");
        }

        WorldCreator wc = new WorldCreator(newWorldName);
        World newWorld = wc.createWorld();
        plugin.getLogger().info("World " + newWorldName + " loaded successfully!");
        return newWorld;
    }

    private void copyFolder(File source, File target) throws IOException {
        if (!target.exists())
            target.mkdirs();
        for (File file : source.listFiles()) {
            File dest = new File(target, file.getName());
            if (file.isDirectory()) {
                copyFolder(file, dest);
            } else {
                Files.copy(file.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    public boolean deleteGameWorld(String worldName) {
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            plugin.getLogger().warning("World " + worldName + " not found or already unloaded.");
            return false;
        }

        World mainWorld = Bukkit.getWorlds().get(0);
        for (Player player : world.getPlayers()) {
            player.teleport(mainWorld.getSpawnLocation());
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            plugin.getLogger().info("Unloading world " + worldName + "...");
            Bukkit.unloadWorld(world, false);

            Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                try {
                    deleteFolder(world.getWorldFolder());
                    plugin.getLogger().info("World " + worldName + " deleted successfully.");
                } catch (IOException e) {
                    plugin.getLogger().severe("Failed to delete world " + worldName + ": " + e.getMessage());
                }
            });
        }, 40L);
        return true;
    }

    private void deleteFolder(File folder) throws IOException {
        if (folder == null || !folder.exists())
            return;
        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory())
                    deleteFolder(file);
                else
                    Files.deleteIfExists(file.toPath());
            }
        }
        Files.deleteIfExists(folder.toPath());
    }

    public boolean restoreWorldFromBackup(String worldName) {
        File backupFolder = new File(plugin.getDataFolder(), "backups");
        File backupFile = new File(backupFolder, worldName + ".zip");
        File worldFolder = new File(Bukkit.getWorldContainer(), worldName);

        if (!backupFile.exists()) {
            plugin.getLogger().warning("Backup for world " + worldName + " not found!");
            return false;
        }

        try {
            deleteFolder(worldFolder);
            unzip(backupFile, worldFolder);
            plugin.getLogger().info("World " + worldName + " restored from backup!");
        } catch (IOException e) {
            plugin.getLogger().severe("Error restoring world: " + e.getMessage());
            return false;
        }

        return true;
    }

    private void unzip(File zipFile, File destDir) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile))) {
            ZipEntry zipEntry;
            while ((zipEntry = zis.getNextEntry()) != null) {
                File newFile = new File(destDir, zipEntry.getName());
                if (zipEntry.isDirectory()) {
                    newFile.mkdirs();
                } else {
                    new File(newFile.getParent()).mkdirs();
                    Files.copy(zis, newFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }
}
