package fun.upedu.jhc.SunnyServer.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author Coaixy
 * @createTime 2024-10-21
 * @packageName fun.upedu.jhc.SunnyServer.config
 **/

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Autowired
    private CacheControlInterceptor cacheControlInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(cacheControlInterceptor);
    }
}
