package fun.upedu.jhc.SunnyServer.entity;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RunnerData {
    private String runnerTime;
    private String runnerMileage;
    private String runnerSpeed;
    private String runnerPeriod;
    private String ok;

    @Override
    public String toString() {
        return "RunnerData{" +
                "runnerTime='" + runnerTime + '\'' +
                ", runnerMileage='" + runnerMileage + '\'' +
                ", runnerSpeed='" + runnerSpeed + '\'' +
                ", runnerPeriod='" + runnerPeriod + '\'' +
                ", ok='" + ok + '\'' +
                '}';
    }
}
