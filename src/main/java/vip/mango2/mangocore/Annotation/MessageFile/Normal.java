package vip.mango2.mangocore.Annotation.MessageFile;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface Normal {
    String[] value(); // 默认值
}
