package vip.mango2.mangocore.Gui;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

@Getter
public class BackpackClickInfo {
    private final Player player;
    private final ItemStack itemStack;
    private final int slot;
    private final ClickType clickType;

    @Setter
    private boolean cancelled = true;

    public BackpackClickInfo(Player player, ItemStack itemStack, int slot, ClickType clickType) {
        this.player = player;
        this.itemStack = itemStack;
        this.slot = slot;
        this.clickType = clickType;
    }
}
