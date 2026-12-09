package com.example.blog.util;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.safety.Safelist;

import java.util.Locale;

/**
 * 富文本内容处理工具：负责清洗 HTML、提取纯文本、生成摘要。
 */
public final class HtmlHelper {

    private static final Safelist SAFELIST = createSafelist();

    private static Safelist createSafelist() {
        Safelist safelist = Safelist.relaxed()
                .addTags("video", "source")
                .addAttributes(":all", "class", "style")
                .addAttributes("a", "target", "rel")
                .addAttributes("img", "src", "alt", "title", "width", "height")
                .addAttributes("video", "src", "controls", "width", "height", "poster", "preload", "controlslist")
                .addAttributes("source", "src", "type")
                .addProtocols("a", "href", "http", "https", "mailto")
                .preserveRelativeLinks(true);
        // jsoup relaxed() 默认限制 img 的 src 协议，会把 /uploads/... 相对路径清掉；移除后由 sanitize() 二次校验
        safelist.removeProtocols("img", "src", "http", "https");
        return safelist;
    }

    private HtmlHelper() {
    }

    /** 清洗富文本，移除脚本、事件等不安全内容。 */
    public static String sanitize(String html) {
        if (html == null) {
            return "";
        }
        Document.OutputSettings outputSettings = new Document.OutputSettings().prettyPrint(false);
        String clean = Jsoup.clean(html, "", SAFELIST, outputSettings);

        // 二次校验媒体地址：只允许站内相对路径或 http(s)
        Document doc = Jsoup.parseBodyFragment(clean);
        for (Element el : doc.select("[src]")) {
            String src = el.attr("src").trim();
            if (!isSafeMediaSrc(src)) {
                el.removeAttr("src");
            }
        }
        return doc.body().html();
    }

    private static boolean isSafeMediaSrc(String src) {
        if (src.isEmpty()) {
            return false;
        }
        String lower = src.toLowerCase(Locale.ROOT);
        if (lower.startsWith("http://") || lower.startsWith("https://") || lower.startsWith("/")) {
            return true;
        }
        // 允许不带协议的相对路径（如 images/a.png），但拒绝 javascript: data: 等 scheme
        return !lower.startsWith("//") && !lower.contains(":");
    }

    /** 提取富文本中的纯文本。 */
    public static String plainText(String html) {
        if (html == null) {
            return "";
        }
        return Jsoup.parse(html).text().trim();
    }

    /** 截取前 max 个字符作为摘要。 */
    public static String shorten(String text, int max) {
        if (text == null) {
            return "";
        }
        String value = text.trim().replaceAll("\\s+", " ");
        if (value.length() <= max) {
            return value;
        }
        return value.substring(0, max) + "…";
    }
}
