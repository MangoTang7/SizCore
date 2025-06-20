package vip.mango2.mangocore.Entity.Configuration;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONPath;
import com.alibaba.fastjson2.JSONWriter;
import vip.mango2.mangocore.Annotation.MessageFile.MessageFile;
import vip.mango2.mangocore.Annotation.MessageFile.Normal;
import vip.mango2.mangocore.Utils.MessageUtils;

import java.io.*;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;


public class MangoJsonConfig extends MangoConfiguration {


    private JSONObject jsonConfig = new JSONObject();

    @Override
    public void Load(InputStream stream) throws IOException {
        try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            jsonConfig = JSON.parseObject(reader, JSONObject.class);
        }
    }

    @Override
    public void Save(OutputStream stream) throws IOException {
        String prettyJsonString = JSON.toJSONString(jsonConfig, JSONWriter.Feature.PrettyFormat);
        try (OutputStreamWriter writer = new OutputStreamWriter(stream, StandardCharsets.UTF_8)) {
            writer.write(prettyJsonString);
            writer.flush();
        }
    }

    @Override
    public void Save(OutputStream stream, String jsonString) throws IOException {
        try (OutputStreamWriter writer = new OutputStreamWriter(stream, StandardCharsets.UTF_8)) {
            writer.write(jsonString);
            writer.flush();
        }
    }

    @Override
    public void set(String path, Object value) {
        jsonConfig.put(path, value);
    }

    @Override
    public Object get(String path) {
        return jsonConfig.get(path);
    }

    @Override
    public <T> T get(String path, Class<T> def) {
        JSONObject jsonObject = jsonConfig.getJSONObject(path);
        if (jsonObject != null) {
            return JSON.parseObject(jsonObject.toJSONString(), def);
        }
        return null;
    }

    public String getString(String path) {
        return jsonConfig.getString(path);
    }

    public int getInt(String path) {
        return jsonConfig.getIntValue(path);
    }

    public boolean getBoolean(String path) {
        return jsonConfig.getBooleanValue(path);
    }

    public long getLong(String path) {
        return jsonConfig.getLongValue(path);
    }

    public double getDouble(String path) {
        return jsonConfig.getDoubleValue(path);
    }

    public float getFloat(String path) {
        return jsonConfig.getFloatValue(path);
    }

    public short getShort(String path) {
        return jsonConfig.getShortValue(path);
    }

    public byte getByte(String path) {
        return jsonConfig.getByteValue(path);
    }

    @Override
    public <T> List<T> getList(String path, Class<T> def) {

        if (jsonConfig.getJSONArray(path) == null) {
            return null;
        }

        String jsonString = jsonConfig.getJSONArray(path).toJSONString();
        return JSON.parseArray(jsonString, def);
    }

    @Override
    public <T> Map<String, T> getMap(String path, Class<T> def) {
        JSONObject jsonObject = jsonConfig.getJSONObject(path);
        if (jsonObject != null) {
            Map<String, T> resultMap = new HashMap<>();
            for (String key : jsonObject.keySet()) {
                T value = jsonObject.getObject(key, def);
                resultMap.put(key, value);
            }
            return resultMap;
        }
        return null;
    }


    @Override
    public <T> Map<String, List<T>> getMapList(String path, Class<T> def) {
        JSONObject jsonObject = jsonConfig.getJSONObject(path);
        if (jsonObject != null) {
            Map<String, List<T>> resultMap = new HashMap<>();
            for (String key : jsonObject.keySet()) {
                List<T> value = jsonObject.getJSONArray(key).toJavaList(def);
                resultMap.put(key, value);
            }
            return resultMap;
        }
        return null;
    }


    public <T> T init(String path, Class<T> def) {
        if (def.isAnnotationPresent(MessageFile.class)) {
            try {
                T instance = def.newInstance();
                JSONObject defaultValues = new JSONObject();

                // 处理所有带有 @Normal 注解的字段
                Field[] fields = def.getDeclaredFields();
                for (Field field : fields) {
                    if (field.isAnnotationPresent(Normal.class)) {
                        // 获取注解并处理默认值
                        Normal normalAnnotation = field.getAnnotation(Normal.class);
                        String[] defaultValuesArray = normalAnnotation.value();

                        field.setAccessible(true);

                        // 根据字段类型处理多个默认值
                        if (field.getType().equals(List.class)) {
                            // 如果字段是 List 类型，填充默认值
                            field.set(instance, Arrays.asList(defaultValuesArray));
                            defaultValues.put(field.getName(), Arrays.asList(defaultValuesArray));
                        } else if (field.getType().equals(String.class)) {
                            // 如果字段是 String 类型，使用第一个默认值
                            field.set(instance, defaultValuesArray[0]);
                            defaultValues.put(field.getName(), defaultValuesArray[0]);
                        }
                    }
                }

                jsonConfig.put(path, defaultValues);
                return instance;
            }catch (InstantiationException | IllegalAccessException e) {
                return null;
            }
        } else {
            return null;
        }
    }
}
