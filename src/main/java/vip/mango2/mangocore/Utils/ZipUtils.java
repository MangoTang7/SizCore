package vip.mango2.mangocore.Utils;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * 解压工具类
 * @Author: Tang7
 * @Date: 2023/11/13
 */
public class ZipUtils {

    /**
     * 解压zip文件到指定目录
     * @param zipFilePath zip文件路径
     * @param destDirectory 解压目录
     * @throws IOException IO异常
     */
    @SuppressWarnings("ResultOfMethodCallIgnored")
    public static void unzip(String zipFilePath, String destDirectory) throws IOException {
       File destDir = new File(destDirectory);
       if (!destDir.exists()) {
           destDir.mkdir();
       }

        try(ZipInputStream zipIn = new ZipInputStream(Files.newInputStream(Paths.get(zipFilePath)))) {
            ZipEntry entry = zipIn.getNextEntry();
            while (entry != null) {
                String filePath = destDirectory + File.separator + entry.getName();
                if (!entry.isDirectory()) {
                    // 如果是文件，解压
                    extractFile(zipIn, filePath);
                } else {
                    // 如果是目录，创建目录
                    File dir = new File(filePath);
                    dir.mkdir();
                }
                zipIn.closeEntry();
                entry = zipIn.getNextEntry();
            }
        }
    }


    /**
     * 从 ZIP 输入流中提取文件
     * @param zipIn ZIP 输入流
     * @param filePath 解压后文件的路径
     * @throws IOException 如果发生 I/O 错误
     */
    private static void extractFile(ZipInputStream zipIn, String filePath) throws IOException {
        try (BufferedOutputStream bos = new BufferedOutputStream(Files.newOutputStream(Paths.get(filePath)))) {
            byte[] bytesIn = new byte[4096];
            int read;
            while ((read = zipIn.read(bytesIn)) != -1) {
                bos.write(bytesIn, 0, read);
            }
        }
    }

    private static void extractFile(ZipInputStream zipIn, Path filePath) throws IOException {
        try (BufferedOutputStream bos = new BufferedOutputStream(Files.newOutputStream(filePath))) {
            byte[] bytesIn = new byte[4096];
            int read;
            while ((read = zipIn.read(bytesIn)) != -1) {
                bos.write(bytesIn, 0, read);
            }
        }
    }


    /**
     * 解压世界文件
     * @param zipFilePath zip文件路径
     * @param destDirPath 解压目录
     * @throws IOException IO异常
     */
    public static void unzipWorldFile(String zipFilePath, Path destDirPath) throws IOException {
        // 确保目标目录存在
        if (!Files.exists(destDirPath)) {
            Files.createDirectories(destDirPath);
        }

        try (ZipInputStream zipIn = new ZipInputStream(Files.newInputStream(Paths.get(zipFilePath)))) {
            ZipEntry entry = zipIn.getNextEntry();
            // 遍历ZIP文件中的所有条目
            while (entry != null) {
                String entryName = entry.getName();
                // 检查该条目是否是region文件夹内的文件或是level.dat
                if (entryName.startsWith("region/") || entryName.equals("level.dat")) {
                    Path filePath = destDirPath.resolve(entryName);
                    if (!entry.isDirectory()) {
                        // 解压文件
                        extractFile(zipIn, filePath);
                    } else {
                        // 如果条目是目录，则创建目录
                        Files.createDirectories(filePath);
                    }
                }
                zipIn.closeEntry();
                entry = zipIn.getNextEntry();
            }
        }
    }
}
