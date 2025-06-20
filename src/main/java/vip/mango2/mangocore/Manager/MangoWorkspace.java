package vip.mango2.mangocore.Manager;

import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

import com.alibaba.fastjson2.JSON;

import vip.mango2.mangocore.Entity.Configuration.MangoConfiguration;
import vip.mango2.mangocore.Entity.File.MangoDirectory;
import vip.mango2.mangocore.Entity.File.MangoFile;
import vip.mango2.mangocore.Entity.File.MangoResource;
import vip.mango2.mangocore.Utils.MessageUtils;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;


public class MangoWorkspace {

    private static final Set<MangoWorkspace> workspaces = new HashSet<>();

    /**
     * 清除所有缓存
     */
    public void clearWorkSpaceCache(){
        file_cache.clear();
    }

    /**
     * 获取插件对应的MangoWorkspace单例
     * @param p
     * @return
     */
    public static MangoWorkspace getWorkspace(JavaPlugin p){
        for(MangoWorkspace space : workspaces){
            if(space.plugin.getName().equals(p.getName())){
                return space;
            }
        }
        MangoWorkspace new_sp = new MangoWorkspace(p);
        workspaces.add(new_sp);
        return new_sp;
    }

    @Getter
    public final JavaPlugin plugin;

    @Getter
    public final String workPath;

    private final Map<MangoFile, MangoConfiguration> file_cache = new HashMap<>();

    private MangoWorkspace(JavaPlugin plugin) {
        this.plugin = plugin;
        this.workPath = plugin.getDataFolder().getAbsolutePath();
    }

    /**
     * 加载一个资源，该加载不会在本地留下任何痕迹。
     * @param source 资源URL
     * @param type 配置文件类型
     * @return 配置文件
     */
    public <T extends MangoConfiguration> T loadResource(URL source, Class<T> type) {
        MangoResource msource = new MangoResource(this,source);
        return msource.load(type);
    }

    /**
     * 加载一个资源，该加载不会在本地留下任何痕迹。
     * @param type 配置文件类型
     * @return 配置文件
     */
    public <T extends MangoConfiguration> T loadJarResource(String filename, Class<T> type) {
        String url = "file:///jar!/"+filename;
        url = url.replace('\\','/');
        try {
            return loadResource(new URL(url),type);
        } catch (MalformedURLException e) {
            MessageUtils.consoleMessage("Invalid URL: "+url);
            throw new RuntimeException(e);
        }
    }

    /**
     * 加载本地文件，如果文件不存在则从插件JAR获取。
     * @param localPath 配置文件相对路径
     * @param type 配置文件类型
     * @return 配置文件
     */
    public <T extends MangoConfiguration> T loadFile(String localPath, Class<T> type) {
        String url = "file:///jar!/"+localPath;
        url = url.replace('\\','/');
        return loadFile(localPath, type, url);
    }

    /**
     * 加载本地文件夹。
     * @param localPath 相对路径
     * @return 配置文件
     */
    public MangoDirectory loadDirectory(String localPath) {
        return new MangoDirectory(this, localPath);
    }

    /**
     * 加载本地可配置文件，如果文件不存在则从指定URL获取。
     * @param localPath 配置文件相对路径
     * @param type 配置文件类型
     * @param source 如果配置文件不存在，从这里获取
     * @return
     */
    @SuppressWarnings("unchecked")
    public <T extends MangoConfiguration> T loadFile(String localPath, Class<T> type, String source) {
        MangoFile mangoFile = new MangoFile(this, localPath);

        // System.out.println("缓存中的文件"+file_cache.containsKey(mangoFile));

        //如果缓存中已存在且一致，直接返回。
        if(file_cache.containsKey(mangoFile)){
            MangoConfiguration cached = file_cache.get(mangoFile);
            if(type == cached.getClass()){
                return (T)cached;
            }else{
                file_cache.remove(mangoFile);
            }
        }

        //如果缓存中不存在，创建、添加缓存、返回。
        try {
            T conf = mangoFile.load(type);

            if(conf == null) {
                MangoResource mango_source = new MangoResource(this,new URL(source));
                conf = mango_source.load(type);

                //从URL加载文件并直接保存到本地。
                mangoFile.loadSource(mango_source);
            }

            if(conf!=null){
                file_cache.put(mangoFile, conf);
            }

            return conf;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 删除配置文件
     */
    public void deleteFile(String path) {
        MangoFile mangoFile = new MangoFile(this, path);
        mangoFile.delete();
        file_cache.remove(mangoFile);
    }

    /**
     * 保存配置文件
     */
    public void saveFile(String path) {
        MangoFile file = new MangoFile(this,path);
        if (file_cache.containsKey(file)) {
            try {
                file.save(file_cache.get(file));
            } catch (IOException e) {
                MessageUtils.consoleMessage("&c保存配置文件时出现错误");
                throw new RuntimeException(e);
            }
        }else{
            MessageUtils.consoleMessage("Saving a non-exist file.");
        }
    }

    public void saveFile(String path, String jsonString) {
        MangoFile file = new MangoFile(this,path);
        if (file_cache.containsKey(file)) {
            try {
                file.save(file_cache.get(file), jsonString);
            } catch (IOException e) {
                MessageUtils.consoleMessage("&c保存配置文件时出现错误");
                throw new RuntimeException(e);
            }
        }else{
            MessageUtils.consoleMessage("Saving a non-exist file.");
        }
    }

    /**
     * 加载文件夹下所有指定类型的文件
     * @param localPath 文件夹相对路径
     * @param configType 配置文件类型（MangoJsonConfig.class 或 MangoYamlConfig.class）
     * @param <C> 配置文件类型
     * @return 配置文件对象列表
     */
    public <C extends MangoConfiguration> List<C> loadAllFiles(String localPath, Class<C> configType) {
        List<C> result = new ArrayList<>();
        
        // 创建目录对象
        MangoDirectory directory = loadDirectory(localPath);
        
        // 确保目录存在
        if (!directory.exists()) {
            directory.createNew();
            if (!directory.exists()) {
                MessageUtils.consoleMessage("&c无法创建目录: " + localPath);
                return result;
            }
        }
        
        // 列出所有文件
        Set<MangoFile> files = directory.listFiles();
        if (files.isEmpty()) {
            MessageUtils.consoleMessage("&c目录为空: " + localPath);
            return result;
        }
        
        // 遍历所有文件并加载
        for (MangoFile file : files) {
            // 获取文件的相对路径
            String fileName = file.getFile().getName();
            String filePath = localPath + "/" + fileName;
            try {
                // 使用现有的 loadFile 方法加载配置
                C config = loadFile(filePath, configType);
                if (config == null) {
                    MessageUtils.consoleMessage("&c无法加载文件: " + filePath);
                    continue;
                }
                
                // 添加到结果集
                result.add(config);
                MessageUtils.consoleMessage("&a成功加载文件: " + filePath);
            } catch (Exception e) {
                MessageUtils.consoleMessage("&c处理文件失败: " + filePath + ", 错误: " + e.getMessage());
            }
        }
        
        return result;
    }

}
