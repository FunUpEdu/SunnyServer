package fun.upedu.jhc.SunnyServer.entity;

import com.google.gson.Gson;
import lombok.Data;

import java.util.List;

@Data
public class ExamDataVo {
    private String username;
    private String stuName;
    private String className;
    private List<ExamRecords> records;

    @Override
    public String toString() {
        Gson gson = new Gson();
        return gson.toJson(this);
    }
}
