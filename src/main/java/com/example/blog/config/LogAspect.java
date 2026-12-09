package com.example.blog.config;

import com.example.blog.entity.Post;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;
import java.util.UUID;

/**
 * 日志切面：统一记录「请求」与「数据库操作」。
 *
 * <p>每个请求会分配一个 8 位追踪号（MDC.reqId），同一请求产生的所有日志都会带上它，
 * 方便在日志里把「一次请求」的入口、数据库访问和异常串起来。</p>
 */
@Aspect
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LogAspect {

    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);

    /** 追踪号在 MDC 中的键名，需与 logback 日志格式里的 %X{reqId} 一致。 */
    private static final String TRACE_KEY = "reqId";

    /** 参数、结果在日志里最多保留的字符数，避免整篇富文本刷屏。 */
    private static final int MAX_TEXT_LENGTH = 160;

    /** 数据库操作超过该毫秒数时，升级为 WARN 日志。 */
    private static final long SLOW_SQL_MS = 300L;

    @Pointcut("execution(* com.example.blog.controller..*(..))")
    public void controllerLayer() {
    }

    @Pointcut("execution(* com.example.blog.repository..*(..))")
    public void repositoryLayer() {
    }

    /**
     * 控制器切面：记录请求入口、耗时、返回值和异常。
     */
    @Around("controllerLayer()")
    public Object logController(ProceedingJoinPoint joinPoint) throws Throwable {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        boolean ownsTrace = MDC.get(TRACE_KEY) == null;
        if (ownsTrace) {
            MDC.put(TRACE_KEY, UUID.randomUUID().toString().replace("-", "").substring(0, 8));
        }

        String target = joinPoint.getSignature().toShortString();
        String request = describeRequest(attributes);
        log.info("请求进入 {} -> {}{}", request, target, describeArgs(joinPoint.getArgs()));

        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            log.info("请求完成 {} -> {} | 耗时 {}ms | 返回 {}",
                    request, target, System.currentTimeMillis() - start, describeResult(result));
            return result;
        } catch (ResponseStatusException ex) {
            HttpStatus status = ex.getStatus();
            log.warn("请求异常 {} -> {} | 状态 {} | {}",
                    request, target, status.value(), ex.getReason());
            throw ex;
        } catch (Throwable ex) {
            log.error("请求失败 {} -> {} | 耗时 {}ms | {}",
                    request, target, System.currentTimeMillis() - start, ex.toString(), ex);
            throw ex;
        } finally {
            if (ownsTrace) {
                MDC.remove(TRACE_KEY);
            }
        }
    }

    /**
     * 仓储切面：记录每次数据库操作的方法、参数、耗时和返回结果。
     * 超过 {@link #SLOW_SQL_MS} 毫秒的操作会以 WARN 级别输出，便于排查慢查询。
     */
    @Around("repositoryLayer()")
    public Object logRepository(ProceedingJoinPoint joinPoint) throws Throwable {
        String target = joinPoint.getSignature().toShortString();
        log.debug("数据库操作开始 {}{}", target, describeArgs(joinPoint.getArgs()));

        long start = System.nanoTime();
        try {
            Object result = joinPoint.proceed();
            long cost = (System.nanoTime() - start) / 1_000_000L;
            if (cost >= SLOW_SQL_MS) {
                log.warn("数据库操作较慢 {} | 耗时 {}ms | 返回 {}", target, cost, describeResult(result));
            } else {
                log.debug("数据库操作完成 {} | 耗时 {}ms | 返回 {}", target, cost, describeResult(result));
            }
            return result;
        } catch (Throwable ex) {
            long cost = (System.nanoTime() - start) / 1_000_000L;
            log.error("数据库操作失败 {} | 耗时 {}ms | {}", target, cost, ex.toString(), ex);
            throw ex;
        }
    }

    private String describeRequest(ServletRequestAttributes attributes) {
        if (attributes == null || attributes.getRequest() == null) {
            return "-";
        }
        return attributes.getRequest().getMethod() + " " + attributes.getRequest().getRequestURI();
    }

    private String describeArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return "";
        }
        StringBuilder builder = new StringBuilder(" | 参数[");
        for (int i = 0; i < args.length; i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(brief(args[i]));
        }
        return builder.append(']').toString();
    }

    private String brief(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Post) {
            Post post = (Post) value;
            return "Post{id=" + post.getId() + ", title=" + quote(post.getTitle())
                    + ", contentLength=" + (post.getContent() == null ? 0 : post.getContent().length()) + "}";
        }
        if (value instanceof Pageable) {
            Pageable pageable = (Pageable) value;
            return "PageRequest{page=" + pageable.getPageNumber() + ", size=" + pageable.getPageSize() + "}";
        }
        if (value instanceof CharSequence) {
            return quote(value.toString());
        }
        if (value instanceof Model) {
            return "Model";
        }
        if (value instanceof BindingResult) {
            return "BindingResult{errors=" + ((BindingResult) value).getErrorCount() + "}";
        }
        if (value instanceof RedirectAttributes) {
            return "RedirectAttributes";
        }
        return String.valueOf(value);
    }

    private String describeResult(Object result) {
        if (result == null) {
            return "null";
        }
        if (result instanceof Post) {
            Post post = (Post) result;
            return "Post{id=" + post.getId() + ", title=" + quote(post.getTitle()) + "}";
        }
        if (result instanceof Page) {
            Page<?> page = (Page<?>) result;
            return "Page{total=" + page.getTotalElements() + ", page=" + page.getNumber()
                    + ", size=" + page.getNumberOfElements() + "}";
        }
        if (result instanceof Collection) {
            return "Collection{size=" + ((Collection<?>) result).size() + "}";
        }
        if (result instanceof Number || result instanceof Boolean) {
            return String.valueOf(result);
        }
        if (result instanceof CharSequence) {
            return quote(result.toString());
        }
        return String.valueOf(result);
    }

    private String quote(String text) {
        if (text == null) {
            return "null";
        }
        String flat = text.replaceAll("\\s+", " ").trim();
        if (flat.length() > MAX_TEXT_LENGTH) {
            flat = flat.substring(0, MAX_TEXT_LENGTH) + "…";
        }
        return "\"" + flat + "\"";
    }
}
