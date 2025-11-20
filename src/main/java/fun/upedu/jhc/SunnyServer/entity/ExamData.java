package fun.upedu.jhc.SunnyServer.entity;

import lombok.Data;

@Data
public class ExamData {
    private String height;
    private String spirometry;
    private String m50;
    private String longJump;
    private String sitLong;
    private String m1000;
    private String up;

    public void setData(int line, String value) {
        switch (line) {
            case 0 -> this.height = value;
            case 1 -> this.spirometry = value;
            case 2 -> this.m50 = value;
            case 3 -> this.longJump = value;
            case 4 -> this.sitLong = value;
            case 5 -> this.m1000 = value;
            case 6 -> this.up = value;
        }
    }

}
