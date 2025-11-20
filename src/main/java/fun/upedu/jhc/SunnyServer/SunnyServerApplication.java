package fun.upedu.jhc.SunnyServer;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication(exclude= {SecurityAutoConfiguration.class})
@EnableTransactionManagement
@EnableScheduling
@EnableAsync
@MapperScan("fun.upedu.jhc.SunnyServer.mapper")
public class SunnyServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(SunnyServerApplication.class, args);
	}

}
