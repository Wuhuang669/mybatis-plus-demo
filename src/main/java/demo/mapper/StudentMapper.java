package demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import demo.entity.Student;
import org.apache.ibatis.annotations.Mapper;

// 继承后即可使用通用增删改查方法。
@Mapper
public interface StudentMapper extends BaseMapper<Student> {
}
