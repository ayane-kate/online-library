# 在线图书管理系统

按简历中的技术栈重做的可运行版本：Spring Boot、REST API、MySQL 数据模型，页面使用 HTML5 / CSS3。

本地默认使用 H2（MySQL 兼容模式），不需要单独安装数据库。切换到 MySQL 时使用 `mysql` 配置。

## 运行

在项目目录执行：

```powershell
..\..\.tools\apache-maven-3.9.9\bin\mvn.cmd spring-boot:run
```

如果本机已经安装 Maven，直接 `mvn spring-boot:run`。

打开 http://127.0.0.1:8080 ，演示账号 `demo` / `demo123`。

使用 MySQL 时，先建库 `library`，再执行：

```powershell
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

账号密码写在 `src/main/resources/application-mysql.yml`，默认 `root` / `root`。

## 测试

```powershell
mvn test
```

服务层测试覆盖注册、检索、库存不足、重复借阅、归还回补和借出后禁止删除。
