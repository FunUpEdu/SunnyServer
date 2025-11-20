package fun.upedu.jhc.SunnyServer.common.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import fun.upedu.jhc.SunnyServer.config.WxMpProperties;
import lombok.AllArgsConstructor;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * @author Coaixy
 * @createTime 2024-10-17
 * @packageName fun.upedu.jhc.SunnyServer.common.utils
 **/

public class JsonUtils {
    
    public static String toJson(Object obj) {
        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .disableHtmlEscaping()
                .create();
        return gson.toJson(obj);
    }

}
