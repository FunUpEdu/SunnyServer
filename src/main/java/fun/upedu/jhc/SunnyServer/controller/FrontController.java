package fun.upedu.jhc.SunnyServer.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import fun.upedu.jhc.SunnyServer.common.Result;
import fun.upedu.jhc.SunnyServer.common.utils.MenuUtils;
import fun.upedu.jhc.SunnyServer.common.utils.RunDataUtil;
import fun.upedu.jhc.SunnyServer.entity.RankingsData;
import fun.upedu.jhc.SunnyServer.entity.User;
import fun.upedu.jhc.SunnyServer.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Coaixy
 * @createTime 2024-10-18
 * @packageName fun.upedu.jhc.SunnyServer.controller
 **/

@RestController
@AllArgsConstructor
@Slf4j
@RequestMapping("/front")
@CrossOrigin(origins = "http://yuedong-site.diviner.fun")
@Tag(name = "前端接口")
public class FrontController {
    @Resource
    private UserService userService;
    @Resource
    private RunDataUtil runDataUtil;
    @Resource
    private MenuUtils menuUtils;

    @PostMapping("/verify_sign")
    @Operation(summary = "验证Sign")
    public Result<Object> verifySign(String uid, String sign) {
        if (sign.equals(userService.salt(uid))) {
            return Result.success(true, "sign验证通过");
        } else {
            return Result.fail("sign verify failed");
        }
    }

    @PostMapping("/gen_sign")
    @Operation(summary = "生成Sign。测试使用")
    public Result<Object> genSign(String uid) {
        return Result.success(userService.salt(uid), "sign生成成功");
    }

    @PostMapping("/bind")
    @Operation(summary = "绑定用户信息")
    public Result<Object> bind(String uid, String sid,
                               String password, String sign) {
        log.info("uid: {}, sid: {}, password: {}, sign: {}", uid, sid, password, sign);
        if (sign.equals(userService.salt(uid))) {
            User user = userService.generateUser(uid, sid, password);
            if (user != null) {
                return Result.success(userService.saveOrUpdateByOpenId(user), "绑定成功");
            } else {
                return Result.fail("账号或者密码错误");
            }
        } else {
            return Result.fail("Sign验证失败");
        }
    }

    @PostMapping("/get_all_data")
    @Operation(summary = "获取全部数据")
    public Result<Object> getAllData(String uid, String sign) {
        if (sign.equals(userService.salt(uid))) {
            User user = userService.getByOpenId(uid);
            if (user != null) {
                try {
                    var result = runDataUtil.getResult(user.getUsername(), user.getPassword());
                    menuUtils.formatRunData(user, result);
                    return Result.success(result, "获取数据成功");
                } catch (Exception e) {
                    return Result.fail("数据获取失败");
                }
            } else {
                return Result.fail("用户不存在");
            }
        } else {
            return Result.fail("Sign验证失败");
        }
    }

    @PostMapping("get_info")
    @Operation(summary = "获取用户信息")
    public Result<Object> getInfo(String uid, String sign) {
        if (sign.equals(userService.salt(uid))) {
            User user = userService.getByOpenId(uid);
            if (user != null) {
                user.setPassword("******");
                return Result.success(user, "获取用户信息成功");
            } else {
                return Result.fail("用户不存在");
            }
        } else {
            return Result.fail("Sign验证失败");
        }
    }

    @PostMapping("change_push")
    @Operation(summary = "修改推送状态")
    public Result<Object> changePush(String uid, String sign, String isPush) {
        if (sign.equals(userService.salt(uid))) {
            User user = userService.getByOpenId(uid);
            if (user != null) {
                user.setIsPush(isPush);
                return Result.success(userService.saveOrUpdateByOpenId(user), "修改推送状态成功");
            } else {
                return Result.fail("用户不存在");
            }
        } else {
            return Result.fail("Sign验证失败");
        }
    }

    @GetMapping("/rank_index")
    @Operation(summary = "获取排名")
    public Result<Object> rankIndex(String uid, String sign) {
        if (!sign.equals(userService.salt(uid))) {
            return Result.fail("Sign验证失败");
        }
        try {
            User user = userService.getByOpenId(uid);
            if (user == null) {
                return Result.fail("用户不存在");
            }
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.orderByDesc("total_count").orderByDesc("average_speed");
            List<User> userList = userService.list(queryWrapper);
            // int index = userList.indexOf(user) + 1;
            // indexOf 无法，需要手动比较
            int index = 0;
            for (int i = 0; i < userList.size(); i++) {
                if (userList.get(i).getOpenId().equals(uid)) {
                    index = i + 1;
                    break;
                }
            }
            return Result.success(index, "获取成功");
        } catch (Exception e) {
            return Result.fail("获取排名失败");
        }
    }

    @GetMapping("/rankings")
    @Operation(summary = "获取排行榜")
    public Result<Page<RankingsData>> rankings(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            // 创建分页对象
            Page<User> page = new Page<>(pageNum, pageSize);
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.orderByDesc("total_count").orderByDesc("average_speed");

            // 执行分页查询
            Page<User> userPage = userService.page(page, queryWrapper);

            // 转换为 RankingsData
            List<RankingsData> rankingsDataList = userPage.getRecords().stream()
                    .map(user -> new RankingsData(
                            user.getNickName(),
                            String.valueOf(user.getTotalCount()),
                            String.format("%.3f", user.getAverageSpeed())
                    ))
                    .collect(Collectors.toList());

            // 返回分页结果
            Page<RankingsData> rankingsPage = new Page<>(pageNum, pageSize, userPage.getTotal());
            rankingsPage.setRecords(rankingsDataList);

            return Result.success(rankingsPage, "获取排行榜成功");
        } catch (Exception e) {
            return Result.fail("获取排行榜失败");
        }
    }

    // 修改用户昵称
    @PostMapping("/change_nickname")
    @Operation(summary = "修改用户昵称")
    public Result<Object> changeNickname(String uid, String sign, String nickname) {
        if (sign.equals(userService.salt(uid))) {
            User user = userService.getByOpenId(uid);
            if (user == null) {
                return Result.fail("用户不存在");
            }
            user.setNickName(nickname);
            boolean flag = userService.updateById(user);
            return flag ? Result.success("修改昵称成功") : Result.fail("修改昵称失败");
        } else {
            return Result.fail("Sign验证失败");
        }
    }

}
