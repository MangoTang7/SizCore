package vip.mango2.mangocore.Manager;

import vip.mango2.mangocore.Entity.DataBaseConfig;
import vip.mango2.mangocore.Entity.RedisConfig;

public interface IGlobalConfigManager {

    DataBaseConfig getDataBaseConfig();
    RedisConfig getRedisConfig();
}
