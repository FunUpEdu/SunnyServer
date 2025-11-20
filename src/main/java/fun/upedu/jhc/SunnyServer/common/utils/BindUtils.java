package fun.upedu.jhc.SunnyServer.common.utils;

import fun.upedu.jhc.SunnyServer.entity.User;
import fun.upedu.jhc.SunnyServer.mapper.UserMapper;
import fun.upedu.jhc.SunnyServer.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Coaixy
 * @createTime 2024-10-18
 * @packageName fun.upedu.jhc.SunnyServer.common.utils
 **/

@Component
public class BindUtils {
    private final List<String> jingList = List.of(
            "#️⃣", "井", "＃"
    );

    @Autowired
    private UserService userService;

    public record UserInfo(
            String openid,
            String username,
            String password
    ) {
    }

    public boolean bind(UserInfo userInfo) {
        if (userInfo == null) {
            return false;
        }
        if (verifyPassword(userInfo)) {
            User user = new User();
            user.setCreatTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            user.setOpenId(userInfo.openid());
            user.setUsername(userInfo.username());
            user.setPassword(userInfo.password());
            user.setIsPush("1");
            return userService.saveOrUpdateByOpenId(user);
        }
        return false;
    }

    private boolean verifyPassword(UserInfo userInfo) {
        try {
            return RunDataUtil.instance.getResult(userInfo.username(), userInfo.password()).status();
        } catch (Exception e) {
            return false;
        }
    }

    public UserInfo parseText(String openid, String text) {
        for (String jing : jingList) {
            if (text.contains(jing)) {
                text = text.replaceAll(jing, "#");
            }
        }
        if (text.startsWith("绑定") && text.contains("#") || text.startsWith("#")) {
            String[] split = text.split("#");
            if (split.length == 2) {
                return new UserInfo(openid, split[1], split[1]);
            }
            if (split.length == 3) {
                return new UserInfo(openid, split[1], split[2]);
            }
        }
        return null;
    }
}
