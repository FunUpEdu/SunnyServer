package fun.upedu.jhc.SunnyServer;

import fun.upedu.jhc.SunnyServer.common.utils.MenuUtils;
import fun.upedu.jhc.SunnyServer.common.utils.RunDataUtil;
import fun.upedu.jhc.SunnyServer.entity.RunnerData;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.List;

@SpringBootTest
@Slf4j
public class TestGetRunData {
    @Autowired
    private MenuUtils menuUtils;

    @Test
    public void GetRunData() throws IOException {
//        String username = "202310107560004";
//        String password = "202310107560004";
//        menuUtils.getTodayRunData("olcXK6KetDjFAB-4Z-L9MetXLdFI");
    }
}
