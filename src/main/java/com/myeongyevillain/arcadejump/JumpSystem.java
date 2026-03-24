package com.myeongyevillain.arcadejump;

import com.myeongyevillain.arcadejump.utils.Config;
import com.myeongyevillain.arcadejump.utils.Utils;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static com.myeongyevillain.arcadejump.Arcadejump.*;
import static com.myeongyevillain.arcadejump.Gui.Gui.dataFolder;

public class JumpSystem implements Listener {

    private static final Random random = new Random();

    public static final Map<Player, Location> resetLoc = new HashMap<>();
    public static final Map<Player, Integer> streak = new HashMap<>();
    public static final Map<Player, String> playerMod = new HashMap<>();
    public static final Map<Player, Integer> jumpDiff = new HashMap<>();

    public static String getRandomMap(String mod) {
        String r;
        int size;
        int index;
        Config maplistdata = new Config(new File(dataFolder, "maplist.yml"));
        List<String> mapList = maplistdata.getStringList(mod);
        size = mapList.size();
        index = random.nextInt(size);
        r = mapList.get(index);
        return r;
    }

    public static void runJump(Player player, String mod, String map) {
        String disMod = Utils.getJumpMod(mod);
        if (!mod.equals("Free")) {
            map = getRandomMap(mod);
            streak.putIfAbsent(player, 0);
        }


        Config mapdata = new Config(new File(dataFolder, "mapdata.yml"));
        Location loc = mapdata.getLocation("Map." + map + ".Location");
        int diff = mapdata.getInteger("Map." + map + ".Difficulty");
        String prod = mapdata.getString("Map." + map + ".Producer");
        String disDiff = Utils.getJumpDiff(diff);

        playerMod.put(player, mod);
        resetLoc.put(player, loc);
        jumpDiff.put(player, diff);

        player.teleport(loc);
        player.playSound(player.getLocation(), Sound.ENTITY_ARROW_HIT_PLAYER, 1.0f, 1.0f);

        player.sendMessage("§7--------------------");
        player.sendMessage(disMod + "§7[ " + map + "§7 ]");
        player.sendMessage(" §7난이도 : §f" + disDiff + "§7 [ " + diff + "§7 ]");
        player.sendMessage(" §7제작자 : §f" + prod);
        player.sendMessage(" §f점프맵을 §e클리어§f하세요!");
        player.sendMessage("§7--------------------");

        TextComponent hovermessage1 = new TextComponent("§f( §e/점프맵 바꾸기 §f) ");
        TextComponent message1 = new TextComponent("§f를 클릭하거나 입력해 점프맵을 바꾸세요 §7(연속 클리어 초기화)");
        hovermessage1.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("클릭 시 명령어가 실행됩니다").create()));
        hovermessage1.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/점프맵 바꾸기"));
        TextComponent hovermessage2 = new TextComponent("§f( §a/점프맵 나가기 §f) ");
        TextComponent message2 = new TextComponent("§f를 클릭하거나 입력해 점프맵에서 나갈 수 있습니다");
        hovermessage2.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("클릭 시 명령어가 실행됩니다").create()));
        hovermessage2.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/점프맵 나가기"));

        int remainStreak;
        switch (mod) {
            case "Casual":
                remainStreak = 5 - streak.get(player);
                player.sendMessage("§f다음 §a특별 보상§f까지 남은 클리어 수 §7: §e§l" + remainStreak);
                player.sendMessage(hovermessage1, message1);
                break;
            case "Hard":
                remainStreak = 3 - streak.get(player);
                player.sendMessage("§f다음 §a특별 보상§f까지 남은 클리어 수 §7: §e§l" + remainStreak);
                player.sendMessage(hovermessage1, message1);
                break;
            default:
                break;
        }
        player.sendMessage(hovermessage2, message2);

    }

    public static void clearJump(Player player) {
        int diff = jumpDiff.get(player);
        ItemStack prize = reward;
        String streakPrizeName = streakReward.getItemMeta().getDisplayName();
        String prizeName = reward.getItemMeta().getDisplayName();
        streak.putIfAbsent(player, 0);
        Integer rawStreak = streak.get(player);
        switch (diff) {
            case 4:
            case 5:
            case 6:
                prize.setAmount(2);
                break;
            case 7:
            case 8:
            case 9:
                prize.setAmount(3);
                break;
            case 10:
                prize.setAmount(5);
                break;
            default:
                prize.setAmount(1);
                break;
        }
        player.getInventory().addItem(prize);
        player.sendMessage(prefix + "클리어 보상을 받았습니다! §7( " + prizeName + "§7 X" + prize.getAmount() + " )");

        switch (playerMod.get(player)) {
            case "Casual":
                rawStreak = rawStreak + 1;
                if (rawStreak == 5) {
                    player.getInventory().addItem(streakReward);
                    player.sendMessage(prefix + "§a특별 보상§f을 받았습니다! §7( " + streakPrizeName + "§7 )");
                    rawStreak = 0;
                }
                streak.put(player, rawStreak);
                runJump(player, "Casual", null);
                break;
            case "Hard":
                rawStreak = rawStreak + 1;
                if (rawStreak == 3) {
                    player.getInventory().addItem(streakReward);
                    player.sendMessage(prefix + "§a특별 보상§f을 받았습니다! §7( " + streakPrizeName + "§7 )");
                    rawStreak = 0;
                }
                streak.put(player, rawStreak);
                runJump(player, "Hard", null);
                break;
            default:
                player.teleport(lobby);
                removeJump(player);
                player.sendMessage(prefix + "점프맵에서 나갔습니다");
                break;
        }
        player.sendTitle("§a§lCLEAR!", "§7점프맵을 §f클리어 §7했습니다!", 0, 40, 10);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
    }

    public static void resetJump(Player player) {
        if (playerMod.get(player) == null) {
            player.sendMessage(prefix + "점프맵에 입장해있지 않습니다");
            return;
        }
        player.teleport(resetLoc.get(player));
        player.playSound(player.getLocation(), Sound.ENTITY_ARROW_HIT_PLAYER, 1.0f, 1.0f);
    }

    public static void removeJump(Player player) {
        playerMod.remove(player);
        resetLoc.remove(player);
        streak.remove(player);
        jumpDiff.remove(player);
    }
}
