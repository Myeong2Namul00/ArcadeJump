package com.myeongyevillain.arcadejump.utils;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ItemBuilder implements Cloneable {

    private ItemStack itemStack;
    private ItemMeta itemMeta;
    private String textureValue = "";

    public ItemBuilder(ItemStack itemStack) {
        this.itemStack = itemStack;
        this.itemMeta = itemStack.getItemMeta();
    }

    public ItemBuilder(@NotNull Material type) {
        this(type, 0);
    }

    public ItemBuilder(Material type, int damage){
        itemStack = new ItemStack(type, 1, (short) damage);
        itemMeta = itemStack.getItemMeta();
    }

//    public ItemBuilder(String textureValue) {
//        this.itemStack = HeadUtils.getPlayerHead(textureValue);
//        this.itemMeta = itemStack.getItemMeta();
//        this.textureValue = textureValue;
//    }

//    public ItemBuilder asSkullOf(UUID uuid){
//        if(itemStack.getType() == Materials.PLAYER_HEAD.toBukkitType())
//            textureValue = superiorPlayer == null ? HeadUtils.getNullPlayerTexture() :  superiorPlayer.getTextureValue();
//        return this;
//    }
//
//    public ItemBuilder asSkullOf(String textureValue){
//        if(itemStack.getType() == Materials.PLAYER_HEAD.toBukkitType())
//            this.textureValue = textureValue;
//        return this;
//    }

    public ItemBuilder withName(String name){
        if(name != null)
            itemMeta.setDisplayName(StringUtils.translateColors(name));
        return this;
    }

    public ItemBuilder replaceName(String regex, String replace){
        if(itemMeta.hasDisplayName())
            withName(itemMeta.getDisplayName().replace(regex, replace));
        return this;
    }

    public ItemBuilder withLore(List<String> lore){
        if(lore != null)
            itemMeta.setLore(StringUtils.translateColors(lore));
        return this;
    }

    public ItemBuilder appendLore(String lore){
        List<String> currentLore = itemMeta.getLore() == null ? new ArrayList<>() : itemMeta.getLore();
        currentLore.add(lore);
        return withLore(currentLore);
    }

    public ItemBuilder appendLore(List<String> lore){
        List<String> currentLore = itemMeta.getLore() == null ? new ArrayList<>() : itemMeta.getLore();
        currentLore.addAll(lore);
        return withLore(currentLore);
    }

    public ItemBuilder withLore(String... lore){
        return withLore(Arrays.asList(lore));
    }

    public ItemBuilder replaceLore(String regex, String replace){
        if(!itemMeta.hasLore())
            return this;

        List<String> loreList = new ArrayList<>();

        for(String line : itemMeta.getLore()){
            loreList.add(line.replace(regex, replace));
        }

        withLore(loreList);
        return this;
    }

    public ItemBuilder replaceLoreWithLines(String regex, String... lines){
        if(!itemMeta.hasLore())
            return this;

        List<String> loreList = new ArrayList<>();
        List<String> linesToAdd = Arrays.asList(lines);
        boolean isEmpty = linesToAdd.isEmpty() || linesToAdd.stream().allMatch(String::isEmpty);

        for(String line : itemMeta.getLore()){
            if(line.contains(regex)){
                if(!isEmpty)
                    loreList.addAll(linesToAdd);
            }
            else{
                loreList.add(line);
            }
        }

        withLore(loreList);
        return this;
    }

    public ItemBuilder replaceAll(String regex, String replace){
        replaceName(regex, replace);
        replaceLore(regex, replace);
        return this;
    }

    /**
     * set itemStack amount.
     */
    public ItemBuilder amount(int amount) {
        this.itemStack.setAmount(amount);
        return this;
    }

    public ItemBuilder withDurability(int durability){
        itemStack.setDurability((short) durability);
        return this;
    }

    public ItemBuilder withEnchant(Enchantment enchant, int level){
        itemMeta.addEnchant(enchant, level, true);
        return this;
    }

    public ItemBuilder withCustomModel(int customModel){
//        nmsItemBuilder.setCustomModel(itemMeta, customModel);
        return this;
    }

    public ItemBuilder addFlag(ItemFlag flag) {
        this.itemMeta.addItemFlags(flag);
        return this;
    }

    public ItemBuilder setUnbreakable(){
        itemMeta.setUnbreakable(true);
        return this;
    }

    public ItemBuilder unbreakableHide() {
        setUnbreakable();
        addFlag(ItemFlag.HIDE_UNBREAKABLE);
        addFlag(ItemFlag.HIDE_ATTRIBUTES);
        return this;
    }

    public ItemBuilder withPotionEffect(PotionEffect potionEffect){
//        if(itemMeta instanceof PotionMeta)
//            nmsItemBuilder.addPotion((PotionMeta) itemMeta, potionEffect);
        return this;
    }

    public ItemStack build(){
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    public ItemBuilder clone(){
        try {
            ItemBuilder itemBuilder = (ItemBuilder) super.clone();
            itemBuilder.itemStack = itemStack.clone();
            itemBuilder.itemMeta = itemMeta.clone();
            itemBuilder.textureValue = textureValue;
            return itemBuilder;
        }catch(Exception ex){
            throw new NullPointerException(ex.getMessage());
        }
    }
}