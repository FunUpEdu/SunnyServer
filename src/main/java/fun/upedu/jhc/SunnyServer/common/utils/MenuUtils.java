package fun.upedu.jhc.SunnyServer.common.utils;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import fun.upedu.jhc.SunnyServer.entity.ExamDataVo;
import fun.upedu.jhc.SunnyServer.entity.ExamRecords;
import fun.upedu.jhc.SunnyServer.entity.RunnerData;
import fun.upedu.jhc.SunnyServer.entity.User;
import fun.upedu.jhc.SunnyServer.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class MenuUtils {

    @Resource
    private UserService userService;

    // 获取用户信息
    public User getUserByOpenId(String openId) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("open_id", openId);
        return userService.getOne(queryWrapper);
    }

    // 获取所有跑步数据
    public String getAllRunData(String openId) throws IOException {
        User user = getUserByOpenId(openId);
        if (user != null) {
            RunDataUtil.RunnerResult result = fetchRunnerResult(user);
            return formatRunData(user, result);
        }
        return "数据获取失败";
    }

    // 获取体测数据
    public String getPhysicalData(String openId) throws IOException {
        User user = getUserByOpenId(openId);
        if (user != null) {
            ExamDataVo result = PhysicalUtils.getExamData(user.getUsername());
            StringBuilder response = new StringBuilder();

            response.append("学号：").append(user.getUsername()).append("\n");

            // 只处理最新一次的数据
            if (result != null) {
                response.append("姓名：").append(result.getStuName()).append("\n");
                response.append("班级：").append(result.getClassName()).append("\n\n");

                List<ExamRecords> records = result.getRecords();
                if (records != null && !records.isEmpty()) {
                    ExamRecords latestRecord = records.get(0); // 获取最新的记录
                    if (latestRecord != null) {
                        response.append("🕒 时间:").append(latestRecord.getTime()).append("\n");
                        response.append("📏 身高:").append(latestRecord.getExamData().getHeight()).append("\n");
                        response.append("💨 肺活量:").append(latestRecord.getExamData().getSpirometry()).append("\n");
                        response.append("🏃‍♂️ 50米:").append(latestRecord.getExamData().getM50()).append("\n");
                        response.append("🏅 跳远:").append(latestRecord.getExamData().getLongJump()).append("\n");
                        response.append("🧘‍♀️ 坐位体前屈:").append(latestRecord.getExamData().getSitLong()).append("\n");
                        response.append("🏃 1000米:").append(latestRecord.getExamData().getM1000()).append("\n");
                        response.append("🧘‍♂️ 仰卧起坐:").append(latestRecord.getExamData().getUp()).append("\n\n");
                        response.append("🏆 总分:").append(latestRecord.getFinalScore());
                    } else {
                        response.append("暂无体测数据");
                    }
                } else {
                    response.append("暂无体测数据");
                }
            } else {
                response.append("暂无体测数据");
            }
            // 返回格式化的字符串
            return response.toString();
        }
        return "数据获取失败";
    }


    // 获取今日跑步数据
    public String getTodayRunData(String openId) throws IOException {
        User user = getUserByOpenId(openId);
        if (user != null) {
            RunDataUtil.RunnerResult result = fetchRunnerResult(user);
            return formatTodayRunData(result);
        }
        return "数据获取失败";
    }

    public RunDataUtil.RunnerResult fetchRunnerResult(User user) throws IOException {
        RunDataUtil runDataUtil = RunDataUtil.instance;
        return runDataUtil.getResult(user.getUsername(), user.getPassword());
    }

    // 格式化今日数据
    public String formatTodayRunData(RunDataUtil.RunnerResult result) {
        StringBuilder formattedResult = new StringBuilder();
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy年M月d日");

        boolean isDataAvailable = result.runnerDataList().stream()
                .filter(data -> {
                    String temp = data.getRunnerTime().trim().replaceAll("[^0-9年月日]", "");
                    return LocalDate.parse(
                            temp
                            , formatter).isEqual(today);
                })
                .peek(data -> {
                    String period = data.getRunnerPeriod();
                    String mileage = data.getRunnerMileage();
                    String speed = data.getRunnerSpeed();
                    String ok = data.getOk();

                    formattedResult.append("时间: ").append(data.getRunnerTime()).append(" ").append(period).append("\n")
                            .append("里程: ").append(mileage).append("\n")
                            .append("速度: ").append(speed).append("\n")
                            .append("是否有效: ").append(ok).append("\n");
                })
                .count() > 0;

        return isDataAvailable ? formattedResult.toString() : "今日无数据";
    }

    // 格式化全部数据
    public String formatRunData(User user, RunDataUtil.RunnerResult result) {
        StringBuilder formattedResult = new StringBuilder();
        List<RunnerData> runnerDataList = result.runnerDataList();

        int morningCount = 0;
        int totalCount = 0;
        double totalSpeed = 0;

        for (RunnerData data : runnerDataList) {
            String period = data.getRunnerPeriod();
            String time = data.getRunnerTime();
            String mileage = data.getRunnerMileage();
            String speed = data.getRunnerSpeed();
            String ok = data.getOk();
            if (ok.equals("✔")) {
                totalCount++;
            }
            if (period.equals("上午")) {
                morningCount++;
            }
            totalSpeed += Double.parseDouble(speed);

            formattedResult.append(time).append(" ").append(period).append(" ").append(mileage).append(" ").append(speed).append(ok).append("\n");
        }

        double averageSpeed = !runnerDataList.isEmpty() ? totalSpeed / totalCount : 0;

        // 保留3位小数
        String formattedAverageSpeed = String.format("%.3f", averageSpeed);


        formattedResult.append("\n🏃平均速度:").append(formattedAverageSpeed).append("🏃\n")
                .append("📖总次数:").append(totalCount).append("📖\n")
                .append("📖上午次数:").append(morningCount).append("📖");

        // 更新mysql
        saveRunStatistics(user, totalCount, Double.parseDouble(formattedAverageSpeed));

        return formattedResult.toString();
    }

    public void saveRunStatistics(User user, int totalCount, double averageSpeed) {
        user.setTotalCount(totalCount);
        user.setAverageSpeed(averageSpeed);
        userService.saveOrUpdate(user);
    }
}
