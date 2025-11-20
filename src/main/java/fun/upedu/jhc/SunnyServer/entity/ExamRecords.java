package fun.upedu.jhc.SunnyServer.entity;

import lombok.Data;

@Data
public class ExamRecords {
    private String time;
    private String finalScore;
    private ExamData examData;
}
