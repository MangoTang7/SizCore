package vip.mango2.mangocore.Gui;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Consumer;

public interface MangoGui {

    /**
     * 设置GUI界面内容
     * @param slot 位置
     * @param option GUI选项
     * @return MangoGui
     */
    MangoGui setOption(int slot, MangoGuiOption option);

    /**
     * 设置GUI界面内容
     * @param slot 多个位置
     * @param option GUI选项
     * @return
     */
    MangoGui setOption(int[] slot, MangoGuiOption option);


    void updateInventory(Player player);

    void updateInventoryAndClear(Player player);

    /**
     * 设置GUI界面关闭事件
     * @param action 关闭事件
     * @return MangoGui
     */
    MangoGui setCloseGuiAction(Consumer<Player> action);

    /**
     * 获取GUI界面
     * @return MangoGui
     */
    Inventory getInventory();

    MangoGui removeOption(int slot);

    MangoGui removeOptions(int[] slots);

    MangoGui clearOptions();

    /**
     * 打开界面
     */
    void open(Player player);

    /**
     * 关闭界面
     */
    void close(Player player);

    void handleClick(InventoryClickEvent event);

    void handleClose(InventoryCloseEvent event);

    void handleBackpackClick(InventoryClickEvent event);

    MangoGui addBackpackAction(ClickType clickType, Consumer<BackpackClickInfo> action);
}
