# 学生管理 REST API

默认连接本机 MySQL。先按下方说明建库并配置账号密码，再用 JDK 17 在 IDEA 加载 pom.xml，运行 demo.DemoApplication.main。也可在已设置 DB_USER 和 DB_PASSWORD 的终端中执行以下命令。

```powershell
mvn clean package
java -jar target/mybatis-plus-demo-1.0-SNAPSHOT.jar
```

浏览器打开 http://127.0.0.1:8080/api/students 。首次启动默认返回空数组。

## 三层调用

1. StudentController 接收 JSON，校验姓名非空白且最多 64 个字符，返回 HTTP 状态码。
2. StudentService 处理姓名首尾空格、记录存在性和事务。
3. StudentMapper 继承 MyBatis-Plus 的 BaseMapper，按 Student 上的表名操作 demo_student。控制台可查看 SQL 和参数。

## 切换数据库

配置在 src/main/resources。未指定 active 时加载 application-mysql.yaml，连接 127.0.0.1:3306/mp_demo。启动时执行 schema.sql，仅在表不存在时建表。

要持久化数据，先在本机 MySQL 执行 `CREATE DATABASE IF NOT EXISTS mp_demo CHARACTER SET utf8mb4;`，再检查 application-mysql.yaml 中的地址和库名。账号需有建表和增删改查权限。

在 IDEA 的 DemoApplication 运行配置里填写以下内容。

- 默认无需填写 Program arguments。若之前指定了 local，请清除该设置。仅在临时测试 H2 内存库时使用 `--spring.profiles.active=local`，H2 数据重启清空。
- Environment variables 分别设置 DB_USER 和 DB_PASSWORD，勿提交密码

## PowerShell 验证

```powershell
$url = 'http://127.0.0.1:8080/api/students'
$type = 'application/json; charset=utf-8'
$student = Invoke-RestMethod $url -Method Post -ContentType $type -Body '{"name":"小明"}'
$id = $student.id
Invoke-RestMethod $url
Invoke-RestMethod "$url/$id"
Invoke-RestMethod "$url/$id" -Method Put -ContentType $type -Body '{"name":"小红"}'
Invoke-RestMethod "$url/$id" -Method Delete
```

新增成功返回 201，列表、详情和修改返回 200，删除成功返回 204。姓名无效返回 400，访问不存在的学生返回 404。示例无登录鉴权，仅监听本机。
