package fun.upedu.jhc.SunnyServer.common.utils;

import fun.upedu.jhc.SunnyServer.entity.ExamData;
import fun.upedu.jhc.SunnyServer.entity.ExamDataVo;
import fun.upedu.jhc.SunnyServer.entity.ExamRecords;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class PhysicalUtils {

    public static String getExamContent(String userId) throws IOException {
        URL url = new URL("https://tyxxh.jhc.cn/weixin/Handle/WeiXin.ashx");
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Accept", "*/*");
        connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        connection.setRequestProperty("Referer", "https://tyxxh.jhc.cn/weixin/PHScore.aspx");
        connection.setDoOutput(true);

        String postData = "s1=" + userId + "&s2=WEBPHScore&s3=1";
        connection.getOutputStream().write(postData.getBytes(StandardCharsets.UTF_8));

        if (connection.getResponseCode() == 200) {
            return new String(connection.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } else {
            return null;
        }
    }

    public static ExamDataVo getExamData(String userId) throws IOException {
        String content = getExamContent(userId);
        if (content == null) return null;

        Document doc = Jsoup.parse(content);
        Element alertInfo = doc.selectFirst(".alert-success > strong");
        if (alertInfo == null) return null;

        String[] alertLines = alertInfo.html().split("<br>");
        if (alertLines.length < 4) return null;

        ExamDataVo examDataVo = new ExamDataVo();
        examDataVo.setUsername(userId);
        examDataVo.setStuName(alertLines[2].replace("姓名：", "").trim());
        examDataVo.setClassName(alertLines[3].replace("班级：", "").trim());

        List<ExamRecords> records = new ArrayList<>();
        Elements panelList = doc.select(".panel-info");
        for (Element panel : panelList) {
            String time = panel.select(".panel-heading").text();
            String finalScoreSuccess = panel.select(".alert-success > strong").text().replace("总分：", "").trim();
            String finalScoreDanger = panel.select(".alert-danger > strong").text().replace("总分：", "").trim();

            ExamData data = new ExamData();
            Elements rows = panel.select(".panel-collapse .row");
            for (int line = 0; line < rows.size(); line++) {
                Elements cols = rows.get(line).select(".col-xs-4");
                if (cols.size() < 3) continue;
                String value1 = cols.get(1).text().trim();
                String value2 = cols.get(2).text().trim();

                // 使用正则表达式去除括号及其内容
                value2 = value2.replaceAll("\\（.*?\\）", "").replaceAll("\\(.*?\\)", "").trim();
                //System.out.println(value2);
                String text = value1 + " 得分:" + value2;
                data.setData(line, text);
            }

            ExamRecords record = new ExamRecords();
            record.setTime(time);
            String finalScore = finalScoreSuccess.isEmpty() ? finalScoreDanger : finalScoreSuccess;
            record.setFinalScore(finalScore);
            //System.out.println(finalScore);
            record.setExamData(data);
            records.add(record);
        }

        examDataVo.setRecords(records);
        return examDataVo;
    }

    public static void main(String[] args) {
        try {
            ExamDataVo response = getExamData("202320204690088");
            System.out.println(response);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
