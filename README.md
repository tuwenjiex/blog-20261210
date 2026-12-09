# 墨记博客（Blog）

一个使用 Spring Boot + Thymeleaf + wangEditor 实现的博客系统，支持富文本编辑、文章发布 / 编辑 / 删除、搜索、分类和分页。

## 一、技术栈

| 技术 | 版本 / 说明 |
| --- | --- |
| Java | 1.8（`C:\Program Files\Java\jdk1.8.0_181`） |
| Spring Boot | 2.7.18 |
| 模板引擎 | Thymeleaf |
| 数据库 | MySQL 8.4（`localhost:3306`） |
| ORM | Spring Data JPA |
| 富文本编辑器 | wangEditor 5（本地静态资源，无需联网） |
| HTML 清洗 | jsoup |
| 构建工具 | Maven 3.9.16（`D:\Maven\apache-maven-3.9.16`） |

## 二、功能

- 文章列表：卡片展示、分类筛选、关键词搜索、分页
- 文章详情：富文本排版展示、阅读量统计
- 写文章 / 编辑文章：wangEditor 富文本编辑器，支持标题、加粗、列表、引用、代码块、链接、图片等
- 删除文章：二次确认
- 自定义 404 / 错误页面
- 首次启动自动创建数据库表并写入 4 篇示例文章

## 三、快速运行

### 1. 确认 MySQL 已启动

```cmd
netstat -ano | findstr :3306
```

如果没有启动，双击 `D:\MySQL\start-mysql.cmd`。

数据库连接信息已写在 `src/main/resources/application.yml`：

```yaml
url: jdbc:mysql://localhost:3306/blog_db?...&createDatabaseIfNotExist=true
username: root
password: root
```

数据库 `blog_db` 不存在时会自动创建，表结构由 JPA 自动创建，无需手动执行 SQL。

### 2. 在 IDEA 中运行

1. 打开 IDEA，`File → Open`，选择目录：

   ```text
   E:\workspace\code\blog
   ```

2. 等待 Maven 依赖下载完成（已配置阿里云仓库）。
3. 确认 Project SDK 为 `1.8`。
4. 打开 `src/main/java/com/example/blog/BlogApplication.java`，点击 `main` 方法旁的绿色三角。

### 3. 命令行运行

```cmd
cd /d E:\workspace\code\blog
mvn spring-boot:run
```

或者打包后运行：

```cmd
mvn -DskipTests package
java -jar target\blog-1.0.0.jar
```

### 4. 访问

<http://localhost:8081>

> 学生管理系统占用了 8080 端口，所以本项目使用 **8081**。如需修改，改 `application.yml` 里的 `server.port`。

## 四、页面与路由

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/posts` | 文章列表（支持 `keyword`、`category`、`page`） |
| GET | `/posts/{id}` | 文章详情（阅读量 +1） |
| GET | `/posts/new` | 写文章页面 |
| POST | `/posts` | 保存新文章 |
| GET | `/posts/{id}/edit` | 编辑文章页面 |
| POST | `/posts/{id}` | 更新文章 |
| POST | `/posts/{id}/delete` | 删除文章 |
| GET | `/api/posts/stats` | 阅读数接口（列表页从详情返回时局部刷新用） |

## 五、目录结构

```text
E:\workspace\code\blog
├─ pom.xml
├─ README.md
├─ src/main/java/com/example/blog
│  ├─ BlogApplication.java              # 启动类
│  ├─ config/DataInitializer.java       # 示例文章初始化
│  ├─ controller/PostController.java    # 页面路由
│  ├─ entity/Post.java                  # 文章实体 + 校验
│  ├─ repository/PostRepository.java    # 数据访问
│  ├─ service/PostService.java          # 业务逻辑
│  └─ util/HtmlHelper.java              # 富文本清洗 / 摘要
├─ src/main/resources
│  ├─ application.yml                   # 端口 / 数据库配置
│  ├─ templates
│  │  ├─ index.html                     # 文章列表
│  │  ├─ fragments/common.html          # 导航 / 页脚片段
│  │  ├─ post/detail.html               # 文章详情
│  │  ├─ post/form.html                 # 新增 / 编辑（富文本）
│  │  ├─ error.html
│  │  └─ error/404.html
│  └─ static
│     ├─ css/style.css                  # 全站样式
│     └─ vendor/wangeditor/             # 富文本编辑器（本地）
└─ target
```

## 六、说明

- 本项目是本地演示项目，**没有登录和权限控制**，任何人都能进入编辑页面。请不要直接部署到公网。
- 富文本内容保存前会经过 jsoup 清洗，移除 `<script>` 等危险内容；详情页使用 `th:utext` 渲染清洗后的 HTML。
- wangEditor 的静态文件已经放在 `static/vendor/wangeditor`，离线也能正常使用。
- 若修改 MySQL 密码，请同步修改 `application.yml` 中的 `spring.datasource.password`。
- test to create PR
