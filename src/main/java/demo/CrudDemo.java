package demo;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.logging.stdout.StdOutImpl;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;

public class CrudDemo {
    public static void main(String[] args) throws Exception {
        var db = args.length == 0
            ? new UnpooledDataSource("org.h2.Driver", "jdbc:h2:mem:demo;MODE=MySQL", "sa", "")
            : localMySql(args[0]);

        // 独立 Java 程序手动注册数据源和 Mapper，ERP 中由 Spring Boot 装配。
        var config = new MybatisConfiguration(new Environment("local", new JdbcTransactionFactory(), db));
        config.setLogImpl(StdOutImpl.class);
        config.addMapper(StudentMapper.class);
        var factory = new MybatisSqlSessionFactoryBuilder().build(config);

        try (var session = factory.openSession(false)) {
            try (var statement = session.getConnection().createStatement()) {
                statement.execute("""
                    CREATE TABLE IF NOT EXISTS demo_student (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        name VARCHAR(64) NOT NULL
                    )
                    """);
            }
            var mapper = session.getMapper(StudentMapper.class);

            // 增：数据库生成的主键会回填到 student.id。
            var student = new Student();
            student.name = "小明";
            check(mapper.insert(student) == 1 && student.id != null, "新增");

            // 查：按刚生成的主键查询。
            var found = mapper.selectById(student.id);
            check(found != null && "小明".equals(found.name), "查询");

            // 改：按主键更新，再查一次核对结果。
            found.name = "小红";
            check(mapper.updateById(found) == 1, "更新");
            check("小红".equals(mapper.selectById(student.id).name), "更新后查询");

            // 删：只删除本次新增的记录。
            check(mapper.deleteById(student.id) == 1, "删除");
            check(mapper.selectById(student.id) == null, "删除后查询");
            session.commit();
            System.out.println("CRUD OK");
        }
    }

    private static UnpooledDataSource localMySql(String mode) {
        if (!"mysql".equals(mode)) {
            throw new IllegalArgumentException("使用默认 H2 请留空，使用本机 MySQL 请传 mysql");
        }
        return new UnpooledDataSource("com.mysql.cj.jdbc.Driver",
            "jdbc:mysql://127.0.0.1:3306/mp_demo",
            System.getenv("DB_USER"), System.getenv("DB_PASSWORD"));
    }

    private static void check(boolean success, String operation) {
        if (!success) throw new IllegalStateException(operation + "失败");
    }
}

