package demo;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

// 继承后即可使用通用增删改查方法。
public interface StudentMapper extends BaseMapper<Student> {
}
