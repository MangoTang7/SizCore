package vip.mango2.mangocore.Manager;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import vip.mango2.mangocore.Gui.MangoGui;
import vip.mango2.mangocore.Gui.MangoGuiImpl;
import vip.mango2.mangocore.MangoCore;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MangoGuiManager implements Listener {

    private static final Map<UUID, MangoGui> playerGuis = new HashMap<>();



    static  {
        // 注册事件监听器
        Bukkit.getServer().getPluginManager().registerEvents(new MangoGuiManager(), MangoCore.getInstance());
    }

    private MangoGuiManager() {

    }

    public static MangoGui createGuiForPlayer(Player player, String title, int size, boolean enablePagination) {
        MangoGui gui = new MangoGuiImpl(title, size, enablePagination);
        playerGuis.put(player.getUniqueId(), gui);
        return gui;
    }

    public static MangoGui getGuiForPlayer(Player player) {
        return playerGuis.get(player.getUniqueId());
    }

    public static void removeGuiForPlayer(Player player) {
        playerGuis.remove(player.getUniqueId());
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        MangoGui gui = getGuiForPlayer(player);
        if (gui != null) {
            if (event.getInventory().equals(gui.getInventory())) {
                gui.handleClick(event);
                event.setCancelled(true);
            }
            if(event.getView().getTopInventory().equals(gui.getInventory())
                    && event.getClickedInventory() != null
                    && event.getClickedInventory().equals(player.getInventory())) {
                gui.handleBackpackClick(event);
                event.setCancelled(true);
            }
        }

    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        MangoGui gui = getGuiForPlayer(player);
        if (gui != null && event.getInventory().equals(gui.getInventory())) {
            gui.handleClose(event);
            removeGuiForPlayer(player);  // 可选：关闭后移除 GUI 实例
        }
    }
}
