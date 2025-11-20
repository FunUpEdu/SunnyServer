package fun.upedu.jhc.SunnyServer.common;

import fun.upedu.jhc.SunnyServer.common.utils.MenuUtils;
import fun.upedu.jhc.SunnyServer.common.utils.RunDataUtil;
import fun.upedu.jhc.SunnyServer.entity.User;
import fun.upedu.jhc.SunnyServer.service.UserService;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateData;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * @author Coaixy
 * @createTime 2024-10-18
 * @packageName fun.upedu.jhc.SunnyServer.common
 **/

@Slf4j
@Component
@AllArgsConstructor
public class AutoPush {

    private final WxMpService wxService;
    @Resource
    private UserService userService;
    @Resource
    private MenuUtils menuUtils;

//    @Scheduled(cron = "0 0 12,19 * * ?")
    @Async
    public void push() {
        List<User> users = userService.getPushList();
        boolean morning = LocalDateTime.now().getHour() < 14;
        log.info("当前时间: {} 是否为早上: {}", LocalDateTime.now().getHour(), morning);
        log.info("需要推送的数量: {}", users.size());
        for (int i = 0; i < users.size(); i++) {
            User user = users.get(i);
            int finalI = i;
            CompletableFuture.runAsync(() -> {
                try {
                    Thread.sleep(1000L * 10 * finalI);
                    log.info("正在检测{}个: {}", finalI, user.getOpenId());
                    WxMpTemplateMessage template = generateTemplate(user.getOpenId(), morning);
                    if (template != null) {
                        log.info("\n开始推送序号{}: {}", finalI, user.getOpenId());
                        wxService.getTemplateMsgService().sendTemplateMsg(template);
                    }
                } catch (Exception e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(e);
                }
            });
        }
    }

    private WxMpTemplateMessage generateTemplate(String openid, boolean morning) throws IOException {
        var template = new WxMpTemplateMessage();
        template.setToUser(openid);
        template.setTemplateId("HH7K7v-hgS_2tsFj5onhnRa9WyzNILtOExmwNmNrljI");

        LocalDate today = LocalDate.now();
        String todayStr = today.format(DateTimeFormatter.ofPattern("yyyy年M月d日"));

        User user = userService.getByOpenId(openid);
        if (user == null) {
            return null;
        }

        RunDataUtil.RunnerResult runnerResult = menuUtils.fetchRunnerResult(user);
        if (runnerResult == null || !runnerResult.status()) {
            return null;
        }
        /**
         * 运动时间
         * {{time2.DATA}}
         * 数据来源
         * {{thing1.DATA}}
         * 运动距离
         * {{thing3.DATA}}
         * 时长配速
         * {{thing4.DATA}}
         * 审核结果
         * {{thing5.DATA}}
         */
        boolean success = false;
        for (var runnerData : runnerResult.runnerDataList()) {
            if (todayStr.equalsIgnoreCase(runnerData.getRunnerTime())) {
                String period = morning ? "上午" : "下午";
                if (period.equalsIgnoreCase(runnerData.getRunnerPeriod())) {
                    success = true;
                    template.addData(new WxMpTemplateData("time2", runnerData.getRunnerTime()));
                    template.addData(new WxMpTemplateData("thing1", runnerData.getRunnerPeriod()));
                    template.addData(new WxMpTemplateData("thing3", runnerData.getRunnerMileage()));
                    template.addData(new WxMpTemplateData("thing4", runnerData.getRunnerSpeed()));
                    template.addData(new WxMpTemplateData("thing5", Objects.equals(runnerData.getOk(), "✔") ? "审核通过" : "审核未通过"));
                    break;
                }
            }
        }
        template.setUrl("http://yuedong-site.diviner.fun/today?uid=" + openid + "&sign=" + userService.salt(openid));
        if (success) {
            return template;
        } else {
            return null;
        }
    }
}