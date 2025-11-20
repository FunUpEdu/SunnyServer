package fun.upedu.jhc.SunnyServer.common.utils;

import fun.upedu.jhc.SunnyServer.entity.RunnerData;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;


import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class RunDataUtil {
    private final String url = "https://jhc.sunnysport.org.cn/";
    private String vrf;
    private String username;
    private String password;
    private String session;
    private CloseableHttpClient httpClient;

    public static final RunDataUtil instance = new RunDataUtil();

    public record RunnerResult(List<RunnerData> runnerDataList, boolean status) {
    }

    private RunDataUtil() {
        this.vrf = "";
        this.username = "";
        this.password = "";
        this.session = "";
    }

    private void setData(String username, String password) {
        this.username = username;
        this.password = password;
    }

    private void getSession() throws IOException {
        HttpPost httpPost = new HttpPost("https://jhc.sunnysport.org.cn/login/");
        httpPost.setHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/89.0.4389.90 Safari/537.36");
        httpPost.setHeader("Content-Type", "application/x-www-form-urlencoded");
        httpPost.setHeader("Cookie", "sessionid=" + this.session);

        String requestBody = "vrf=" + this.vrf +
                "&username=" + this.username +
                "&password=" + this.password +
                "&userType=person" +
                "&agency=" + "体育部"; // Make sure to encode this properly if needed

        httpPost.setEntity(new StringEntity(requestBody));

        try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
            if (response.containsHeader("set-cookie")) {
                String cookie = response.getFirstHeader("set-cookie").getValue();
                this.session = cookie.split(";")[0].split("=")[1];
            }
        }
    }

    private void getSessionBefore() throws IOException {
        HttpGet httpGet = new HttpGet("https://jhc.sunnysport.org.cn/login/");
        httpGet.setHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/89.0.4389.90 Safari/537.36");

        try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
            String cookie = response.getFirstHeader("set-cookie").getValue();
            this.session = cookie.split(";")[0].split("=")[1];

            String responseBody = EntityUtils.toString(response.getEntity());
            Document doc = Jsoup.parse(responseBody);
            Element inputElement = doc.selectFirst("input[name=vrf]");
            this.vrf = inputElement.attr("value");
        }
    }

    private RunnerResult getSunnyList() throws IOException {
        boolean status = false;
        HttpGet httpGet = new HttpGet("https://jhc.sunnysport.org.cn/runner/achievements.html");
        httpGet.setHeader("Cookie", "sessionid=" + this.session);

        CloseableHttpResponse response = httpClient.execute(httpGet);
        List<RunnerData> dataList = new ArrayList<>();

        try {
            String responseBody = EntityUtils.toString(response.getEntity());
            Document doc = Jsoup.parse(responseBody);
            Elements tableRows = doc.select("tr");

            for (Element row : tableRows) {
                status = true;
                Elements cells = row.select("td");
                if (cells.size() >= 5) { // Ensure each row has at least 5 cells
                    String runnerTime = "";
                    String runnerMileage = "";
                    String runnerSpeed = "";
                    String runnerPeriod = "";
                    boolean isOk = false;

                    for (int i = 0; i < cells.size(); i++) {
                        Element cell = cells.get(i);
                        String text = cell.text();

                        if (text.contains("年")) {
                            runnerTime = text;
                        } else if (text.contains("午")) {
                            runnerPeriod = text;
                        } else if (text.contains("m") && !text.contains("m/s")) {
                            runnerMileage = text.split("m")[0].trim();
                        } else if (text.contains("m/s")) {
                            runnerSpeed = text.split("m/s")[0].trim();
                        } else if (i == cells.size() - 2) { // Check the second last cell for glyphicon class
                            // Updated selector to match classes containing 'glyphicon-ok' or 'glyphicon-remove'
                            if (!cell.select("span[class*=glyphicon glyphicon-ok]").isEmpty()) {
                                isOk = true;
                            }
                        }
                    }
                    dataList.add(new RunnerData(runnerTime, runnerMileage, runnerSpeed, runnerPeriod, isOk ? "✔" : "❌"));
                }
            }
        } finally {
            response.close();
        }
        return new RunnerResult(dataList, status);
    }


    public RunnerResult getResult(String username, String password) throws IOException {
        this.httpClient = HttpClients.createDefault();
        setData(username, password);
        getSessionBefore();
        getSession();
        return getSunnyList();
    }
}

