package demo.controller;

import demo.entity.Student;
import demo.service.StudentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * 学生管理接口。@RestController 将返回的对象写入响应体，默认使用 JSON。
 * @RequestMapping 定义公共路径，方法上的路径会接在它后面。
 * POST 和 PUT 请求请设置 Content-Type 为 application/json。
 */
@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentService service;

    // Spring 通过构造方法注入业务层对象，调用接口时无需传入 service。
    public StudentController(StudentService service) {
        this.service = service;
    }

    /**
     * 新增和修改共用的请求体。@RequestBody 将 JSON 转成这个对象，@Valid 触发校验。
     * 校验发生在业务层去除首尾空白之前，校验失败返回 HTTP 400。
     *
     * @param name 学生姓名，@NotBlank 要求必填且不能全为空白，@Size 限制长度最多为 64。
     */
    public record StudentRequest(@NotBlank @Size(max = 64) String name) {}

    /**
     * POST /api/students 新增学生。数据库自动生成主键，无需传 id。
     *
     * @param request JSON 请求体，例如 {@code {"name":"小明"}}。request.name() 读取姓名。
     * @return HTTP 201，返回新建的学生，例如 {@code {"id":1,"name":"小明"}}。
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Student create(@Valid @RequestBody StudentRequest request) {
        return service.create(request.name());
    }

    /**
     * GET /api/students 查询全部学生，无需传参。
     *
     * @return HTTP 200，返回学生数组。没有记录时返回空数组 {@code []}。
     */
    @GetMapping
    public List<Student> list() {
        return service.list();
    }

    /**
     * GET /api/students/1 查询编号为 1 的学生，无需请求体。
     *
     * @param id @PathVariable 从路径中的 {id} 读取学生编号并转为 long，格式错误返回 HTTP 400。
     * @return HTTP 200，返回学生对象。学生不存在时返回 HTTP 404。
     */
    @GetMapping("/{id}")
    public Student get(@PathVariable long id) {
        return service.get(id);
    }

    /**
     * PUT /api/students/1 修改编号为 1 的学生姓名。
     *
     * @param id 从 URL 路径读取的学生编号，用于确定修改哪条记录。
     * @param request JSON 请求体，例如 {@code {"name":"小红"}}，只需提供新姓名。
     * @return HTTP 200，返回修改后的学生对象。学生不存在时返回 HTTP 404。
     */
    @PutMapping("/{id}")
    public Student update(@PathVariable long id, @Valid @RequestBody StudentRequest request) {
        return service.update(id, request.name());
    }

    /**
     * DELETE /api/students/1 删除编号为 1 的学生，无需请求体。
     * 删除成功返回 HTTP 204，响应体为空。学生不存在时返回 HTTP 404。
     *
     * @param id 从 URL 路径读取的待删除学生编号。
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }

    /**
     * Spring 在本控制器抛出 NoSuchElementException 时调用此方法，客户端无需单独请求。
     *
     * @param exception 业务层抛出的异常，包含学生不存在的提示信息。
     * @return HTTP 404，响应体为 {@code {"message":"学生不存在"}}。
     */
    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> notFound(NoSuchElementException exception) {
        return Map.of("message", exception.getMessage());
    }
}
