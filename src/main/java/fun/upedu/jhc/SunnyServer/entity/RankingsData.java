package fun.upedu.jhc.SunnyServer.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RankingsData {

    /**
     * 用户自定义昵称
     */
    private String nickName;

    /**
     * 总次数
     */
    private String totalCount;

    /**
     * 平均速度
     */
    private String averageSpeed;
}
