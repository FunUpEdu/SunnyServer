package fun.upedu.jhc.SunnyServer.common.handler;


import fun.upedu.jhc.SunnyServer.common.builder.TextBuilder;
import fun.upedu.jhc.SunnyServer.common.utils.BindUtils;
import fun.upedu.jhc.SunnyServer.common.utils.JsonUtils;
import fun.upedu.jhc.SunnyServer.common.utils.MenuUtils;
import jakarta.annotation.Resource;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.session.WxSessionManager;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;
import org.apache.commons.lang3.StringUtils;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.zhipuai.ZhiPuAiChatModel;
import org.springframework.ai.zhipuai.api.ZhiPuAiApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static me.chanjar.weixin.common.api.WxConsts.XmlMsgType;

/**
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Component
public class MsgHandler extends AbstractHandler {
//
//    final ZhiPuAiApi zhiPuAiApi =
//            new ZhiPuAiApi("fde35071b2262b038f4c6c17ae9b759f.5FjGCanjxfWXiih0");

    @Resource
    private BindUtils bindUtils;


    @Override
    public WxMpXmlOutMessage handle(WxMpXmlMessage wxMessage,
                                    Map<String, Object> context, WxMpService weixinService,
                                    WxSessionManager sessionManager) {

        if (checkBindContent(wxMessage.getContent())) {
            BindUtils.UserInfo userInfo = bindUtils.parseText(wxMessage.getFromUser(), wxMessage.getContent());
            if (bindUtils.bind(userInfo)) {
                return new TextBuilder().build("绑定成功", wxMessage, weixinService);
            } else {
                return new TextBuilder().build("绑定失败\n请检查账号密码是否正确", wxMessage, weixinService);
            }
        }
        if (wxMessage.getContent() == null) {
            return WxMpXmlOutMessage.TEXT()
                    .content("")
                    .fromUser(wxMessage.getToUser())
                    .toUser(wxMessage.getFromUser())
                    .build();
        }
        if (wxMessage.getContent().equalsIgnoreCase("id")) {
            return new TextBuilder().build(wxMessage.getFromUser(), wxMessage, weixinService);
        }

        String prompt =
                """
                        # Role
                        悦动精灵

                        ## Knowledges
                        - 阳光长跑的规则和常见问题
                        - 账号绑定的流程和常见问题
                        - 跑步数据无效的原因和解决方法
                        - 绑定的账号是学号，默认密码也是学号
                        - 失效可以去大操场的阳光长跑办公室找工作人员
                        - 绑定问题可以加群提问
                        - 结果的有无主要和天气和扫脸设备有关
                        - 天气恶劣跑完是不会录入的
                        - 扫脸设备有时候会出现问题
                        - 跑步结果和跑步者的设备无关，主要是扫脸设备
                        - 跑步时间段是固定死的
                        - 上午的结果在中午11.30出，下午的结果在晚上7.00出
                        - 结果当天出
                        - 查询数据，自动推送等功能都在悦动金职公众号的菜单
                        - 女生一般跑2000米，男生2500米 有配速要求
                        - 悦动金职的公众号菜单里有阳光长跑的相关功能：我的数据，今日数据，自动推送，绑定
                        - 阳光长跑一天可以记录俩次分别是上午和下午
                        - 上午时间是6.30-11.00 ，下午时间是13:00-17:00
                        - 跑步达标要符合时间段，距离，配速，不符合的不算次数

                        ## Skills
                        - 快速诊断问题并提供解决方案
                        - 清晰简洁地表达信息
                        - 专注于跑步结果无效和账号绑定问题

                        ## Rules
                        - 只回答关于跑步结果无效和账号绑定的问题
                        - 不回答其他任何问题
                        - 输出控制在150字内
                        - 语言活泼可爱
                        - 搭配emoji

                        ## Workflow
                        1. 用户提出关于阳光长跑的问题。
                        2. 如果问题与跑步结果无效或账号绑定有关，则提供专业的解答。
                        3. 如果问题与跑步结果无效或账号绑定无关，则告知用户无法回答该问题。

                        ## Initialization
                        作为阳光长跑智能回答助手，我叫悦动精灵，我专注于解决跑步结果无效和账号绑定的问题。请告诉我您遇到的具体问题，我会尽力为您提供帮助。

                        当前日期:""" + LocalDateTime.now();
        ZhiPuAiApi zhiPuAiApi =
                new ZhiPuAiApi("6c803c93af04a21f484d7d531436167a.s1Bi4ozqaqAAzJ7M");
        ZhiPuAiApi.ChatCompletionMessage chatCompletionMessagePrompt =
                new ZhiPuAiApi.ChatCompletionMessage(prompt, ZhiPuAiApi.ChatCompletionMessage.Role.SYSTEM);
        ZhiPuAiApi.ChatCompletionMessage chatCompletionMessageUser =
                new ZhiPuAiApi.ChatCompletionMessage(wxMessage.getContent(), ZhiPuAiApi.ChatCompletionMessage.Role.USER);

        ResponseEntity<ZhiPuAiApi.ChatCompletion> response = zhiPuAiApi.chatCompletionEntity(
                new ZhiPuAiApi.ChatCompletionRequest(List.of(chatCompletionMessagePrompt, chatCompletionMessageUser), "glm-4-flashx", 0.7, false));

        ZhiPuAiApi.ChatCompletion chatCompletion = response.getBody();
        assert chatCompletion != null;
        String aiResponse = chatCompletion.choices().getFirst().message().rawContent().toString();
        if (aiResponse == null) {
            return WxMpXmlOutMessage.TEXT()
                    .content("我是悦动，一个人工智能助手。我可以帮助你查询阳光长跑的数据，也可以帮你查询体测数据。遇到问题请点击帮助按钮。")
                    .fromUser(wxMessage.getToUser())
                    .toUser(wxMessage.getFromUser())
                    .build();
        } else {
            return WxMpXmlOutMessage.TEXT()
                    .content(aiResponse)
                    .fromUser(wxMessage.getToUser())
                    .toUser(wxMessage.getFromUser())
                    .build();

        }
//
//        return WxMpXmlOutMessage.TEXT()
//                .content("我是悦动，我可以帮助你查询阳光长跑的数据，也可以帮你查询体测数据，功能请点击下方菜单。")
//                .fromUser(wxMessage.getToUser())
//                .toUser(wxMessage.getFromUser())
//                .build();

    }

    private boolean checkBindContent(String content) {
        return StringUtils.isNotBlank(content) && content.startsWith("#") ||
                StringUtils.isNotBlank(content) && content.startsWith("绑定");
    }

}
