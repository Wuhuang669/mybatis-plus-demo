package demo.entity;

import com.baomidou.mybatisplus.annotation.*;

@TableName("demo_student")
public class Student {
    @TableId(type = IdType.AUTO)
    public Long id;
    public String name;
}
