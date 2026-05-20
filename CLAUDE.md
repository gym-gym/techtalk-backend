# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

TechTalk 技术社区后端系统，基于 Spring Boot 3.2.5 + Java 17，使用 MyBatis-Plus 作为 ORM，MySQL 存储，Redis 用于限流和点赞缓存。

## 构建与运行

```bash
# 编译
mvn clean compile -f techtalk/pom.xml

# 运行（默认 8080 端口，application.yml 中配置）
mvn spring-boot:run -f techtalk/pom.xml

# 打包
mvn clean package -f techtalk/pom.xml -DskipTests
```

数据库初始化脚本在 `sql/init.sql`，运行前需先执行该脚本创建库表和初始分类数据。

环境敏感配置（如 dev 环境的数据库连接）放在 `src/main/resources/application-dev.yml`，该文件已被 .gitignore 排除，需自行创建。

API 文档通过 Knife4j 提供，启动后访问 `/doc.html`。

## 架构

### 分层结构

```
controller → service (接口) → service/impl (实现) → mapper → DB
```

- **Controller** 只做参数接收和结果返回，不包含业务逻辑
- **Service 接口** 定义业务方法，返回 `Result<T>` 或 `Result<PageResult<T>>`
- **ServiceImpl** 包含事务和业务逻辑，使用 MyBatis-Plus 的 LambdaQueryWrapper 进行查询
- **Mapper** 继承 MyBatis-Plus 的 `BaseMapper`，无需写 XML

### 统一响应

`Result<T>` 是统一响应体，包含 `code`/`message`/`data`，成功时 code=200。分页使用 `PageResult<T>`，包含 `records`/`total`/`page`/`pageSize`/`totalPages`。

### 认证与鉴权

- JWT 双 Token 机制：access_token 2 小时过期，refresh_token 7 天过期，配置在 `jwt.*` 下
- `JwtInterceptor` 对所有 `/api/**` 的非 GET 请求进行 Token 校验（注册/登录/刷新/文档路径除外）。GET 请求放行，由 Controller 自行调用 `tryGetUserId()` 解析可选的登录用户
- `@CurrentUser` 注解用于在 Controller 参数中注入当前登录用户 ID，由 `CurrentUserArgumentResolver` 从 Authorization 头解析
- 密码使用 BCrypt 加密，`PasswordEncoder` Bean 定义在 `AppConfig` 中

### 自定义注解与 AOP

| 注解 | 切面 | 功能 |
|------|------|------|
| `@RateLimit(maxRequests, windowSeconds)` | `RateLimitAspect` | 基于 Redis 固定窗口计数限流，超限返回 429 |
| `@OperationLog("描述")` | `OperationLogAspect` | 记录操作人、操作描述和耗时 |

### 点赞与收藏

- `LikeService` 管理文章点赞和评论点赞，使用 `t_user_action` 表持久化 + Redis Set 缓存用户是否已点赞（key: `like:user:{type}:{targetId}`），点赞数冗余在文章/评论表的 `like_count` 字段
- `FavoriteService` 管理文章收藏，只使用 `t_user_action` 表
- `ActionType` 常量类定义行为类型：1=文章点赞, 2=文章收藏, 3=评论点赞

### 评论树形结构

`CommentServiceImpl.getCommentsByArticle` 分页查一级评论，然后批量加载所有子回复，通过 `replyGroup` 按 parent_id 分组组装为两层树形结构（子回复不再嵌套）。已删除的评论（status=1）内容显示为"该评论已被删除"。

### MVP 分页

`MyBatisPlusConfig` 注册了 `PaginationInnerInterceptor`，使用 `Page` 对象进行物理分页。

## 数据库

七张表：`t_user`、`t_category`、`t_tag`、`t_article`、`t_article_tag`、`t_comment`、`t_user_action`。表名和字段名下划线命名，Java 实体使用驼峰，MyBatis-Plus 自动映射。`t_article` 表有 FULLTEXT 索引用于标题和内容搜索。

## 包命名约定

| 包 | 用途 |
|----|------|
| `entity` | 数据库实体，使用 `@TableName` 映射 |
| `dto` | 请求体，使用 `@Valid` 校验 |
| `vo` | 响应体，使用 `@Builder` 构建 |
| `common` | 通用类（Result、PageResult、ActionType） |
| `config` | Spring 配置类 |
| `annotation` | 自定义注解 |
| `aspect` | AOP 切面 |
| `interceptor` | 拦截器 |
| `utils` | 工具类 |
