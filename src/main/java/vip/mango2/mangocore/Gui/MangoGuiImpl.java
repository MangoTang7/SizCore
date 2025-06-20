package vip.mango2.mangocore.Gui;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Consumer;

import java.util.HashMap;
import java.util.Map;

public class MangoGuiImpl implements MangoGui{


    private final String title;
    private final int size;
    private final Inventory inventory;
    private final Map<Integer, MangoGuiOption> options = new HashMap<>();
    private final Map<Integer, MangoGuiOption> toolOptions = new HashMap<>();
    private Consumer<Player> closeAction;
    private final Map<ClickType, Consumer<BackpackClickInfo>> backpackActions = new HashMap<>();

    private int currentPage = 0;
    private final int itemsPerPage;
    //private int itemPerPage;
    private boolean enablePagination = false; // 是否开启分页

    public MangoGuiImpl(String title, int perPage, boolean enablePagination) {
        this.enablePagination = enablePagination;
        this.title = ChatColor.translateAlternateColorCodes('&', title);
        int minPerPage = Math.min(perPage, 45);
        this.size = adjustSize(minPerPage);
        this.itemsPerPage = minPerPage;
        this.inventory = Bukkit.createInventory(null, this.size, this.title);
    }

    private int adjustSize(int desiredItemCount) {
        int rowForItems = (int) Math.ceil(desiredItemCount / 9.0);
        int itemSlots = rowForItems * 9;
        if (enablePagination) {
            // 增加一行翻页按钮
            return itemSlots + 9;

        }
        return Math.min(itemSlots, 54);
    }

    @Override
    public MangoGui setOption(int slot, MangoGuiOption option) {
        this.options.put(slot, option);
        //this.inventory.setItem(slot, option.getItemStack());
        return this;
    }

    @Override
    public MangoGui setOption(int[] slots, MangoGuiOption option) {
        for (int slot : slots) {
            options.put(slot, option);
            //inventory.setItem(slot, option.getItemStack());
        }
        return this;
    }

    @Override
    public MangoGui removeOption(int slot) {
        options.remove(slot);
        return this;
    }

    @Override
    public MangoGui removeOptions(int[] slots) {
        for (int slot : slots) {
            options.remove(slot);
        }
        return this;
    }

    @Override
    public MangoGui clearOptions() {
        options.clear();
        toolOptions.clear();
        inventory.clear();
        return this;
    }

    @Override
    public void open(Player player) {
        if (enablePagination) {
            updateInventory(player);
        } else {
            updateSinglePage();
        }
        player.openInventory(this.inventory);
    }

    @Override
    public void close(Player player) {
        player.closeInventory();
    }

    public void updateSinglePage() {
        inventory.clear();
        if (!options.isEmpty()) {
            options.forEach((key, value) -> {
                if (key < size) {
                    inventory.setItem(key, value.getItemStack());
                }
            });
        }
    }

    @Override
    public void updateInventoryAndClear(Player player) {
        inventory.clear();
        toolOptions.clear();

        int startSlot = currentPage * itemsPerPage;
        int endSlot = startSlot + itemsPerPage;
        for (int i = startSlot; i < endSlot; i++) {
            if (options.containsKey(i)) {
                inventory.setItem(i - startSlot, options.get(i).getItemStack());
            }
        }
        addNavigationButtons();
        player.updateInventory();
    }

    @Override
    public void updateInventory(Player player) {
        int startSlot = currentPage * itemsPerPage;
        int endSlot = startSlot + itemsPerPage;
        for (int i = startSlot; i < endSlot; i++) {
            if (options.containsKey(i)) {
                inventory.setItem(i - startSlot, options.get(i).getItemStack());
            }
        }
        addNavigationButtons();
        player.updateInventory();
    }

    private void addNavigationButtons() {
        if (currentPage > 0) {
            MangoGuiOption previousPageOption = new MangoGuiOption(Material.ARROW)
                    .setDisplayName("上一页")
                    .addAction(ClickType.LEFT, this::previousPage);
            toolOptions.put(size - 9, previousPageOption);
            inventory.setItem(size - 9, previousPageOption.getItemStack());
        }

        if (hasNextPage()) {
            MangoGuiOption nextPageOption = new MangoGuiOption(Material.ARROW)
                    .setDisplayName("下一页")
                    .addAction(ClickType.LEFT, this::nextPage);
            toolOptions.put(size - 1, nextPageOption);
            inventory.setItem(size - 1, nextPageOption.getItemStack());  // 右边的翻页按钮
        }
    }

    private boolean hasNextPage() {
        int endSlot = (currentPage + 1) * itemsPerPage;
        return options.keySet().stream()
                .anyMatch(slot -> slot >= endSlot);
    }

    /**
     * 翻到下一页
     * @param player 玩家
     */
    private void nextPage(Player player) {
        currentPage++;
        updateInventoryAndClear(player);
    }

    /**
     * 翻到上一页
     * @param player 玩家
     */
    private void previousPage(Player player) {
        if (currentPage > 0) {
            currentPage--;
            updateInventoryAndClear(player);
        }
    }

    @Override
    public MangoGui setCloseGuiAction(Consumer<Player> action) {
        this.closeAction = action;
        return this;
    }

    @Override
    public Inventory getInventory() {
        return this.inventory;
    }

    @Override
    public void handleClick(InventoryClickEvent event) {

        if (event.getClickedInventory() == null
                || !event.getClickedInventory().equals(inventory)) {
            return;
        }

        int clickedSlot  = event.getSlot();
        if (toolOptions.containsKey(clickedSlot)) {
            MangoGuiOption toolButton = toolOptions.get(clickedSlot);
            toolButton.executeAction(event.getClick(), (Player) event.getWhoClicked());
        } else {

            // 如果启用了分页
            int optionKey = clickedSlot;
            if (enablePagination) {
                if (clickedSlot < itemsPerPage) {
                    optionKey = clickedSlot + currentPage * itemsPerPage;
                } else {
                    return;
                }
            }
            MangoGuiOption option = options.get(optionKey);
            if (option != null) {
                option.executeAction(event.getClick(), (Player) event.getWhoClicked());
            }
        }
        event.setCancelled(true);
    }

    @Override
    public void handleClose(InventoryCloseEvent event) {
        if (closeAction != null) {
            closeAction.accept((Player) event.getPlayer());
        }
    }

    @Override
    public void handleBackpackClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        ItemStack item = event.getCurrentItem();
        ClickType clickType = event.getClick();

        if (item != null && item.getType() != Material.AIR) {
            BackpackClickInfo info = new BackpackClickInfo(player, item, event.getSlot(), clickType);

            // 如果有对应点击类型的处理函数
            if (backpackActions.containsKey(clickType)) {
                backpackActions.get(clickType).accept(info);
                // 根据处理函数的决定来设置事件是否取消
                event.setCancelled(info.isCancelled());
            } else {
                // 默认取消事件
                event.setCancelled(true);
            }
        }
    }

    @Override
    public MangoGui addBackpackAction(ClickType clickType, Consumer<BackpackClickInfo> action) {
        backpackActions.put(clickType, action);
        return this;
    }
}
