package vip.mango2.mangocore;

import lombok.Getter;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import vip.mango2.mangocore.Annotation.impl.Command.CommandRegister;
import vip.mango2.mangocore.Command.BaseCommand;
import vip.mango2.mangocore.Manager.*;
import vip.mango2.mangocore.Manager.Impl.GlobalConfigManager;
import vip.mango2.mangocore.Utils.BungeeUtils;
import vip.mango2.mangocore.Utils.GlobalConfig;
import vip.mango2.mangocore.Utils.MessageUtils;
import vip.mango2.mangocore.Utils.PlayerUtils;

public final class MangoCore extends JavaPlugin {

    @Getter
    private static MangoCore instance;

    private static String PREFIX = "&dMango &f| &dCore ";

    private MangoWorkspace workspace;

    @Override
    public void onEnable() {
        instance = this;
        registerCommand(new BaseCommand());

        workspace = MangoWorkspace.getWorkspace(this);
        GlobalConfigManager globalConfigManager = new GlobalConfigManager(workspace);
        GlobalConfig.init(globalConfigManager);

        // 必要初始化工具类
        PlayerUtils.init(this);
        
        // 初始化 BungeeUtils（如果在 Bungee 模式下）
        BungeeUtils.init();
        
        if (PluginDependencyManager.checkPluginLoaded("Vault")) {
            if (EconomyManager.initEconomy()) {
                MessageUtils.consoleMessage("&a[+] &f经济扩展已加载");
            }
        }
        if (PluginDependencyManager.checkPluginLoaded("PlayerPoints")) {
            if (PlayerPointsManager.initPlayerPoints()) {
                MessageUtils.consoleMessage("&a[+] &f点券扩展已加载");
            }
        }
        MessageUtils.consoleMessage(PREFIX + "&7插件加载成功");
    }

    public static void registerCommand(Plugin plugin, Object obj) {
        CommandRegister registrar = new CommandRegister(plugin);
        registrar.registerCommand(obj);
    }

    public static void registerCommand(Object obj) {
        CommandRegister registrar = new CommandRegister(instance);
        registrar.registerCommand(obj);
    }

    @Override
    public void onDisable() {
        // 清理 BungeeUtils 资源
        BungeeUtils.cleanup();
        
        MessageUtils.consoleMessage(PREFIX + "&7plugin disable &a[ SUCCESS ]");
    }
}
