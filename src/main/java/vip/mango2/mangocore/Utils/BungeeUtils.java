package vip.mango2.mangocore.Utils;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.bukkit.scheduler.BukkitRunnable;
import vip.mango2.mangocore.MangoCore;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * BungeeCord 工具类
 * 该类的所有方法都必须在 Bungee 模式下才能使用
 */
public class BungeeUtils implements PluginMessageListener {

    private static BungeeUtils instance;
    private static final String BUNGEECORD_CHANNEL = "BungeeCord";
    private static boolean initialized = false;
    
    // 缓存当前服务器名称
    private static String currentServerName = null;
    private static final Object serverNameLock = new Object();
    
    // 存储回调函数
    private static final Map<String, CompletableFuture<List<String>>> serverListCallbacks = new ConcurrentHashMap<>();
    private static final Map<String, CompletableFuture<Integer>> playerCountCallbacks = new ConcurrentHashMap<>();
    private static final Map<String, CompletableFuture<String>> serverNameCallbacks = new ConcurrentHashMap<>();
    
    /**
     * 初始化 BungeeUtils
     */
    public static void init() {
        if (!isBungeeMode()) {
            //MessageUtils.consoleMessage("&c[BungeeUtils] &f服务器不在 Bungee 模式下运行，跳过初始化");
            return;
        }
        
        if (initialized) return;
        
        instance = new BungeeUtils();
        Plugin plugin = MangoCore.getInstance();
        
        // 注册 BungeeCord 消息通道
        Bukkit.getMessenger().registerOutgoingPluginChannel(plugin, BUNGEECORD_CHANNEL);
        Bukkit.getMessenger().registerIncomingPluginChannel(plugin, BUNGEECORD_CHANNEL, instance);
        
        initialized = true;
        MessageUtils.consoleMessage("&a[+] &f跨服扩展已加载");

    }
    
    /**
     * 检查服务器是否在 Bungee 模式下运行
     * @return 是否在 Bungee 模式下
     */
    public static boolean isBungeeMode() {
        try {
            return Bukkit.spigot().getConfig().getBoolean("settings.bungeecord", false);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 确保 Bungee 模式检查
     * @return 是否成功初始化或已在 Bungee 模式下
     */
    private static boolean ensureBungeeMode() {
        if (!isBungeeMode()) {
            return false;
        }
        if (!initialized) {
            init();
        }
        return initialized;
    }
    
    /**
     * 获取缓存的当前服务器名称
     * @return 当前服务器名称，如果未获取到或不在 Bungee 模式下则返回 null
     */
    public static String getCurrentServerName() {
        if (!ensureBungeeMode()) {
            return null;
        }
        synchronized (serverNameLock) {
            return currentServerName;
        }
    }
    
    /**
     * 异步获取当前服务器名称
     * @param player 用于发送消息的玩家
     * @return CompletableFuture<String> 服务器名称，如果不在 Bungee 模式下则返回失败的 Future
     */
    public static CompletableFuture<String> getCurrentServerNameAsync(Player player) {
        if (!ensureBungeeMode()) {
            CompletableFuture<String> future = new CompletableFuture<>();
            future.completeExceptionally(new IllegalStateException("服务器不在 Bungee 模式下运行"));
            return future;
        }
        
        // 先检查缓存
        synchronized (serverNameLock) {
            if (currentServerName != null && !currentServerName.trim().isEmpty()) {
                // 如果有缓存，直接返回已完成的 Future
                MessageUtils.consoleMessage("返回缓存中的服务器名称: " + currentServerName);
                return CompletableFuture.completedFuture(currentServerName);
            }
        }
        
        if (player == null) {
            CompletableFuture<String> future = new CompletableFuture<>();
            future.completeExceptionally(new IllegalArgumentException("玩家不能为空"));
            return future;
        }
        
        CompletableFuture<String> future = new CompletableFuture<>();
        
        ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF("GetServer");
        
        player.sendPluginMessage(MangoCore.getInstance(), BUNGEECORD_CHANNEL, out.toByteArray());
        
        serverNameCallbacks.put("GetServer", future);
        MessageUtils.consoleMessage("返回消息中的服务器名称: " + future);
        return future;
    }
    
    /**
     * 将玩家传送到指定服务器
     * @param player 玩家
     * @param serverName 服务器名称
     * @return 是否成功发送传送请求
     */
    public static boolean sendPlayerToServer(Player player, String serverName) {
        if (!ensureBungeeMode()) {
            return false;
        }
        
        if (player == null || serverName == null || serverName.trim().isEmpty()) {
            return false;
        }
        
        ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF("Connect");
        out.writeUTF(serverName);
        
        player.sendPluginMessage(MangoCore.getInstance(), BUNGEECORD_CHANNEL, out.toByteArray());
        //MessageUtils.consoleMessage("&a[BungeeUtils] &f已将玩家 " + player.getName() + " 传送到服务器 " + serverName);
        return true;
    }
    
    /**
     * 获取网络中所有服务器列表
     * @param player 用于发送消息的玩家
     * @return CompletableFuture<List<String>> 服务器列表，如果不在 Bungee 模式下则返回失败的 Future
     */
    public static CompletableFuture<List<String>> getServerList(Player player) {
        if (!ensureBungeeMode()) {
            CompletableFuture<List<String>> future = new CompletableFuture<>();
            future.completeExceptionally(new IllegalStateException("服务器不在 Bungee 模式下运行"));
            return future;
        }
        
        if (player == null) {
            CompletableFuture<List<String>> future = new CompletableFuture<>();
            future.completeExceptionally(new IllegalArgumentException("玩家不能为空"));
            return future;
        }
        
        CompletableFuture<List<String>> future = new CompletableFuture<>();
        
        ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF("GetServers");
        
        player.sendPluginMessage(MangoCore.getInstance(), BUNGEECORD_CHANNEL, out.toByteArray());
        
        serverListCallbacks.put("GetServers", future);
        
        return future;
    }
    
    /**
     * 获取指定服务器的玩家数量
     * @param player 用于发送消息的玩家
     * @param serverName 服务器名称
     * @return CompletableFuture<Integer> 玩家数量
     */
    public static CompletableFuture<Integer> getPlayerCount(Player player, String serverName) {
        ensureBungeeMode();
        
        if (player == null || serverName == null) {
            throw new IllegalArgumentException("玩家和服务器名称不能为空");
        }
        
        CompletableFuture<Integer> future = new CompletableFuture<>();
        String requestId = UUID.randomUUID().toString();
        playerCountCallbacks.put(requestId, future);
        
        ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF("PlayerCount");
        out.writeUTF(serverName);
        out.writeUTF(requestId);
        
        player.sendPluginMessage(MangoCore.getInstance(), BUNGEECORD_CHANNEL, out.toByteArray());
        
        return future;
    }
    
    /**
     * 向指定服务器发送消息
     * @param player 用于发送消息的玩家
     * @param serverName 目标服务器名称
     * @param subchannel 子频道
     * @param message 消息内容
     */
    public static void sendMessageToServer(Player player, String serverName, String subchannel, String message) {
        ensureBungeeMode();
        
        if (player == null || serverName == null || subchannel == null || message == null) {
            throw new IllegalArgumentException("参数不能为空");
        }
        
        ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF("Forward");
        out.writeUTF(serverName);
        out.writeUTF(subchannel);
        out.writeShort(message.getBytes().length);
        out.write(message.getBytes());
        
        player.sendPluginMessage(MangoCore.getInstance(), BUNGEECORD_CHANNEL, out.toByteArray());
        MessageUtils.consoleMessage("&a[BungeeUtils] &f已向服务器 " + serverName + " 发送消息");
    }
    
    /**
     * 向所有服务器广播消息
     * @param player 用于发送消息的玩家
     * @param subchannel 子频道
     * @param message 消息内容
     */
    public static void broadcastMessage(Player player, String subchannel, String message) {
        sendMessageToServer(player, "ALL", subchannel, message);
    }
    
    /**
     * 踢出玩家并显示原因
     * @param player 用于发送消息的玩家
     * @param targetPlayer 目标玩家名称
     * @param reason 踢出原因
     */
    public static void kickPlayer(Player player, String targetPlayer, String reason) {
        ensureBungeeMode();
        
        if (player == null || targetPlayer == null || reason == null) {
            throw new IllegalArgumentException("参数不能为空");
        }
        
        ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF("KickPlayer");
        out.writeUTF(targetPlayer);
        out.writeUTF(reason);
        
        player.sendPluginMessage(MangoCore.getInstance(), BUNGEECORD_CHANNEL, out.toByteArray());
        MessageUtils.consoleMessage("&a[BungeeUtils] &f已踢出玩家 " + targetPlayer + " 原因: " + reason);
    }
    
    /**
     * 获取玩家所在的服务器
     * @param player 用于发送消息的玩家
     * @param targetPlayer 目标玩家名称
     * @return CompletableFuture<String> 服务器名称
     */
    public static CompletableFuture<String> getPlayerServer(Player player, String targetPlayer) {
        ensureBungeeMode();
        
        if (player == null || targetPlayer == null) {
            throw new IllegalArgumentException("参数不能为空");
        }
        
        CompletableFuture<String> future = new CompletableFuture<>();
        
        ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF("PlayerList");
        out.writeUTF("ALL");
        
        player.sendPluginMessage(MangoCore.getInstance(), BUNGEECORD_CHANNEL, out.toByteArray());
        
        return future;
    }
    
    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        if (!channel.equals(BUNGEECORD_CHANNEL)) return;
        
        try {
            // 详细的数据检查和调试信息
            //MessageUtils.consoleMessage("&e[BungeeUtils] &f收到消息，长度: " + message.length + " 字节");
            
            if (message.length < 2) {
                //MessageUtils.consoleMessage("&c[BungeeUtils] &f收到的消息数据太短，跳过处理");
                return;
            }
            
            ByteArrayDataInput in = ByteStreams.newDataInput(message);
            String subchannel = in.readUTF();
            
            //MessageUtils.consoleMessage("&e[BungeeUtils] &f收到子频道: " + subchannel);
            
            // 计算读取 subchannel 后剩余的字节数
            int subchannelBytes = 2 + subchannel.getBytes("UTF-8").length; // 2字节长度 + UTF-8字节
            int remainingBytes = message.length - subchannelBytes;
            //MessageUtils.consoleMessage("&e[BungeeUtils] &f剩余数据长度: " + remainingBytes + " 字节");
            
            switch (subchannel) {
                case "GetServer":
                    try {
                        if (remainingBytes < 2) {
                            //MessageUtils.consoleMessage("&c[BungeeUtils] &fGetServer 响应数据不足，期望至少2字节，实际: " + remainingBytes);
                            return;
                        }
                        
                        String serverName = in.readUTF();
                        //MessageUtils.consoleMessage("&a[BungeeUtils] &f获取到服务器名称: " + serverName);
                        
                        // 更新缓存
                        synchronized (serverNameLock) {
                            currentServerName = serverName;
                        }
                        
                        CompletableFuture<String> nameFuture = serverNameCallbacks.remove("GetServer");
                        if (nameFuture != null) {
                            nameFuture.complete(serverName);
                        } else {
                            //MessageUtils.consoleMessage("&c[BungeeUtils] &f没有找到对应的 GetServer 回调");
                        }
                    } catch (Exception e) {
                        //MessageUtils.consoleMessage("&c[BungeeUtils] &f处理 GetServer 消息时出错: " + e.getClass().getSimpleName() + " - " + e.getMessage());
                        // 完成 Future 并传递异常
                        CompletableFuture<String> nameFuture = serverNameCallbacks.remove("GetServer");
                        if (nameFuture != null) {
                            nameFuture.completeExceptionally(e);
                        }
                    }
                    break;
                    
                case "GetServers":
                    try {
                        if (remainingBytes < 2) {
                            //MessageUtils.consoleMessage("&c[BungeeUtils] &fGetServers 响应数据不足，期望至少2字节，实际: " + remainingBytes);
                            return;
                        }
                        
                        String serversString = in.readUTF();
                        //MessageUtils.consoleMessage("&a[BungeeUtils] &f获取到服务器列表字符串: " + serversString);
                        
                        String[] serverArray = serversString.split(", ");
                        List<String> servers = Arrays.asList(serverArray);
                        
                        CompletableFuture<List<String>> serverFuture = serverListCallbacks.remove("GetServers");
                        if (serverFuture != null) {
                            serverFuture.complete(servers);
                        } else {
                            //MessageUtils.consoleMessage("&c[BungeeUtils] &f没有找到对应的 GetServers 回调");
                        }
                    } catch (Exception e) {
                        MessageUtils.consoleMessage("&c[BungeeUtils] &f处理 GetServers 消息时出错: " + e.getClass().getSimpleName() + " - " + e.getMessage());
                        // 完成 Future 并传递异常
                        CompletableFuture<List<String>> serverFuture = serverListCallbacks.remove("GetServers");
                        if (serverFuture != null) {
                            serverFuture.completeExceptionally(e);
                        }
                    }
                    break;
                    
                case "PlayerCount":
                    try {
                        if (remainingBytes < 6) { // 至少需要一个字符串(2字节) + 一个int(4字节)
                            //MessageUtils.consoleMessage("&c[BungeeUtils] &fPlayerCount 响应数据不足");
                            return;
                        }
                        
                        String countRequestId = in.readUTF();
                        int playerCount = in.readInt();
                        
                        CompletableFuture<Integer> countFuture = playerCountCallbacks.remove(countRequestId);
                        if (countFuture != null) {
                            countFuture.complete(playerCount);
                        }
                    } catch (Exception e) {
                        //MessageUtils.consoleMessage("&c[BungeeUtils] &f处理 PlayerCount 消息时出错: " + e.getClass().getSimpleName() + " - " + e.getMessage());
                    }
                    break;
                    
                default:
                    // 未知的消息类型，记录但不处理
                    //MessageUtils.consoleMessage("&e[BungeeUtils] &f收到未知的子频道消息: " + subchannel + "，剩余数据: " + remainingBytes + " 字节");
                    break;
            }
        } catch (Exception e) {
            MessageUtils.consoleMessage("&f处理插件消息时发生异常: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            // 打印更详细的错误信息用于调试
            if (message != null) {
                StringBuilder hex = new StringBuilder();
                for (byte b : message) {
                    hex.append(String.format("%02X ", b));
                }
                MessageUtils.consoleMessage("&f消息原始数据 (HEX): " + hex.toString());
            }
        }
    }
    
    /**
     * 清理资源
     */
    public static void cleanup() {
        if (initialized && instance != null) {
            Bukkit.getMessenger().unregisterIncomingPluginChannel(MangoCore.getInstance(), BUNGEECORD_CHANNEL);
            Bukkit.getMessenger().unregisterOutgoingPluginChannel(MangoCore.getInstance(), BUNGEECORD_CHANNEL);
            
            serverListCallbacks.clear();
            playerCountCallbacks.clear();
            serverNameCallbacks.clear();
            
            synchronized (serverNameLock) {
                currentServerName = null;
            }
            
            initialized = false;
            instance = null;
            MessageUtils.consoleMessage("&a[BungeeUtils] &f已清理资源");
        }
    }
} 