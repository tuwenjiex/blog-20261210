package com.example.blog.config;

import com.example.blog.entity.Post;
import com.example.blog.repository.PostRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 首次启动时写入几篇示例文章，方便直接看到页面效果。
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final PostRepository postRepository;

    public DataInitializer(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Override
    public void run(String... args) {
        if (postRepository.count() > 0) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        Post spring = new Post();
        spring.setTitle("用 Spring Boot 搭建个人博客的完整思路");
        spring.setSummary("从数据模型、路由设计到页面渲染，梳理一个博客系统的最小实现。");
        spring.setAuthor("博主");
        spring.setCategory("后端开发");
        spring.setTags("Spring Boot,Java,博客");
        spring.setContent("<p>搭建一个博客系统，本质上是在做三件事：<strong>存数据</strong>、<strong>写页面</strong>、"
                + "<strong>把两者连起来</strong>。这篇文章记录我用 Spring Boot 实现博客的完整思路。</p>"
                + "<h2>一、数据模型</h2>"
                + "<p>博客最核心的对象是文章。标题、正文、作者、分类、标签和时间，基本就够用了。</p>"
                + "<blockquote>先把模型想清楚，再写页面，后面的工作会顺利很多。</blockquote>"
                + "<h2>二、技术选型</h2>"
                + "<ul><li>后端：Spring Boot + Spring Data JPA</li>"
                + "<li>数据库：MySQL 8</li>"
                + "<li>模板引擎：Thymeleaf</li>"
                + "<li>富文本编辑器：wangEditor</li></ul>"
                + "<h2>三、核心路由</h2>"
                + "<pre><code>GET  /posts             文章列表\n"
                + "GET  /posts/{id}        文章详情\n"
                + "GET  /posts/new         写文章\n"
                + "POST /posts             保存文章\n"
                + "GET  /posts/{id}/edit   编辑文章\n"
                + "POST /posts/{id}        更新文章\n"
                + "POST /posts/{id}/delete 删除文章</code></pre>"
                + "<p>把路由设计好，控制器就只是薄薄的一层胶水。</p>"
                + "<h2>四、内容安全</h2>"
                + "<p>富文本内容最终会以 HTML 形式渲染，保存前用 jsoup 清洗掉脚本和危险属性，"
                + "既能保留排版，又能避免 XSS。</p>");
        spring.setViews(128L);
        spring.setCreatedAt(now.minusDays(9));
        spring.setUpdatedAt(now.minusDays(9));

        Post mysql = new Post();
        mysql.setTitle("MySQL 8 在 Windows 上的安装与配置笔记");
        mysql.setSummary("记录 MySQL 8.4 的安装、初始化、开机自启与常用命令。");
        mysql.setAuthor("博主");
        mysql.setCategory("数据库");
        mysql.setTags("MySQL,Windows,环境配置");
        mysql.setContent("<p>在 Windows 上安装 MySQL，推荐直接使用官方的 ZIP 压缩包，解压后手动初始化，"
                + "目录结构清晰，也方便以后迁移。</p>"
                + "<h2>初始化数据目录</h2>"
                + "<pre><code>mysqld --initialize-insecure --console</code></pre>"
                + "<p>首次初始化后 root 用户没有密码，登录后应立即设置：</p>"
                + "<pre><code>ALTER USER 'root'@'localhost' IDENTIFIED BY 'root';</code></pre>"
                + "<h2>常用命令</h2>"
                + "<ul><li><code>mysql -u root -p</code>：登录数据库</li>"
                + "<li><code>SHOW DATABASES;</code>：查看所有数据库</li>"
                + "<li><code>SHOW CREATE TABLE post;</code>：查看建表语句</li></ul>"
                + "<blockquote>本地开发可以用简单密码，部署到公网前一定要改成强密码。</blockquote>");
        mysql.setViews(96L);
        mysql.setCreatedAt(now.minusDays(6));
        mysql.setUpdatedAt(now.minusDays(6));

        Post editor = new Post();
        editor.setTitle("wangEditor 富文本编辑器快速上手");
        editor.setSummary("几分钟接入 wangEditor 5，让博客支持标题、列表、代码块和图片。");
        editor.setAuthor("博主");
        editor.setCategory("前端");
        editor.setTags("wangEditor,富文本,JavaScript");
        editor.setContent("<p>wangEditor 是一款轻量的开源富文本编辑器，中文文档完善，接入成本很低。</p>"
                + "<h2>引入资源</h2>"
                + "<pre><code>&lt;link rel=\"stylesheet\" href=\"/vendor/wangeditor/style.css\"&gt;\n"
                + "&lt;script src=\"/vendor/wangeditor/index.js\"&gt;&lt;/script&gt;</code></pre>"
                + "<h2>创建编辑器</h2>"
                + "<pre><code>const editor = wangEditor.createEditor({\n"
                + "  selector: '#editor-content',\n"
                + "  html: '&lt;p&gt;开始写点什么吧…&lt;/p&gt;',\n"
                + "  config: {\n"
                + "    placeholder: '请输入正文…',\n"
                + "    onChange(ed) { input.value = ed.getHtml(); }\n"
                + "  }\n"
                + "});</code></pre>"
                + "<p>编辑器输出的内容就是标准的 HTML，可以直接存库，也可以在详情页渲染。</p>"
                + "<blockquote>记得在保存前做一次 HTML 清洗，避免脚本注入。</blockquote>");
        editor.setViews(75L);
        editor.setCreatedAt(now.minusDays(3));
        editor.setUpdatedAt(now.minusDays(3));

        Post life = new Post();
        life.setTitle("写给自己的 2026 年度计划");
        life.setSummary("少一点焦虑，多一点具体的行动。");
        life.setAuthor("博主");
        life.setCategory("生活随笔");
        life.setTags("年度计划,生活");
        life.setContent("<p>过去一年最大的感受是：计划不必宏大，但一定要具体。</p>"
                + "<h2>三件想坚持的事</h2>"
                + "<ol><li>每周写一篇博客，记录学到的东西；</li>"
                + "<li>每周运动三次，哪怕只是快走；</li>"
                + "<li>每天读二十页书，少刷一点短视频。</li></ol>"
                + "<h2>想学的新东西</h2>"
                + "<ul><li>把 Java 并发再系统梳理一遍；</li>"
                + "<li>学一点前端框架，能独立写完一个页面；</li>"
                + "<li>尝试用 Docker 部署自己的项目。</li></ul>"
                + "<blockquote>慢慢来，比较快。</blockquote>");
        life.setViews(42L);
        life.setCreatedAt(now.minusDays(1));
        life.setUpdatedAt(now.minusDays(1));

        List<Post> posts = Arrays.asList(spring, mysql, editor, life);
        postRepository.saveAll(posts);
    }
}
