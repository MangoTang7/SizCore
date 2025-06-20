package vip.mango2.mangocore.Utils;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class JdbiUtils {

    // 获取对象的字段名（生成 SQL 中的字段部分）
    public static <T> String getFieldName(T obj) {
        return Arrays.stream(obj.getClass().getDeclaredFields())
                .map(Field::getName)
                .collect(Collectors.joining(", "));
    }

    public static <T> List<String> getFieldNames(T obj) {
        return Arrays.stream(obj.getClass().getDeclaredFields())
                .filter(f -> !Modifier.isStatic(f.getModifiers()))
                .map(Field::getName)
                .collect(Collectors.toList());
    }

    // 获取 SQL 中的占位符部分
    public static <T> String getPlaceholders(T obj) {
        return Arrays.stream(obj.getClass().getDeclaredFields())
                .map(field -> ":" + field.getName())
                .collect(Collectors.joining(", "));
    }

    public static Object getFieldValue(Object obj, String fieldName) {
        try {
            Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(obj);
        } catch (Exception e) {
            throw new RuntimeException("无法读取字段值: " + fieldName, e);
        }
    }

    // 获取 SQL 更新语句中的 SET 子句
    public static <T> String getUpdateSetClause(T obj) {
        return Arrays.stream(obj.getClass().getDeclaredFields())
                .map(field -> field.getName() + " = :" + field.getName())
                .collect(Collectors.joining(", "));
    }
}