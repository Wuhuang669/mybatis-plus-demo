package demo.service;

import demo.entity.Student;
import demo.mapper.StudentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class StudentService {
    private final StudentMapper mapper;

    public StudentService(StudentMapper mapper) {
        this.mapper = mapper;
    }

    public List<Student> list() {
        return mapper.selectList(null);
    }

    public Student get(long id) {
        Student student = mapper.selectById(id);
        if (student == null) {
            throw new NoSuchElementException("学生不存在");
        }
        return student;
    }

    @Transactional
    public Student create(String name) {
        Student student = new Student();
        student.name = name.strip();
        mapper.insert(student); // MyBatis-Plus 将数据库生成的主键回填到 id
        return student;
    }

    @Transactional
    public Student update(long id, String name) {
        Student student = get(id);
        student.name = name.strip();
        mapper.updateById(student);
        return student;
    }

    public void delete(long id) {
        if (mapper.deleteById(id) == 0) {
            throw new NoSuchElementException("学生不存在");
        }
    }
}
