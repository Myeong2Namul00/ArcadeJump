package com.myeongyevillain.arcadejump.utils;


public class Utils {

    // 점프 모드별 텍스트 리턴
    public static String getJumpMod(String s){
        String r;
        switch (s){
            case "Casual":
                r = "§a《§f캐주얼§a》";
                break;
            case "Hard":
                r = "§e《§f하드§e》";
                break;
            case "Free":
                r = "§b《§f프리§b》";
                break;
            case "All":
                r = "§b《§f전체§b》";
                break;
            case "Challenge":
                r = "§c《§f챌린지§c》";
                break;
            default:
                r = "§a《§f캐주얼§a》";
                break;
        }
        return r;
    }

    public static String getJumpDiff(int i){
        String r;
        switch (i){
            case 1:
            case 2:
            case 3:
                r = "§a쉬움";
                break;
            case 4:
            case 5:
            case 6:
                r = "§e보통";
                break;
            case 7:
            case 8:
            case 9:
                r = "§6어려움";
                break;
            case 10:
                r = "§c마스터";
                break;
            default:
                r = "§f미정";
                break;
        }
        return r;
    }

    public static boolean isInteger(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
