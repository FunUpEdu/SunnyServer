package fun.upedu.jhc.SunnyServer.common.handler;

import fun.upedu.jhc.SunnyServer.common.utils.MenuUtils;
import fun.upedu.jhc.SunnyServer.config.WxMpProperties;
import fun.upedu.jhc.SunnyServer.entity.User;
import fun.upedu.jhc.SunnyServer.service.UserService;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import me.chanjar.weixin.common.session.WxSessionManager;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static me.chanjar.weixin.common.api.WxConsts.EventType;

@Component
@AllArgsConstructor
public class MenuHandler extends AbstractHandler {

    private static final String SPORT_BIND = "SPORT_BIND";
    private static final String SPORT_TODAY = "SPORT_TODAY";
    private static final String SPORT_ALL = "SPORT_ALL";
    private static final String GENERAL_TEST = "GENERAL_TEST";
    private static final String HELP_ABOUT = "HELP_ABOUT";
    private static final String HELP_CONTACT = "HELP_CONTACT";
    private static final String SPORT_PUSH = "SPORT_PUSH";
    private static final String SPORT_RANK = "SPORT_RANK";
    private static final String DIVINER_MAIN = "DIVINER_MAIN";

    @Resource
    private MenuUtils menuUtils;
    @Resource
    private UserService userService;

    private final WxMpProperties properties;

    // 菜单点击事件
    @Override
    public WxMpXmlOutMessage handle(WxMpXmlMessage wxMessage,
                                    Map<String, Object> context, WxMpService weixinService,
                                    WxSessionManager sessionManager) {
        String eventKey = wxMessage.getEventKey();

        if (EventType.VIEW.equals(wxMessage.getEvent())) {
            return null;
        }

        String responseContent = getResponseContent(eventKey, wxMessage.getFromUser());

        return WxMpXmlOutMessage.TEXT()
                .content(responseContent)
                .fromUser(wxMessage.getToUser())
                .toUser(wxMessage.getFromUser())
                .build();
    }

    private String getResponseContent(String eventKey, String openId) {
        Map<String, Supplier<String>> responseMap = new HashMap<>();
        responseMap.put(SPORT_BIND, () -> getBindUrl(openId));
        responseMap.put(SPORT_TODAY, () -> getTodayRunData(openId));
        responseMap.put(SPORT_ALL, () -> getAllRunData(openId));
        responseMap.put(GENERAL_TEST, () -> {
            try {
                return getGeneralTest(openId);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        responseMap.put(HELP_ABOUT, this::getHelp);
        responseMap.put(HELP_CONTACT, () -> "此功能暂未开放");
        responseMap.put(SPORT_PUSH, () -> switchPush(openId));
        responseMap.put(SPORT_RANK, () -> getRankUrl(openId));
        responseMap.put(DIVINER_MAIN, this::getDivinerUrl);

        return responseMap.getOrDefault(eventKey, () -> "未知按钮").get();
    }

    private String getGeneralTest(String openId) throws IOException {
        try {
            String data = menuUtils.getPhysicalData(openId);
            if (data == null || data.isEmpty()) {
                return "获取体测数据失败";
            } else {
                return data;

            }
        } catch (IOException e) {
            return "获取数据异常，请稍后再试。";
        }
    }

    private String getRankUrl(String openId) {
        String baseUrl = properties.getWebUrl();
        return "<a href=\"" + baseUrl + "/rank?uid=" + openId + "&sign=" + userService.salt(openId)
                + "\" >点击查看排行榜</a>";
    }

    private String getTodayRunData(String openId) {
        try {
            return menuUtils.getTodayRunData(openId) + "\n" + getToday(openId);
        } catch (IOException e) {
            return "获取今日数据异常，请稍后再试。";
        }
    }

    private String getAllRunData(String openId) {
        try {
            return menuUtils.getAllRunData(openId) + "\n" + getHomeUrl(openId);
        } catch (IOException e) {
            return "获取所有数据异常，请稍后再试。";
        }
    }

    private String switchPush(String openId) {
        User user = userService.getByOpenId(openId);
        String isPush = user.getIsPush();
        user.setIsPush(isPush.equals("1") ? "0" : "1");
        return userService.saveOrUpdateByOpenId(user) ? "修改推送状态成功\n当前状态:" + (user.getIsPush().equals("1") ? "已开启" : "已关闭")
                : "修改推送状态失败";
    }

    private String getToday(String openid) {
        String baseUrl = properties.getWebUrl();
        return "<a href=\"" + baseUrl + "/today?uid=" + openid + "&sign=" + userService.salt(openid)
                + "\" >点击查看详情</a>";
    }

    private String getHomeUrl(String openid) {
        String baseUrl = properties.getWebUrl();
        return "<a href=\"" + baseUrl + "/home?uid=" + openid + "&sign=" + userService.salt(openid)
                + "\" >点击进入主页</a>";
    }

    private String getBindUrl(String openid) {
        String baseUrl = properties.getWebUrl();
        return "<a href=\"" + baseUrl + "/bind?uid=" + openid + "&sign=" + userService.salt(openid)
                + "\" >点击此处绑定</a>";
    }

    private String getDivinerUrl() {
        String baseUrl = properties.getWebUrl();
        return "<a href=\"" + "https://ai.diviner.fun"
                + "\" >今日运势</a>";
    }

    private String getHelp() {
        return """
                目前已知问题:
                1. 为什么无法绑定
                2. 为什么数据没路上
                3. 数据什么时候更新
                目前这些问题不来自于我，我只是一个机器人，如果你有更多的问题，
                加入我们的官方群，我们会尽力解答你的问题。
                """;
    }
}
