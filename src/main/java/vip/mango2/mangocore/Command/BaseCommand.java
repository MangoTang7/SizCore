package vip.mango2.mangocore.Command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vip.mango2.mangocore.Annotation.MangoCommand;
import vip.mango2.mangocore.Utils.MessageUtils;

public class BaseCommand {


    @MangoCommand(name = "mangocore", alias = {"mgocore","mcore"})
    public boolean baseCommand(CommandSender sender, String[] args) {
        if (args.length == 0) {
            return false;
        }
        if (sender instanceof Player) {
            Player player = (Player) sender;
            switch (args[0]) {
                case "iteminfo":
                    ItemStack itemInMainHand = player.getInventory().getItemInMainHand();
                    if (itemInMainHand == null) {
                        return false;
                    }
                    MessageUtils.senderMessage(sender,"&a物品信息：");
                    MessageUtils.senderMessage(sender, "&8| &7类型: " + itemInMainHand.getType().name());
                    MessageUtils.senderMessage(sender, "&8| &7数量: " + itemInMainHand.getAmount());
                    if (itemInMainHand.hasItemMeta()) {
                        ItemMeta itemMeta = itemInMainHand.getItemMeta();
                        if (itemMeta.hasDisplayName()) {
                            MessageUtils.senderMessage(sender, "&8| &7名称: " + itemInMainHand.getItemMeta().getDisplayName());
                        }

                        if (itemMeta.hasLore()) {
                            MessageUtils.senderMessage(sender, "&8| &7描述: ");
                            for (String lore : itemMeta.getLore()) {
                                MessageUtils.senderMessage(sender, "&8| &7- " + lore);
                            }
                        }
                    }
                    break;
            }
        }
        return false;
    }
}
