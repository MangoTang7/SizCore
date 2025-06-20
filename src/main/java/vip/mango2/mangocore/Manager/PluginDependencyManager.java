package vip.mango2.mangocore.Manager;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import vip.mango2.mangocore.Utils.MessageUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 插件软依赖管理类
 */
public class PluginDependencyManager {

    private static final PluginDependencyManager INSTANCE = new PluginDependencyManager();

    private static final ConcurrentHashMap<String, Boolean> dependenciesCache = new ConcurrentHashMap<>();

    private PluginDependencyManager() {}

    public static void addDependencies(String... dependencies) {
        for (String dependency : dependencies) {
            if (dependenciesCache.containsKey(dependency) && dependenciesCache.get(dependency)) {
                MessageUtils.consoleMessage("&8| &f" + dependency + " &a[已加载]");
                continue;
            }
            boolean isLoaded = checkPluginLoaded(dependency);
            if (isLoaded) {
                dependenciesCache.put(dependency, true);
                MessageUtils.consoleMessage("&8| &f" + dependency + " &a[已加载]");
            } else {
                MessageUtils.consoleMessage("&8| &f" + dependency + " &c[未加载]");
            }
        }
    }

    public static boolean checkPluginLoaded(String pluginName) {
        Plugin plugin = Bukkit.getPluginManager().getPlugin(pluginName);
        return plugin != null && plugin.isEnabled();
    }

    public static boolean isSoftDependencyLoaded(String pluginName) {
        return dependenciesCache.getOrDefault(pluginName, false);
    }

    public static Map<String, Boolean> getDependenciesCache() {
        return dependenciesCache;
    }
}
