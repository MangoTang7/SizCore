package vip.mango2.mangocore.Manager;

import net.milkbowl.vault.economy.Economy;
import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

public class PlayerPointsManager {
    private static PlayerPointsAPI pointsAPI;

    private PlayerPointsManager() {
        throw new UnsupportedOperationException("工具类不应被实例化！");
    }

    /**
     * 初始化PlayerPointAPI
     * @return 成功初始化
     */
    public static boolean initPlayerPoints() {
        if (PluginDependencyManager.checkPluginLoaded("PlayerPoints")) {
            pointsAPI = PlayerPoints.getInstance().getAPI();
            return pointsAPI != null;
        }
        return false;
    }

    /**
     * 检查 PlayerPoints 是否已初始化
     *
     * @return 是否已初始化
     */
    public static boolean isPlayerPointsEnabled() {
        return pointsAPI != null;
    }

    /**
     * 检查 PlayerPoints 是否已初始化，如果未初始化则抛出异常
     *
     * @throws IllegalStateException 如果 PlayerPoints 未初始化
     */
    private static void checkPlayerPointsEnabled() {
        if (!isPlayerPointsEnabled()) {
            throw new IllegalStateException("PlayerPoints未初始化！");
        }
    }

    /**
     * 获取玩家点券
     *
     * @param player 玩家
     * @return 玩家的积分
     */
    public static int getPlayerPoints(Player player) {
        checkPlayerPointsEnabled();
        return pointsAPI.look(player.getUniqueId());
    }

    /**
     * 给玩家增加点券
     *
     * @param player 玩家
     * @param points 增加点券
     * @return 是否成功
     */
    public static boolean addPlayerPoints(Player player, int points) {
        checkPlayerPointsEnabled();
        if (points > 0) {
            return pointsAPI.give(player.getUniqueId(), points);
        }
        return false;
    }

    /**
     * 扣除玩家的点券
     *
     * @param player 玩家
     * @param points 扣除的点券
     * @return 是否成功
     */
    public static boolean takePlayerPoints(Player player, int points) {
        checkPlayerPointsEnabled();
        if (points > 0) {
            int currentPoints = pointsAPI.look(player.getUniqueId());
            if (currentPoints <= points) {
                // 如果点券不足，直接清零
                return pointsAPI.take(player.getUniqueId(), currentPoints);
            }
            // 点券足够，正常扣除
            return pointsAPI.take(player.getUniqueId(), points);
        }
        return false;
    }

    /**
     * 设置玩家的点券
     *
     * @param player 玩家
     * @param points 设置的点券
     * @return 是否成功
     */
    public static boolean setPlayerPoints(Player player, int points) {
        checkPlayerPointsEnabled();
        if (points >= 0) {
            return pointsAPI.set(player.getUniqueId(), points);
        }
        return false;
    }

    /**
     * 检查玩家是否有足够的点券
     *
     * @param player 玩家
     * @param points 需要的点券
     * @return 是否有足够的点券
     */
    public static boolean hasEnoughPoints(Player player, int points) {
        checkPlayerPointsEnabled();
        return pointsAPI.look(player.getUniqueId()) >= points;
    }
}
