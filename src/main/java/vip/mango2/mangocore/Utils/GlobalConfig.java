package vip.mango2.mangocore.Utils;

import vip.mango2.mangocore.Entity.DataBaseConfig;
import vip.mango2.mangocore.Entity.RedisConfig;
import vip.mango2.mangocore.Manager.IGlobalConfigManager;

public class GlobalConfig {

    private static IGlobalConfigManager configManager;

    /**
     * 初始化方法
     * @param manager 管理类
     */
    public static void init(IGlobalConfigManager manager) {
        if (manager != null) {
            configManager = manager;
        }
    }

    /**
     * 获取数据库配置
     * @return 数据库配置
     */
    public static DataBaseConfig getDataBaseConfig() {
        if (configManager != null) {
            return configManager.getDataBaseConfig();
        }
        return null;
    }

    /**
     * 获取全局Redis配置
     * @return Redis配置
     */
    public static RedisConfig getRedisConfig() {
        if (configManager != null) {
            return configManager.getRedisConfig();
        }
        return null;
    }


}
