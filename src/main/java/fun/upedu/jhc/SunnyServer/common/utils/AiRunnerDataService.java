package fun.upedu.jhc.SunnyServer.common.utils;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import fun.upedu.jhc.SunnyServer.entity.RunnerData;
import fun.upedu.jhc.SunnyServer.entity.User;
import fun.upedu.jhc.SunnyServer.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.function.Function;

import org.springframework.ai.model.function.FunctionCallbackWrapper;
import org.springframework.ai.model.function.FunctionCallback;


/**
 * @author Coaixy
 * @createTime 2024-10-21
 * @packageName fun.upedu.jhc.SunnyServer.common.utils
 **/
@Component
public class AiRunnerDataService implements Function<AiRunnerDataService.Request, AiRunnerDataService.Response> {


    @Resource
    private UserService userService;
    @Resource
    private MenuUtils menuUtils;


    @Override
    public Response apply(Request request) {
        String openId = request.openId;
        User user = userService.getByOpenId(openId);
        if (user == null) {
            return new Response("数据获取失败");
        }
        try {
            RunDataUtil.RunnerResult result = RunDataUtil.instance.getResult(user.getUsername(), user.getPassword());
            if (result.status()) {
                return new Response(menuUtils.formatRunData(user, result));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return new Response("数据获取失败");
    }
    @JsonClassDescription("根据openId获取阳光长跑数据")
    public record Request(@JsonProperty(required = true, value = "openId")@JsonPropertyDescription("openId") String openId) {
    }

    public record Response(String data) {
    }

}
