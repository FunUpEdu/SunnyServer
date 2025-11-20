package fun.upedu.jhc.SunnyServer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import fun.upedu.jhc.SunnyServer.common.utils.RunDataUtil;
import fun.upedu.jhc.SunnyServer.config.WxMpProperties;
import fun.upedu.jhc.SunnyServer.entity.User;
import fun.upedu.jhc.SunnyServer.mapper.UserMapper;
import fun.upedu.jhc.SunnyServer.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author jin
 * @since 2024-10-17
 */
@Service
@AllArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {


    private WxMpProperties properties;
    @Autowired
    private UserMapper userMapper;

    public User getByOpenId(String uid) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("open_id", uid);
        return userMapper.selectOne(queryWrapper);
    }

    public List<User> getPushList() {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_push", "1");
        return userMapper.selectList(queryWrapper);
    }

    public boolean saveOrUpdateByOpenId(User user) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("open_id", user.getOpenId());
        User existingUser = userMapper.selectOne(queryWrapper);
        if (existingUser != null) {
            user.setId(existingUser.getId());
            return userMapper.updateById(user) > 0;
        } else {
            // 如果不存在，则进行插入操作
            return userMapper.insert(user) > 0;
        }
    }

    public String salt(String input) {
        input = input + properties.getSalt();
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] messageDigest = md.digest(input.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : messageDigest) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public User generateUser(String uid, String sid, String password) {
        try {
            if (RunDataUtil.instance.getResult(sid, password).status()) {
                User user = new User();
                user.setOpenId(uid);
                user.setUsername(sid);
                user.setPassword(password);
                user.setCreatTime(LocalDateTime.now());
                user.setUpdateTime(LocalDateTime.now());
                user.setIsPush("1");
                return user;
            } else {
                return null;
            }
        } catch (Exception e) {
            return null;
        }
    }



}
