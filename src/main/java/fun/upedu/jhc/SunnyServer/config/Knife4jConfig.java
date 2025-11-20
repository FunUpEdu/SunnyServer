package fun.upedu.jhc.SunnyServer.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author jin
 * @since 2024-10-17
 */
@Configuration
public class Knife4jConfig {
    @Bean
    public OpenAPI springShopOpenApi() {
        return new OpenAPI()
                // 接口文档标题
                .info(new Info().title("SunnyServer")
                        // 接口文档简介
                        .description("SunnyServer接口文档")
                        // 接口文档版本
                        .version("V1.0")
                        // 开发者联系方式
                        .contact(new Contact().name("jin")
                                .email("000000000@qq.com")));

    }

}