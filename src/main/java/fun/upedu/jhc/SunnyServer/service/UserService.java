package fun.upedu.jhc.SunnyServer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import fun.upedu.jhc.SunnyServer.entity.User;

import java.util.List;

/**
 * @author jin
 * @since 2024-10-17
 */
public interface UserService extends IService<User> {
    String salt(String input);

    User generateUser(String uid, String sid, String password);

    boolean saveOrUpdateByOpenId(User user);

    User getByOpenId(String uid);

    List<User> getPushList();
}
