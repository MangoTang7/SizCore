package vip.mango2.mangocore.Utils;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.plugin.Plugin;
import vip.mango2.mangocore.Enum.OperSystem;
import vip.mango2.mangocore.MangoCore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;

public class ServerUtils {

    /**
     * 获取操作系统类型
     * @return 操作系统类型 {@link OperSystem}
     */
    public static OperSystem analyseOs() {
        String os = System.getProperty("os.name");
        if (os.toLowerCase().contains("windows")) {
            return OperSystem.WINDOWS;
        } else if (os.toLowerCase().contains("mac")) {
            return OperSystem.MAC;
        } else if (os.toLowerCase().contains("unix")) {
            return OperSystem.UNIX;
        } else if (os.toLowerCase().contains("linux")) {
            return OperSystem.LINUX;
        } else {
            return OperSystem.UNKNOWN;
        }
    }

    /**
     * 获取系统分隔符
     * @param operSystem 操作系统类型
     * @return 分隔符
     */
    public static String getSplitChar(OperSystem operSystem) {
        switch (operSystem) {
            case WINDOWS:
                return ";";
            case LINUX:
            case UNIX:
            case MAC:
                return ":";
        }
        return null;
    }

    /**
     * 获取核心文件列表
     * @return 核心文件列表
     */
    public static List<File> getServerAllJar() {
        Path startPath = Paths.get("."); // 从当前目录开始遍历
        List<File> bukkitCoreList = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(startPath)) {
            paths.filter(path -> path.toString().endsWith(".jar")) // 只保留 .jar 文件
                    .forEach(path -> bukkitCoreList.add(path.toFile()));
        } catch (IOException e) {
            e.printStackTrace();
        }

        File root = new File("./");
        Arrays.stream(System.getProperty("java.class.path").split(";")).filter(e -> e.endsWith(".jar")).forEach(e -> {
            File file = new File(e);
            try (JarFile jar = new JarFile(file)){
                JarEntry entry = jar.getJarEntry("version.json");
                if(jar.getJarEntry("version.json") != null
                        || jar.getJarEntry("mohist_libraries.txt") != null
                        || entry != null){
                    bukkitCoreList.add(file);
                } else if (jar.getJarEntry("log4j2-catserver.xml") != null || jar.getJarEntry("log4j2_mohist.xml") != null) {
                    jar.stream()
                            .filter(entryFile -> entryFile.getName().startsWith("data/") && entryFile.getName().endsWith(".jar"))
                            .forEach(jarEntry -> {
                                // 将文件解压至根目录/CsgCore下且不存在目录则并创建新目录
                                File outputFile = new File(root, "CsgCore/" + jarEntry.getName().substring(5));

                                // 确保输出文件的父目录存在
                                outputFile.getParentFile().mkdirs();

                                try (InputStream entryStream = jar.getInputStream(jarEntry);
                                     FileOutputStream outputStream = new FileOutputStream(outputFile)) {

                                    // 将输入流中的数据写入输出流，即写入文件
                                    byte[] buffer = new byte[1024];
                                    int length;
                                    while ((length = entryStream.read(buffer)) > 0) {
                                        outputStream.write(buffer, 0, length);
                                    }
                                    bukkitCoreList.add(outputFile);
                                } catch (Exception ex) {
                                    ex.printStackTrace(); // 处理异常情况
                                }
                            });
                } else {
                    bukkitCoreList.add(file);
                }
            }catch (Exception err){
                throw new RuntimeException(err);
            }
        });
        return bukkitCoreList;
    }

    public static int getVersion() {
        String version = Bukkit.getBukkitVersion();
        if(version != null) {
            String[] mainVersionParts = version.split("-")[0].split("\\.");
            if (mainVersionParts.length >= 2) {
                try {
                    int major = Integer.parseInt(mainVersionParts[0]);
                    int minor = Integer.parseInt(mainVersionParts[1]);
                    return major * 100 + minor;
                } catch (NumberFormatException e) {
                    MessageUtils.consoleMessage("Minecraft版本号解析异常: " + version);
                }
            } else {
                MessageUtils.consoleMessage("Minecraft版本号格式不正确: " + version);
            }
        } else {
            MessageUtils.consoleMessage("Minecraft版本号获取失败");
        }
        return 0;
    }
}
