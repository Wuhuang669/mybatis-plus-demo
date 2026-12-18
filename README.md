# MyBatis-Plus 本地 CRUD

用 JDK 17 在 IDEA 打开本目录的 pom.xml，加载 Maven 依赖，运行 demo.CrudDemo.main。工作目录选项目根目录。默认自动创建 H2 内存数据库 和 demo_student 表，无需启动数据库服务。

也可在安装了 Maven 的终端执行

```powershell
mvn compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java "-Dexec.mainClass=demo.CrudDemo"
```

先看 Student.java 的表名和自增主键，再看 StudentMapper.java 继承的 BaseMapper，最后在 CrudDemo.java 的 insert 处打断点，逐步执行。

| Java 调用 | 观察结果 |
| --- | --- |
| insert(student) | 插入小明，自动回填 id |
| selectById(student.id) | 查到小明 |
| updateById(found) | 改名后重新查到小红 |
| deleteById(student.id) | 再查返回 null |

控制台打印 SQL 和参数。看到 CRUD OK 表示检查通过并提交。本轮记录已删除，默认 H2 内存库随连接关闭释放。SLF4J 没有日志实现时会提示警告，SQL 使用 StdOutImpl 输出。

## 可选的本机 MySQL

在本机 127.0.0.1 端口 3306 的 MySQL 中执行一次

```sql
CREATE DATABASE IF NOT EXISTS mp_demo CHARACTER SET utf8mb4;
```

在 IDEA 的 Run → Edit Configurations 中选择 CrudDemo，把 Program arguments 设为 mysql，在 Environment variables 中分别设置 DB_USER 和 DB_PASSWORD。账号需要该库的建表和增删改查权限。不要提交账号密码。清空程序参数即可切回 H2。

## 发布到 GitHub

在 GitHub 新建空仓库 mybatis-plus-demo，跳过 README、许可证和 .gitignore 的初始化。在本目录运行以下命令，将 YOUR_NAME 替换为你的 GitHub 用户名。

```powershell
git init -b main
git add .gitignore README.md pom.xml src
git status --short
git commit -m "Add local MyBatis-Plus CRUD demo"
git remote add origin https://github.com/YOUR_NAME/mybatis-plus-demo.git
git push -u origin main
```

首次推送按 Git 的提示登录 GitHub。提交前确认没有 data、target 或本机凭据。

