package vip.mango2.mangocore.Gui;

import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * GUI选项
 * @author Tang7
 */
public class MangoGuiOption {
    @Getter
    private final ItemStack itemStack;
    private final Map<ClickType, List<Consumer<Player>>> actions = new HashMap<>();

    public MangoGuiOption(Material material) {
        this.itemStack = new ItemStack(material);
    }

    public MangoGuiOption(ItemStack itemStack) {
        this.itemStack = itemStack;
    }

    /**
     * 设置物品显示名
     * @param name 名称
     * @return MangoGuiOption
     */
    public MangoGuiOption setDisplayName(String name) {
        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
            itemStack.setItemMeta(meta);
        }
        return this;
    }

    public MangoGuiOption setAmount(int amount) {
        itemStack.setAmount(amount);
        return this;
    }

    public MangoGuiOption addLore(String lore) {
        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            List<String> processedLore = meta.hasLore() ? meta.getLore() : new ArrayList<>();
            processedLore.add(ChatColor.translateAlternateColorCodes('&', lore));
            meta.setLore(processedLore);
            itemStack.setItemMeta(meta);
        }
        return this;
    }

    public MangoGuiOption addLore(List<String> lore) {
        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            List<String> processedLore = meta.hasLore() ? meta.getLore() : new ArrayList<>();
            processedLore.addAll(lore.stream()
                    .filter(Objects::nonNull)
                    .map(str -> ChatColor.translateAlternateColorCodes('&', str))
                    .collect(Collectors.toList()));
            meta.setLore(processedLore);
            itemStack.setItemMeta(meta);
        }
        return this;
    }

    /**
     * 设置物品Lore描述
     * @param lore 描述
     * @return MangoGuiOption
     */
    public MangoGuiOption setLore(List<String> lore) {
        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            List<String> processedLore  = lore.stream()
                    .filter(Objects::nonNull)
                    .map(str -> ChatColor.translateAlternateColorCodes('&', str))
                    .collect(Collectors.toList());
            meta.setLore(processedLore);
            itemStack.setItemMeta(meta);
        }
        return this;
    }

    public MangoGuiOption setDurability(short durability) {
        itemStack.setDurability(durability);
        return this;
    }

    /**
     * 给物品添加附魔
     * @param enchantment 附魔
     * @param level 等级
     * @return MangoGuiOption
     */
    public MangoGuiOption addEnchantment(Enchantment enchantment, int level) {
        itemStack.addEnchantment(enchantment, level);
        return this;
    }

    /**
     * 隐藏附魔
     * @return MangoGuiOption
     */
    public MangoGuiOption hideEnchants() {
        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            itemStack.setItemMeta(meta);
        }
        return this;
    }


    /**
     * 设置玩家头颅
     * @param playerName 玩家名
     * @return MangoGuiOption
     */
    public MangoGuiOption setPlayerHead(String playerName) {
        if (itemStack.getType() == Material.SKULL_ITEM && itemStack.getDurability() == (short) 3) {
            SkullMeta skullMeta = (SkullMeta) itemStack.getItemMeta();
            if (skullMeta != null) {
                skullMeta.setOwner(playerName); // 设置头颅的所有者
                itemStack.setItemMeta(skullMeta);
            }
        } else {
            // 如果不是头颅类型，自动将物品类型设置为玩家头颅
            itemStack.setType(Material.SKULL_ITEM);
            itemStack.setDurability((short) 3); // 设置为玩家头颅
            SkullMeta skullMeta = (SkullMeta) itemStack.getItemMeta();
            if (skullMeta != null) {
                skullMeta.setOwner(playerName); // 设置头颅的所有者
                itemStack.setItemMeta(skullMeta);
            }
        }
        return this;
    }

    /**
     * 设置点击事件
     * @param clickType 点击类型
     * @param consumer 点击事件
     * @return MangoGuiOption
     */
    public MangoGuiOption addAction(ClickType clickType, Consumer<Player> consumer) {
        this.actions.computeIfAbsent(clickType, k -> new ArrayList<>()).add(consumer);
        return this;
    }

    /**
     * 执行点击事件
     * @param clickType 点击类型
     * @param player 玩家
     */
    public void executeAction(ClickType clickType, Player player) {
        if (actions.containsKey(clickType)) {
            actions.get(clickType).forEach(consumer -> consumer.accept(player));
        }
    }

}
