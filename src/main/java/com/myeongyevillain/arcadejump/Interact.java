package com.myeongyevillain.arcadejump;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.EquipmentSlot;

import static com.myeongyevillain.arcadejump.Arcadejump.jumpWorld;
import static com.myeongyevillain.arcadejump.Arcadejump.menuBlock;
import static com.myeongyevillain.arcadejump.JumpSystem.clearJump;
import static com.myeongyevillain.arcadejump.JumpSystem.playerMod;

public class Interact implements Listener {

    @EventHandler
    public void onPlayerInteract(org.bukkit.event.player.PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!player.getWorld().getName().equals(jumpWorld)) {
            return;
        }
        if (!event.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
            return;
        }
        if (event.getHand().equals(EquipmentSlot.OFF_HAND)) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null) {
            return;
        }

        if (block.getLocation().equals(menuBlock)) {
            if (playerMod.get(player) == null) {
                event.setCancelled(true);
                player.performCommand("점프맵 메뉴");
                return;
            }
        }
        if (playerMod.get(player) != null) {
            if (block.getType() == Material.EMERALD_BLOCK) {
                event.setCancelled(true);
                clearJump(player);
            }
        }
    }
}
