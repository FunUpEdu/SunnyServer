package fun.upedu.jhc.SunnyServer;

import fun.upedu.jhc.SunnyServer.common.utils.MenuUtils;
import fun.upedu.jhc.SunnyServer.common.utils.RunDataUtil;
import fun.upedu.jhc.SunnyServer.entity.User;
import fun.upedu.jhc.SunnyServer.service.UserService;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateData;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * @author Coaixy
 * @createTime 2024-10-19
 * @packageName fun.upedu.jhc.SunnyServer
 **/

@SpringBootTest
public class TestPush {

    @Autowired
    private WxMpService wxService;
    @Autowired
    private UserService userService;
    @Autowired
    private MenuUtils menuUtils;
    @Test
    public void testPush() throws IOException, WxErrorException {

//        String openid = "olcXK6KetDjFAB-4Z-L9MetXLdFI";
//
//        var template = new WxMpTemplateMessage();
//        template.setToUser(openid);
//        template.setTemplateId("HH7K7v-hgS_2tsFj5onhnRa9WyzNILtOExmwNmNrljI");
//        //yyyy年MM月dd日
//        LocalDate today = LocalDate.now().minusDays(1);
//        String todayStr = today.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日"));
//
//
//        var user = menuUtils.getUserByOpenId(openid);
//        var result = menuUtils.fetchRunnerResult(user);
//        /**
//         * 运动时间
//         * {{time2.DATA}}
//         * 数据来源
//         * {{thing1.DATA}}
//         * 运动距离
//         * {{thing3.DATA}}
//         * 时长配速
//         * {{thing4.DATA}}
//         * 审核结果
//         * {{thing5.DATA}}
//         */
////        assert runnerData != null;
//        boolean morning = false;
//        for (var runnerData : result.runnerDataList()) {
//            if (todayStr.equalsIgnoreCase(runnerData.getRunnerTime())) {
//                String period = morning ? "上午" : "下午";
//                if (period.equalsIgnoreCase(runnerData.getRunnerPeriod())) {
//                    template.addData(new WxMpTemplateData("time2", runnerData.getRunnerTime()));
//                    template.addData(new WxMpTemplateData("thing1", runnerData.getRunnerPeriod()));
//                    template.addData(new WxMpTemplateData("thing3", runnerData.getRunnerMileage()));
//                    template.addData(new WxMpTemplateData("thing4", runnerData.getRunnerSpeed()));
//                    template.addData(new WxMpTemplateData("thing5", Objects.equals(runnerData.getOk(), "✔") ? "审核通过" : "审核未通过"));
//                    break;
//                }
//            }
//        }
//        template.setUrl("http://coaixy.bluedog233.cn:10433/today?uid=" + openid + "&sign=" + userService.salt(openid));
//        wxService.getTemplateMsgService().sendTemplateMsg(template);
    }
}
