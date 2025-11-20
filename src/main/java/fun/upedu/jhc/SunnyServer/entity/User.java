package fun.upedu.jhc.SunnyServer.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 *
 * </p>
 *
 * @author jin
 * @since 2024-10-17
 */
@Getter
@Setter
@TableName("user")
public class User implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 微信的openid
     */
    @TableField("open_id")
    private String openId;

    /**
     * 学号/登录账号
     */
    @TableField("username")
    private String username;

    /**
     * 密码
     */
    @TableField("password")
    private String password;

    /**
     * 是否开启推送
     */
    @TableField("is_push")
    private String isPush;

    /**
     * 总次数
     */
    @TableField("total_count")
    private Integer totalCount;

    /**
     * 平均速度
     */
    @TableField("average_speed")
    private Double averageSpeed;

    /**
     * 用户自定义昵称
     */
    @TableField("nick_name")
    private String nickName;

    /**
     * 绑定时间
     */
    @TableField(value = "creat_time", fill = FieldFill.INSERT)
    private LocalDateTime creatTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
