package vip.mango2.mangocore.Manager.Impl;

import lombok.Getter;
import lombok.With;
import vip.mango2.mangocore.Entity.Configuration.MangoJsonConfig;
import vip.mango2.mangocore.Entity.DataBaseConfig;
import vip.mango2.mangocore.Entity.RedisConfig;
import vip.mango2.mangocore.Manager.IGlobalConfigManager;
import vip.mango2.mangocore.Manager.MangoWorkspace;

public class GlobalConfigManager implements IGlobalConfigManager {

    @Getter
    private DataBaseConfig dataBaseConfig;
    @Getter
    private RedisConfig redisConfig;

    private MangoWorkspace workspace;

    public GlobalConfigManager(MangoWorkspace workspace) {
        this.workspace = workspace;
        initGlobalConfig();
    }

    private void initGlobalConfig() {
        MangoJsonConfig jsonConfig = workspace.loadFile("global.json", MangoJsonConfig.class);
        DataBaseConfig globalMysql = jsonConfig.get("global_mysql", DataBaseConfig.class);
        if (globalMysql == null) {
            globalMysql = new DataBaseConfig();
            globalMysql.setUser("root");
            globalMysql.setPassword("root");
            globalMysql.setConnect("localhost");
            globalMysql.setPort(3306);
            globalMysql.setDataBase("minecraft");
            jsonConfig.set("global_mysql", globalMysql);
            workspace.saveFile("global.json");
        }
        dataBaseConfig = globalMysql;

        RedisConfig globalRedis = jsonConfig.get("global_redis", RedisConfig.class);
        if (globalRedis == null) {
            globalRedis = new RedisConfig();
            globalRedis.setHost("localhost");
            globalRedis.setPort(3306);
            globalRedis.setPassword("root");
            globalRedis.setDatabase(0);
            jsonConfig.set("global_redis", globalRedis);
            workspace.saveFile("global.json");
        }
        globalRedis.setEnable(true);
        redisConfig = globalRedis;
    }

}
