package com.myeongyevillain.arcadejump.command;

import com.myeongyevillain.arcadejump.Arcadejump;
import com.myeongyevillain.arcadejump.Gui.Gui;
import com.myeongyevillain.arcadejump.utils.Config;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.myeongyevillain.arcadejump.Arcadejump.*;
import static com.myeongyevillain.arcadejump.Gui.Gui.dataFolder;
import static com.myeongyevillain.arcadejump.Gui.Gui.invs;
import static com.myeongyevillain.arcadejump.JumpSystem.*;
import static com.myeongyevillain.arcadejump.utils.Utils.isInteger;

public class JumpCommand implements CommandExecutor, TabExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, org.bukkit.command.@NotNull Command command, @NotNull String label, @NotNull String[] args) {
        Player player = (Player) sender;
        if (command.getName().equalsIgnoreCase("점프맵")) {
            if (args.length == 0){
                if (playerMod.get(player) != null) {
                    player.sendMessage(prefix + "점프맵에서 나가려면 §e/점프맵 나가기 §f를 입력해주세요");
                    return true;
                }
                player.teleport(lobby);
                sender.sendMessage(prefix + "점프맵 로비로 이동했습니다.");
            } else if ((args[0].equalsIgnoreCase("도움말"))) {
                sender.sendMessage(prefix + "명령어 목록");
                sender.sendMessage("");
                sender.sendMessage("§e/점프맵 §7- 점프맵 로비로 이동합니다");
                sender.sendMessage("§e/점프맵 메뉴 §7- 점프맵 메뉴를 오픈합니다");
                sender.sendMessage("§e/점프맵 도움말 §7- 이 도움말을 출력합니다");
                sender.sendMessage("");
                sender.sendMessage("§e/점프맵 캐주얼 §7- 캐주얼 모드에 입장합니다");
                sender.sendMessage("§e/점프맵 하드 §7- 하드 모드에 입장합니다");
                sender.sendMessage("§e/점프맵 프리 §7- 프리 모드 선택 메뉴를 오픈합니다");
                sender.sendMessage("");
                sender.sendMessage("§e/점프맵 나가기 §7- 점프맵에서 퇴장하고 로비로 돌아갑니다");
                sender.sendMessage("§e/점프맵 바꾸기 §7- 다른 점프맵으로 바꿉니다");
                sender.sendMessage("§e/점프맵 리셋 §7- 현재 점프맵의 시작 지점으로 이동합니다");
            } else if ((args[0].equalsIgnoreCase("메뉴"))) {
                player.openInventory(invs.get("invMod"));
                player.playSound(player.getLocation(), Sound.ENTITY_ARROW_HIT_PLAYER, 1.0f, 1.0f);
            } else if ((args[0].equalsIgnoreCase("캐주얼"))) {
                if (playerMod.get(player) != null) {
                    player.sendMessage(prefix + "이미 점프맵에 입장해있습니다");
                    return true;
                }
                runJump(player, "Casual", null);
            } else if ((args[0].equalsIgnoreCase("하드"))) {
                if (playerMod.get(player) != null) {
                    player.sendMessage(prefix + "이미 점프맵에 입장해있습니다");
                    return true;
                }
                runJump(player, "Hard", null);
            } else if ((args[0].equalsIgnoreCase("프리"))) {
                if (playerMod.get(player) != null) {
                    player.sendMessage(prefix + "이미 점프맵에 입장해있습니다");
                    return true;
                }
                player.openInventory(invs.get("invAll1"));
                player.playSound(player.getLocation(), Sound.ENTITY_ARROW_HIT_PLAYER, 1.0f, 1.0f);
            } else if ((args[0].equalsIgnoreCase("나가기"))) {
                if (playerMod.get(player) == null) {
                    player.sendMessage(prefix + "점프맵에 입장해있지 않습니다");
                    return true;
                }
                removeJump(player);
                player.teleport(lobby);
                player.sendMessage(prefix + "점프맵에서 나갔습니다");
            } else if ((args[0].equalsIgnoreCase("바꾸기"))) {
                if (playerMod.get(player) == null) {
                    player.sendMessage(prefix + "점프맵에 입장해있지 않습니다");
                    return true;
                }
                switch (playerMod.get(player)) {
                    case "Casual":
                    case "Hard":
                        player.sendMessage(prefix + "점프맵을 바꿨습니다");
                        streak.put(player, 0);
                        runJump(player, playerMod.get(player), null);
                        break;
                    default:
                        removeJump(player);
                        player.teleport(lobby);
                        player.openInventory(invs.get("invAll1"));
                        player.playSound(player.getLocation(), Sound.ENTITY_ARROW_HIT_PLAYER, 1.0f, 1.0f);
                        break;
                }
            } else if ((args[0].equalsIgnoreCase("리셋"))) {
                resetJump(player);
            }
        } else if (command.getName().equalsIgnoreCase("점프맵관리")) {
            if (!sender.isOp()) {
                sender.sendMessage("§c권한이 없습니다");
                return true;
            }
            if (args.length == 0 || args[0].equals("도움말")) {
                TextComponent hovermessage = new TextComponent("§7-§b§l 여기 ");
                TextComponent message = new TextComponent("§7에 마우스를 올리면 [이름]에 넣을 GUI 코드가 나옵니다");
                hovermessage.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Gui 코드 리스트\nmod.Casual\nmod.Hard\nmod.Free\nmod.Challange\nmod.MapDev\ngui.FreeFilter.All\ngui.FreeFilter.Casual\ngui.FreeFilter.Hard\ngui.FreeTop\ngui.FreeBottom\ngui.FreePageup\ngui.FreePagedown").create()));
                sender.sendMessage(prefix + "관리자 명령어");
                sender.sendMessage("");
                sender.sendMessage("§e/점프맵관리 월드설정 §7- 점프맵 시스템이 작동할 월드를 현재 월드로 설정합니다");
                sender.sendMessage("§e/점프맵관리 로비설정 §7- 로비 위치를 현재 위치(바라보는 방향 포함)로 설정합니다");
                sender.sendMessage("§e/점프맵관리 메뉴블록 §7- 바라보는 블록을 우클릭시 메뉴를 출력하게 설정합니다");
                sender.sendMessage("§e/점프맵관리 보상설정 §7- 손에 든 아이템으로 클리어 보상을 설정합니다");
                sender.sendMessage("§e/점프맵관리 특별보상설정 §7- 손에 든 아이템으로 연속 클리어 보상을 설정합니다");
                sender.sendMessage("§e/점프맵관리 열기 §7- 점프맵 메뉴를 엽니다");
                sender.sendMessage("§e/점프맵관리 리로드 §7- 점프맵 시스템을 리로드합니다");
                sender.sendMessage("§e/점프맵관리 gui [이름] §7- 손에 든 아이템으로 GUI 아이템을 설정합니다");
                sender.sendMessage(hovermessage, message);
                sender.sendMessage("");
                sender.sendMessage("§c- 점프맵 이름에 띄어쓰기가 포함된 경우 _(언더바) 삽입으로 처리해주세요");
                sender.sendMessage("§e/점프맵관리 등록 [난이도] [제작자] [점프맵이름]");
                sender.sendMessage("§7- 현재 위치(바라보는 방향 포함)로 점프맵 시작 위치가 설정되고");
                sender.sendMessage("§7- 손에 든 아이템으로 해당 점프맵의 아이콘이 설정됩니다");
                sender.sendMessage("§e/점프맵관리 제거 [점프맵이름]");
                sender.sendMessage("§7- 점프맵을 제거할 때 쓰는 명령어입니다.");
                sender.sendMessage("§e/점프맵관리 모드등록 [Casual/Hard] [등록/제거] [점프맵이름]");
                sender.sendMessage("§7- 캐주얼/하드 모드에 점프맵을 등록할 때 쓰는 명령어입니다");
                sender.sendMessage("");
                return true;
            } else if ((args[0].equalsIgnoreCase("로비설정"))) {
                Location loc = player.getLocation();
                configuataion.setLocation("lobby", loc);
                sender.sendMessage(prefix + "로비의 위치가 현재 위치로 설정되었습니다");
            } else if ((args[0].equalsIgnoreCase("월드설정"))) {
                World world = player.getWorld();
                configuataion.set("world", world.getName());
                sender.sendMessage(prefix + "점프맵 월드가 " + world + " 로 설정되었습니다");
            } else if ((args[0].equalsIgnoreCase("메뉴블록"))) {
                Block target = player.getTargetBlock(null, 5);
                Location loc = target.getLocation();
                configuataion.setLocation("menublock", loc);
                sender.sendMessage(prefix + "메뉴 블록 위치가 바라보는 블록 위치로 설정되었습니다");
            } else if ((args[0].equalsIgnoreCase("보상설정"))) {
                ItemStack i = player.getInventory().getItemInMainHand();
                if (i.getType().equals(Material.AIR)) {
                    sender.sendMessage(prefix + "§c손에 아이템을 들고 설정해주세요!");
                    return true;
                }
                configuataion.setItemStack("prize", i);
                sender.sendMessage(prefix + "보상이 손에 든 아이템으로 설정되었습니다");
            }else if ((args[0].equalsIgnoreCase("특별보상설정"))) {
                ItemStack i = player.getInventory().getItemInMainHand();
                if (i.getType().equals(Material.AIR)) {
                    sender.sendMessage(prefix + "§c손에 아이템을 들고 설정해주세요!");
                    return true;
                }
                configuataion.setItemStack("streakprize", i);
                sender.sendMessage(prefix + "특별 보상이 손에 든 아이템으로 설정되었습니다");
            } else if ((args[0].equalsIgnoreCase("열기"))) {
                List<String> elements = new ArrayList<>(invs.keySet());
                if (elements.contains(args[1])) {
                    Inventory inv = invs.get(args[1]);
                    player.openInventory(inv);
                }else{
                    Inventory inv = invs.get("invMod");
                    player.openInventory(inv);
                }
            } else if ((args[0].equalsIgnoreCase("리로드"))) {
                jumpReload();
                sender.sendMessage(prefix + "점프맵 시스템 리로드 완료");
            } else if ((args[0].equalsIgnoreCase("gui"))) {
                if (args[1].isEmpty()) {
                    sender.sendMessage(prefix + "§c코드를 적어주세요!");
                    return true;
                }
                ItemStack i = player.getInventory().getItemInMainHand();
                if (i.getType().equals(Material.AIR)) {
                    sender.sendMessage(prefix + "§c손에 아이템을 들고 설정해주세요!");
                    return true;
                }
                Config guiitem = new Config(new File(dataFolder, "guiitem.yml"));
                guiitem.setItemStack(args[1], i);
                guiitem.saveConfig();
                sender.sendMessage(prefix + "§7" + args[1] + "§f 이(가) 손에 든 아이템으로 설정되었습니다");
            } else if ((args[0].equalsIgnoreCase("등록"))) {
                if ((args.length < 3 || args[2].isEmpty()) || (args.length < 4 || args[3].isEmpty())) {
                    sender.sendMessage(prefix + "§c/점프맵관리 등록 [난이도] [제작자] [점프맵이름]");
                    return true;
                }
                ItemStack i = player.getInventory().getItemInMainHand();
                if (i.getType().equals(Material.AIR)) {
                    sender.sendMessage(prefix + "§c손에 아이템을 들고 설정해주세요!");
                    return true;
                }
                if (!isInteger(args[1])) {
                    sender.sendMessage(prefix + "§c난이도를 정확히 입력해주세요 (1 - 10)");
                    return true;
                }
                Integer diff = Integer.parseInt(args[1]);
                Config mapdata = new Config(new File(dataFolder, "mapdata.yml"));
                Config maplistdata = new Config(new File(dataFolder, "maplist.yml"));
                String mapName = args[3].replace("_", " ");
                Location loc = player.getLocation();
                List<String> mapList = maplistdata.getStringList("All");

                if (mapList.contains(mapName)) {
                    sender.sendMessage(prefix + "§c해당 이름을 가진 점프맵이 이미 존재합니다!");
                    return true;
                }

                mapList.add(mapName);
                maplistdata.set("All", mapList);
                mapdata.setLocation("Map." + mapName + ".Location", loc);
                mapdata.set("Map." + mapName + ".Difficulty", diff);
                mapdata.set("Map." + mapName + ".Producer", args[2]);
                mapdata.setItemStack("Map." + mapName + ".Icon", i);

                mapdata.saveConfig();
                maplistdata.saveConfig();

                sender.sendMessage(prefix + "§b점프맵 생성 완료!");
                sender.sendMessage(" §7이름 : §f" + mapName);
                sender.sendMessage(" §7난이도 : §f" + diff);
                sender.sendMessage(" §7제작자 : §f" + args[2]);
                sender.sendMessage(" §7현재 위치로 점프맵 시작 지점 설정됨!");

            } else if ((args[0].equalsIgnoreCase("제거"))) {
                Config mapdata = new Config(new File(dataFolder, "mapdata.yml"));
                Config maplistdata = new Config(new File(dataFolder, "maplist.yml"));
                List<String> mapListAll = maplistdata.getStringList("All");
                String mapName = args[1].replace("_", " ");
                if (!mapListAll.contains(mapName)) {
                    sender.sendMessage(prefix + "§c해당 이름을 가진 점프맵이 없습니다!");
                    return true;
                }
                List<String> mapListCasual = maplistdata.getStringList("Casual");
                List<String> mapListHard = maplistdata.getStringList("Hard");
                mapListAll.remove(mapName);
                mapListCasual.remove(mapName);
                mapListHard.remove(mapName);
                mapdata.set("Map." + mapName, null);

                maplistdata.set("All", mapListAll);
                maplistdata.set("Casual", mapListCasual);
                maplistdata.set("Hard", mapListHard);

                mapdata.saveConfig();
                maplistdata.saveConfig();

                sender.sendMessage(prefix + mapName + "§f 점프맵 제거 완료!");

            } else if ((args[0].equalsIgnoreCase("모드등록"))) {
                if ((args.length < 3 || args[2].isEmpty()) || (args.length < 4 || args[3].isEmpty())) {
                    sender.sendMessage(prefix + "§c/점프맵관리 모드등록 [Casual/Hard] [등록/제거] [점프맵이름]");
                    return true;
                }
                Config maplistdata = new Config(new File(dataFolder, "maplist.yml"));
                List<String> mapListAll = maplistdata.getStringList("All");
                String mapName = args[3].replace("_", " ");

                if (!mapListAll.contains(mapName)) {
                    sender.sendMessage(prefix + "§c해당 이름을 가진 점프맵이 없습니다!");
                    return true;
                }
                List<String> mapList;
                if (args[1].equalsIgnoreCase("Casual")){
                    mapList = maplistdata.getStringList("Casual");
                }else if (args[1].equalsIgnoreCase("Hard")) {
                    mapList = maplistdata.getStringList("Hard");
                }else{
                    sender.sendMessage(prefix + "§c/점프맵관리 모드등록 [Casual/Hard] [등록/제거] [점프맵이름]");
                    return true;
                }

                if (args[2].equals("제거")) {
                    if (!mapList.contains(mapName)) {
                        sender.sendMessage(prefix + "§c해당 점프맵은 " + args[1] + " 모드에 등록되지 않았습니다!");
                        return true;
                    }
                    mapList.remove(mapName);
                    maplistdata.set(args[1], mapList);
                    maplistdata.saveConfig();
                    sender.sendMessage(prefix + mapName + " 점프맵을 " + args[1] + " 모드에서 제거했습니다!");
                    return true;
                }else if (args[2].equals("등록")) {
                    if (mapList.contains(mapName)) {
                        sender.sendMessage(prefix + "§c해당 점프맵은 " + args[1] + " 모드에 이미 등록되었습니다!");
                        return true;
                    }
                    mapList.add(mapName);
                    maplistdata.set(args[1], mapList);
                    maplistdata.saveConfig();
                    sender.sendMessage(prefix + mapName + " 점프맵을 " + args[1] + " 모드에 등록했습니다!");
                    return true;
                }
            }
            configuataion.saveConfig();
            TextComponent message1 = new TextComponent(prefix + "모든 설정은 ");
            TextComponent hovermessage = new TextComponent("§e/점프맵관리 리로드 ");
            TextComponent message2 = new TextComponent("§f해야 적용됩니다!");
            hovermessage.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("클릭 시 명령어가 실행됩니다").create()));
            hovermessage.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/점프맵관리 리로드"));
            sender.sendMessage(message1, hovermessage, message2);
            return true;
        }
        return true;
    }

    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, org.bukkit.command.@NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (command.getName().equals("점프맵")) {
            List<String> completions = new ArrayList<>();
            List<String> elements;
            if (args.length == 1) {
                elements = Arrays.asList("메뉴", "캐주얼", "하드", "프리", "나가기", "바꾸기", "리셋", "도움말");
                completions.addAll(elements);
            }
            return completions;
        } else if (command.getName().equals("점프맵관리")) {
            List<String> completions = new ArrayList<>();
            List<String> elements;
            if (args.length == 1) {
                elements = Arrays.asList("로비설정", "메뉴블록", "보상설정", "특별보상설정", "열기", "gui", "등록", "제거", "모드등록", "리로드", "월드설정");
                completions.addAll(elements);
                return completions;
            } else if (args.length == 2) {
                if (args[0].isEmpty()) {
                    return null;
                }
                Config maplistdata = new Config(new File(dataFolder, "maplist.yml"));
                if (args[0].equals("gui")) {
                    elements = Arrays.asList("mod.Casual", "mod.Hard", "mod.Free", "mod.Challange", "mod.MapDev", "gui.FreeFilter.All", "gui.FreeFilter.Casual", "gui.FreeFilter.Hard", "gui.FreeTop", "gui.FreeBottom", "gui.FreePageup", "gui.FreePagedown");
                    completions.addAll(elements);
                    return completions;
                } else if (args[0].equals("제거")) {
                    return getStrings(completions, maplistdata);
                } else if (args[0].equals("모드등록")) {
                    elements = Arrays.asList("Casual", "Hard");
                    completions.addAll(elements);
                    return completions;
                } else if (args[0].equals("등록")) {
                    elements = Arrays.asList("1", "2", "3", "4", "5", "6", "7", "8", "9", "10");
                    completions.addAll(elements);
                    return completions;
                } else if (args[0].equals("열기")) {
                    elements = new ArrayList<>(invs.keySet());
                    completions.addAll(elements);
                    return completions;
                } else if (args[0].equals("월드설정")) {
                    elements = new ArrayList<>();
                    for (World world : Bukkit.getWorlds()) {
                        elements.add(world.getName());
                    }
                    completions.addAll(elements);
                    return completions;
                }else{
                    return null;
                }
            } else if (args.length == 3) {
                if (args[1].isEmpty()) {
                    return null;
                } else if (args[0].equals("모드등록")) {
                    elements = Arrays.asList("등록", "제거");
                    completions.addAll(elements);
                    return completions;
                } else {
                    return null;
                }
            } else if (args.length == 4) {
                if (args[1].isEmpty()) {
                    return null;
                } else if (args[0].equals("모드등록")) {
                    Config maplistdata = new Config(new File(dataFolder, "maplist.yml"));
                    if (args[2].equals("등록")) {
                        return getStrings(completions, maplistdata);
                    } else if (args[2].equals("제거")) {
                        if (args[1].equals("Casual") || args[1].equals("Hard")) {
                            elements = maplistdata.getStringList(args[1]);
                            return getStrings(completions, elements);
                        }
                    }
                }
            }
        }
        return null;
    }

    @NotNull
    private List<String> getStrings(List<String> completions, List<String> elements) {
        String modified;
        List<String> repElement = new ArrayList<>();
        for (String original : elements) {
            modified = original.replace(" ", "_");
            repElement.add(modified);
        }
        completions.addAll(repElement);
        return completions;
    }

    @NotNull
    private List<String> getStrings(List<String> completions, Config maplistdata) {
        List<String> elements;
        elements = maplistdata.getStringList("All");
        return getStrings(completions, elements);
    }
}