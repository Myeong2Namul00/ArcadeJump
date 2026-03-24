package com.myeongyevillain.arcadejump.Gui;

import com.myeongyevillain.arcadejump.Arcadejump;
import com.myeongyevillain.arcadejump.utils.Config;
import com.myeongyevillain.arcadejump.utils.ItemBuilder;
import com.myeongyevillain.arcadejump.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.util.*;

import static com.myeongyevillain.arcadejump.utils.Utils.getJumpDiff;

public class Gui {

    private final Arcadejump plugin;

    public static File dataFolder;
    public static Map<String, Inventory> invs = new HashMap<>();

    public Gui(Arcadejump plugin) {
        this.plugin = plugin;
        dataFolder = plugin.getDataFolder();
    }

    public void saveJumpGui(){
        Config guiitem = new Config(new File(this.plugin.getDataFolder(), "guiitem.yml"));
        Config mapdata = new Config(new File(this.plugin.getDataFolder(), "mapdata.yml"));
        Config maplistdata = new Config(new File(dataFolder, "maplist.yml"));
        guiitem.saveConfig();
        mapdata.saveConfig();
        maplistdata.saveConfig();
    }

    public void reloadGui(){
        Bukkit.getConsoleSender().sendMessage("점프맵 gui 리로드 중");
        reloadJumpGui("Casual");
        reloadJumpGui("Hard");
        reloadJumpGui("All");
        reloadModGui();
        Bukkit.getConsoleSender().sendMessage("점프맵 gui 리로드 완료");
    }

    private void reloadJumpGui(String s){

        Config guiitem = new Config(new File(dataFolder, "guiitem.yml"));
        Config mapdata = new Config(new File(dataFolder, "mapdata.yml"));
        Config maplistdata = new Config(new File(dataFolder, "maplist.yml"));

        ItemStack i1 = guiitem.getItemStack("gui.FreeFilter." + s, new ItemStack(Material.STONE));
        ItemStack i2 = guiitem.getItemStack("gui.FreeTop", new ItemStack(Material.STONE));
        ItemStack i3 = guiitem.getItemStack("gui.FreeBottom", new ItemStack(Material.STONE));
        ItemStack i4 = guiitem.getItemStack("gui.FreePageUp", new ItemStack(Material.STONE));
        ItemStack i5 = guiitem.getItemStack("gui.FreePageDown", new ItemStack(Material.STONE));

        List<String> mapList;
        switch (s){
            case "Casual":
                mapList = maplistdata.getStringList("Casual");
                break;
            case "Hard":
                mapList = maplistdata.getStringList("Hard");
                break;
            default:
                mapList = maplistdata.getStringList("All");
                break;
        }

        int page = 1;
        int num = 9;

        ItemStack icon;
        int diff;
        String disDiff;
        String prod;

        Inventory inv;
        String invName;

        inv = Bukkit.createInventory(null, 54, "§8§l[점프맵] 맵 선택 §7" + page + "/" + s);

        for (String element : mapList) {
            if (num >= 45){
                invName = "inv" + s + page;
                invs.put(invName, inv);
                page++;
                num = 9;
                inv = Bukkit.createInventory(null, 54, "§8§l[점프맵] 맵 선택 §7" + page + "/" + s);
            }
            icon = mapdata.getItemStack("Map." + element + ".Icon");
            diff = mapdata.getInteger("Map." + element + ".Difficulty");
            prod = mapdata.getString("Map." + element + ".Producer");

            disDiff = getJumpDiff(diff);

            ItemStack iconItem = new ItemBuilder(icon)
                    .withLore(Arrays.asList(
                            "",
                            "§f§l > §7난이도 : §f" + disDiff + "§7 [§f " + diff + "§7 ]",
                            "§f§l > §7제작자 : §f" + prod,
                            " §e클릭§f시 점프맵에 §a입장§f합니다   ",
                            "")
                    ).withName("§e《§f" + element + "§e》").build();

            inv.setItem(num, iconItem);
            num++;
        }

        invName = "inv" + s + page;
        invs.put(invName, inv);

        ItemStack glassPane = new ItemBuilder(Material.LIME_STAINED_GLASS_PANE).withName(" ").build();

        String mod = Utils.getJumpMod(s);
        for (;page >= 1; page--){
            inv = invs.get("inv" + s + page);
            for(int i = 0; i < 9; i++){
                inv.setItem(i, glassPane);
            }
            for(int i = 45; i < 54; i++){
                inv.setItem(i, glassPane);
            }

            inv.setItem(0,
                    new ItemBuilder(i1)
                    .withLore(Arrays.asList(
                            "",
                            "§f 검색 범위 :" + mod,
                            "§e 클릭§f시 검색 범위를 §a변경§f합니다   ",
                            ""
                    )).withName("§7[ §f필터 §7]").build());

            inv.setItem(4,
                    new ItemBuilder(i2)
                    .withLore(Arrays.asList(
                            "",
                            "§f§l > §f하고 싶은 맵을 골라 §e플레이§f하세요",
                            "§f§l > §f점프맵 아이콘 §e클릭§f시 점프맵에 §a입장§f합니다   ",
                            ""
                    )).withName("§a《§f맵 선택하기§a》").build());

            inv.setItem(49,
                    new ItemBuilder(i3)
                    .withLore(Arrays.asList(
                            "§f§l > §a현재 페이지 §f: §e"+ page +" §f§l<",
                            "",
                            "",
                            " §e클릭§f시 §b모드 선택§f으로 돌아갑니다   ",
                            ""
                    )).withName(" ").build());

            inv.setItem(50,
                    new ItemBuilder(i4)
                    .withLore(Arrays.asList(
                            "§f§l > §e다음 페이지 보기 §f§l<",
                            ""
                    )).withName(" ").build());
            inv.setItem(48,
                    new ItemBuilder(i5)
                    .withLore(Arrays.asList(
                            "§f§l > §e이전 페이지 보기 §f§l<",
                            ""
                    )).withName(" ").build());
            invName = "inv" + s + page;
            invs.put(invName, inv);
        }
    }

    private void reloadModGui(){

        Inventory inv;

        Config guiitem = new Config(new File(dataFolder, "guiitem.yml"));

        ItemStack i1 = guiitem.getItemStack("mod.Casual", new ItemStack(Material.STONE));
        ItemStack i2 = guiitem.getItemStack("mod.Hard", new ItemStack(Material.STONE));
        ItemStack i3 = guiitem.getItemStack("mod.Free", new ItemStack(Material.STONE));
        ItemStack i4 = guiitem.getItemStack("mod.Challange", new ItemStack(Material.STONE));
        ItemStack i5 = guiitem.getItemStack("mod.MapDev", new ItemStack(Material.STONE));

        inv = Bukkit.createInventory(null, 27, "§8§l[점프맵] 모드 선택");

        ItemStack limeglassPane = new ItemBuilder(Material.LIME_STAINED_GLASS_PANE).withName(" ").build();
        ItemStack whiteglassPane = new ItemBuilder(Material.WHITE_STAINED_GLASS_PANE).withName(" ").build();

        for(int i = 0; i < 27; i++){
            inv.setItem(i, limeglassPane);
        }
        for(int i = 9; i < 18; i++){
            inv.setItem(i, whiteglassPane);
        }

        inv.setItem(10,
                new ItemBuilder(i1)`
                        .withLore(List.of(
                                "§f",
                                "§f§l > §d§n랜덤§f으로 나오는 스테이지를 §e클리어§f하세요!   ",
                                "",
                                "§f§l > §e클릭§f시 점프맵에 §a입장§f합니다",
                                "",
                                "§a§o 초보자§7§o도 가볍게 즐길 수 있는 모드",
                                "§7 스테이지 클리어 시 보상 지급",
                                "§7 연속 클리어 시 콤보 보상 지급",
                                "§7 스테이지 바꾸기 가능",
                                ""
                        )).withName("§a《§f캐주얼§a》").build());
        inv.setItem(12,
                new ItemBuilder(i2)
                        .withLore(List.of(
                                "§f",
                                "§f§l > §d§n랜덤§f으로 나오는 스테이지를 §e클리어§f하세요!   ",
                                "",
                                "§f§l > §e클릭§f시 점프맵에 §a입장§f합니다",
                                "",
                                "§e§o 중, 고수§7§o들에게 추천하는 모드",
                                "§7 스테이지 클리어 시 보상 지급",
                                "§7 연속 클리어 시 콤보 보상 지급",
                                "§7 스테이지 바꾸기 가능",
                                ""
                        )).withName("§e《§f하드§e》").build());
        inv.setItem(14,
                new ItemBuilder(i3)
                        .withLore(List.of(
                                "§f",
                                "§f§l > §f원하는 스테이지를 §b§n선택§f해 §e플레이§f하세요!   ",
                                "",
                                "§f§l > §e클릭§f시 점프맵을 §a선택§f합니다",
                                "",
                                "§7§o 마음에 드는 스테이지를 §e§o골라서§7§o 즐겨보세요",
                                "§7 스테이지 클리어 시 보상 지급",
                                "§7 스테이지 바꾸기 가능",
                                ""
                        )).withName("§b《§f프리§b》").build());
        inv.setItem(16,
                new ItemBuilder(i4)
                        .withLore(List.of(
                                "§f 충분한 맵이 모이지 않아",
                                "§f 아직 §e준비 중§f입니다   "
                        )).withName("§c§l§o§n현재 비활성화됨").build());
        invs.put("invMod", inv);
    }
}
