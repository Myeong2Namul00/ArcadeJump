package com.myeongyevillain.arcadejump.utils;

import java.io.File;
import java.io.IOException;
import java.util.*;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

public class Config {
    private File file;

    private FileConfiguration fileConfig;

    public Config(File file) {
        this.file = file;
        if (file.exists()) {
            this.fileConfig = (FileConfiguration)YamlConfiguration.loadConfiguration(file);
        } else {
            YamlConfiguration yaml = new YamlConfiguration();
            this.fileConfig = (FileConfiguration)yaml;
        }
    }

    public FileConfiguration getConfig() {
        return this.fileConfig;
    }

    public void set(String key, Object value) {
        this.fileConfig.set(key, value);
    }

    public void setLocation(String key, Location loc) {
        this.fileConfig.set(key, loc);
    }

    public void setItemStack(String key, ItemStack item) {
        this.fileConfig.set(key, item);
    }

    public void setUUID(String key, UUID uuid) {
        this.fileConfig.set(key, uuid.toString());
    }

    public String getString(String key) {
        return this.fileConfig.getString(key);
    }

    public Boolean getBoolean(String key) {
        return Boolean.valueOf(this.fileConfig.getBoolean(key));
    }

    public Integer getInteger(String key) {
        return Integer.valueOf(this.fileConfig.getInt(key));
    }

    public ItemStack getItemStack(String key) {
        return this.fileConfig.getItemStack(key);
    }

    public ItemStack getItemStack(String key, ItemStack item) {
        return this.fileConfig.getItemStack(key, item);
    }

    public List<String> getStringList(String key) {
        return this.fileConfig.getStringList(key);
    }

    public Location getLocation(String key) {
        return this.fileConfig.getLocation(key);
    }

    public Map<String, Object> getValues(String key) {
        if (this.fileConfig.getConfigurationSection(key) == null)
            return null;
        if (this.fileConfig.getConfigurationSection(key).getValues(true) == null)
            return null;
        return this.fileConfig.getConfigurationSection(key).getValues(true);
    }

    public List<Map<?, ?>> getMapList(String key) {
        return this.fileConfig.getMapList(key);
    }

    public void saveConfig() {
        try {
            this.fileConfig.save(this.file);
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }
}
