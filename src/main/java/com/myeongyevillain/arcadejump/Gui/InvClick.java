package com.myeongyevillain.arcadejump.Gui;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.myeongyevillain.arcadejump.Gui.Gui.invs;
import static com.myeongyevillain.arcadejump.JumpSystem.runJump;

public class InvClick implements Listener {


    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().contains("[점프맵]")) {
            return;
        }
        Player player = (Player) event.getWhoClicked();

        event.setCancelled(true);
        String invName = event.getView().getTitle().replace("§8§l", "");
        String rawName = invName.replace("[점프맵] ", "");

        if (rawName.equals("모드 선택")){
            int slot = event.getRawSlot();
            if (slot == 10) {
                player.performCommand("점프맵 캐주얼");
            } else if (slot == 12) {
                player.performCommand("점프맵 하드");
            } else if (slot == 14) {
                player.performCommand("점프맵 프리");
            }
        }else{
            int slot = event.getRawSlot();
            if (slot == 0) {
                if (rawName.contains("All")) {
                    player.openInventory(invs.get("invCasual1"));
                } else if (rawName.contains("Casual")) {
                    player.openInventory(invs.get("invHard1"));
                } else if (rawName.contains("Hard")) {
                    player.openInventory(invs.get("invAll1"));
                }
            } else if (slot >= 9 && slot <= 44) {
                if (event.getCurrentItem() == null) {
                    return;
                }
                String[] replace = {"《", "》", "§", "e", "f"};
                String pattern = String.join("|", replace);
                Pattern regex = Pattern.compile(pattern);
                Matcher matcher = regex.matcher(event.getCurrentItem().getItemMeta().getDisplayName());
                String map = matcher.replaceAll("");
                runJump(player, "Free", map);
            } else if (slot == 49) {
                player.performCommand("점프맵 메뉴");
            } else if (slot == 48 || slot == 50) {
                int length = rawName.length();
                char lastChar = rawName.charAt(length-1);
                int page = (int) lastChar;
                String mod = "All";
                if (rawName.contains("Casual")) {
                    mod = "Casual";
                } else if (rawName.contains("Hard")) {
                    mod = "Hard";
                }
                if (slot == 48) {
                    page = page-1;
                }else{
                    page = page+1;
                }
                if (invs.get("inv" + mod + page) != null){
                    if (invs.get("inv" + mod + page) != null) {
                        player.openInventory(invs.get("inv" + mod + page));
                    }
                }
            }
        }
    }

}
