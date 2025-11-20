package fun.upedu.jhc.SunnyServer.common.handler;


import fun.upedu.jhc.SunnyServer.common.builder.TextBuilder;
import fun.upedu.jhc.SunnyServer.config.WxMpProperties;
import fun.upedu.jhc.SunnyServer.service.UserService;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.session.WxSessionManager;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;
import me.chanjar.weixin.mp.bean.result.WxMpUser;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Component
@AllArgsConstructor
public class SubscribeHandler extends AbstractHandler {

    private final WxMpProperties properties;
    @Resource
    private UserService userService;

    @Override
    public WxMpXmlOutMessage handle(WxMpXmlMessage wxMessage,
                                    Map<String, Object> context, WxMpService weixinService,
                                    WxSessionManager sessionManager) throws WxErrorException {

        this.logger.info("新关注用户 OPENID: {}", wxMessage.getFromUser());

        // 获取微信用户基本信息
        try {
            WxMpUser userWxInfo = weixinService.getUserService()
                    .userInfo(wxMessage.getFromUser(), null);
            if (userWxInfo != null) {
                this.logger.info("新关注用户：{}", userWxInfo);
            }
        } catch (WxErrorException e) {
            if (e.getError().getErrorCode() == 48001) {
                this.logger.info("该公众号没有获取用户信息权限！");
            }
        }

        WxMpXmlOutMessage responseResult = null;
        try {
            responseResult = this.handleSpecial(wxMessage);
        } catch (Exception e) {
            this.logger.error(e.getMessage(), e);
        }

        if (responseResult != null) {
            return responseResult;
        }

        try {

            return new TextBuilder().build("感谢关注\n"+getBindUrl(wxMessage.getFromUser()), wxMessage, weixinService);
        } catch (Exception e) {
            this.logger.error(e.getMessage(), e);
        }

        return null;
    }

    /**
     * 处理特殊请求，比如如果是扫码进来的，可以做相应处理
     */
    private WxMpXmlOutMessage handleSpecial(WxMpXmlMessage wxMessage)
            throws Exception {
        //TODO
        return null;
    }
    private String getBindUrl(String openid) {
        String baseUrl = properties.getWebUrl();
        return "<a href=\"" + baseUrl + "/bind?uid=" + openid + "&sign=" + userService.salt(openid)
                + "\" >点击此处绑定</a>";
    }

}
