package fun.upedu.jhc.SunnyServer.config;

import fun.upedu.jhc.SunnyServer.common.utils.AiRunnerDataService;
import org.springframework.ai.model.function.FunctionCallback;
import org.springframework.ai.model.function.FunctionCallbackWrapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Function;

/**
 * @author Coaixy
 * @createTime 2024-10-21
 * @packageName fun.upedu.jhc.SunnyServer.config
 **/

@Configuration
public class AiToolsConfig {
    @Bean
    public FunctionCallback runDataFunction() {
        return FunctionCallbackWrapper.builder(new AiRunnerDataService())
                .withName("runData") // (1) function name
                .withDescription("通过openid获取阳光长跑数据") // (2) function description
                .build();
    }
}
