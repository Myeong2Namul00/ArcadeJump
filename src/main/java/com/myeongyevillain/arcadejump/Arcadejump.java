package com.myeongyevillain.arcadejump;

import com.myeongyevillain.arcadejump.Gui.Gui;
import com.myeongyevillain.arcadejump.Gui.InvClick;
import com.myeongyevillain.arcadejump.command.JumpCommand;
import com.myeongyevillain.arcadejump.utils.Config;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

import static com.myeongyevillain.arcadejump.Gui.Gui.dataFolder;

public final class Arcadejump extends JavaPlugin implements Listener {

    private static Gui gui;

    public static String prefix;

    public static Config configuataion;

    public static Location lobby;
    public static Location menuBlock;
    public static ItemStack reward;
    public static ItemStack streakReward;
    public static String jumpWorld;

    public static void jumpReload() {
        for (Player player : Bukkit.getOnlinePlayers())
            player.sendMessage(prefix + "§f시스템 리로드 중... §c렉§f이 걸릴 수 있습니다...");
        Bukkit.getLogger().info("점프맵 시스템 리로드 중... 렉이 걸릴 수 있습니다...");
        gui.reloadGui();
        Config config = new Config(new File(dataFolder, "config.yml"));
        lobby = config.getLocation("lobby");
        menuBlock = config.getLocation("menublock");
        reward = config.getItemStack("prize");
        streakReward = config.getItemStack("streakprize");
        jumpWorld = config.getString("world");
    }


    @Override
    public void onEnable() {
        // Plugin startup logic
        getCommand("점프맵").setExecutor(new JumpCommand());
        getCommand("점프맵관리").setExecutor(new JumpCommand());

        InvClick invClick = new InvClick();
        Interact interact = new Interact();
        getServer().getPluginManager().registerEvents(invClick, this);
        getServer().getPluginManager().registerEvents(interact, this);
        getServer().getPluginManager().registerEvents(this, this);

        // YAML 파일이 존재하지 않으면 생성
        File configFile = new File(getDataFolder(), "config.yml");
        if (!configFile.exists()) {
            saveResource("config.yml", false);
            getLogger().info("컨피그가 존재하지 않습니다. 새로 생성합니다.");
        }

        configuataion = new Config(new File(getDataFolder(), "config.yml"));
        configuataion.saveConfig();

        // YAML 파일 로드
        prefix = configuataion.getString("prefix");

        gui = new Gui(this);

        jumpReload();

    }

    @Override
    public void onDisable() {
        saveConfig();
        // Plugin shutdown logic
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (player.getWorld().getName().equals(jumpWorld)) {
            player.teleport(lobby);
        }
    }
}
