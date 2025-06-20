package vip.mango2.mangocore.Manager;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

public class EconomyManager {

    private static Economy economy;

    private EconomyManager() {
        throw new UnsupportedOperationException("工具类不应被实例化！");
    }

    /**
     * 初始化 Vault 经济系统
     * @return 是否成功初始化
     */
    public static boolean initEconomy() {
        if (PluginDependencyManager.checkPluginLoaded("Vault")) {
            RegisteredServiceProvider<Economy> rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
            if (rsp == null) {
                return false;
            }
            economy = rsp.getProvider();
            return economy != null;
        }
        return false;
    }
    /**
     * 检查是否已经初始化
     *
     * @return 是否已初始化 Vault
     */
    public static boolean isEconomyEnabled() {
        return economy != null;
    }

    /**
     * 获取玩家余额
     *
     * @param player 玩家
     * @return 当前余额
     */
    public static double getBalance(Player player) {
        checkEconomyEnable();
        return economy.getBalance(player);
    }

    /**
     * 检查 Economy 是否已经初始化
     */
    private static void checkEconomyEnable() {
        if (!isEconomyEnabled()) {
            throw new IllegalStateException("经济系统未初始化！");
        }
    }

    /**
     * 增加玩家的余额
     *
     * @param player 玩家
     * @param amount 增加的金额
     * @return 增加是否成功
     */
    public static boolean addPlayerBalance(Player player, double amount) {
        checkEconomyEnable();
        if (amount > 0) {
            economy.depositPlayer(player, amount);
            return true;
        }
        return false;
    }

    /**
     * 扣除玩家的余额
     *
     * @param player 玩家
     * @param amount 扣除的金额
     * @return 扣除是否成功
     */
    public static boolean takePlayerBalance(Player player, double amount) {
        checkEconomyEnable();
        if (amount > 0) {
            double currentBalance = economy.getBalance(player);
            if (currentBalance <= amount) {
                // 如果余额不足，直接清零
                economy.withdrawPlayer(player, currentBalance);
                return true;
            }
            // 余额足够，正常扣款
            economy.withdrawPlayer(player, amount);
            return true;
        }
        return false;
    }

    /**
     * 检查玩家是否有足够的余额
     *
     * @param player 玩家
     * @param amount 需要的金额
     * @return 是否有足够余额
     */
    public static boolean hasEnoughBalance(Player player, double amount) {
        checkEconomyEnable();
        return economy.getBalance(player) >= amount;
    }

    /**
     * 获取玩家的账户余额
     * @param player 玩家
     * @return 余额
     */
    public static double getPlayerBalance(Player player) {
        checkEconomyEnable();
        return economy.getBalance(player);
    }
}
