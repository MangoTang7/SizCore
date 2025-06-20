package vip.mango2.mangocore.Utils;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class ItemUtils {

    /**
     * 是否等于指定的物品名称
     * @param item 物品
     * @param name 名称
     * @return 结果
     */
    public static boolean hasDisplayName(ItemStack item, String name) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) {
            return false;
        }
        return meta.getDisplayName().equalsIgnoreCase(name);
    }

    /**
     * 获取物品名称
     * @param item 物品
     * @param name 名称
     * @return 结果
     */
    public static String getDisplayName(ItemStack item, String name) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) {
            return null;
        }
        return meta.getDisplayName();
    }

    /**
     * 设置物品名称
     * @param item 物品
     * @param displayName 物品名称
     */
    public static void setDisplayName(ItemStack item, String displayName) {
        if (item == null || !item.hasItemMeta()) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', displayName));
        item.setItemMeta(meta);
    }

    /**
     * 存在指定Lore
     * @param item 物品
     * @param loreLine 描述行
     * @return 结果
     */
    public static boolean hasLore(ItemStack item, String loreLine) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasLore()) {
            return false;
        }
        List<String> lore = meta.getLore();
        if (lore == null) {
            return false;
        }
        return lore.contains(loreLine);
    }

    public static boolean containsLore(ItemStack item, String loreLine) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasLore()) {
            return false;
        }
        List<String> lore = meta.getLore();
        for (String line : lore) {
            if (line.contains(loreLine)) {
                return true;
            }
        }
        return false;
    }

}
