package vip.mango2.mangocore.Utils;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * 玩家工具类
 * @Author Tang7
 * @Date 2023/11/13
 */
public class PlayerUtils {

    // 存储无法移动的玩家
    private static final Set<UUID> frozenPlayers = new HashSet<>();

    /**
     * 初始化玩家工具类并注册监听
     * @param plugin 插件
     */
    public static void init(JavaPlugin plugin) {
        Bukkit.getPluginManager().registerEvents(new PlayerMoveListener(), plugin);
    }

    /**
     * 设置玩家为无敌状态，并且无法移动
     * @param player 玩家
     */
    public static void freezePlayer(Player player) {
        // 设置玩家为无敌
        player.setInvulnerable(true);

        // 添加玩家到无法移动的玩家列表
        frozenPlayers.add(player.getUniqueId());
    }

    /**
     * 设置玩家为无敌状态，并且无法移动
     * @param player 玩家
     */
    public static void unfreezePlayer(Player player) {
        // 设置玩家为无敌
        player.setInvulnerable(false);
        // 添加玩家到无法移动的玩家列表
        frozenPlayers.remove(player.getUniqueId());
    }

    /**
     * 清空所有已冻结玩家的状态
     */
    public static void clearFrozenPlayers() {
        frozenPlayers.stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .forEach(PlayerUtils::unfreezePlayer);
        frozenPlayers.clear();
    }

    /**
     * 监听玩家移动和退出
     */
    private static class PlayerMoveListener implements Listener {

        @EventHandler
        public void onPlayerMove(PlayerMoveEvent event) {
            Player player = event.getPlayer();
            if (frozenPlayers.contains(player.getUniqueId())) {
                Location from = event.getFrom();
                Location to = event.getTo();

                double deltaX = to.getX() - from.getX();
                double deltaY = to.getY() - from.getY();
                double deltaZ = to.getZ() - from.getZ();

                // 如果玩家在旁观模式，禁止任何位置变化
                if (player.getGameMode() == GameMode.SPECTATOR && (deltaX != 0 || deltaY != 0 || deltaZ != 0)) {
                    event.setCancelled(true);
                    return;
                }

                // 仅在 XYZ 位置变化时取消事件，且 Y 轴变化不能大于 0.5
                if (deltaX != 0 || deltaZ != 0 || Math.abs(deltaY) > 0.5) {
                    event.setCancelled(true);
                }
            }
        }

        @EventHandler
        public void onPlayerQuit(PlayerQuitEvent event) {
            unfreezePlayer(event.getPlayer());
        }
    }
}
