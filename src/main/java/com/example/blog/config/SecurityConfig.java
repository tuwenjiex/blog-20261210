package com.example.blog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeRequests()
                        // 静态资源、上传文件访问、登录页
                        .antMatchers("/css/**", "/vendor/**", "/uploads/**", "/favicon.ico", "/error").permitAll()
                        .antMatchers("/login").permitAll()
                        // 公开阅读：列表、详情、统计接口
                        .antMatchers(HttpMethod.GET, "/", "/posts", "/api/posts/stats").permitAll()
                        // 写作页面需要登录（必须放在 /posts/* 之前，否则 /posts/new 会被当作公开详情）
                        .antMatchers(HttpMethod.GET, "/posts/new", "/posts/*/edit").authenticated()
                        .antMatchers(HttpMethod.GET, "/posts/*").permitAll()
                        // 其余（发布、更新、删除等）都需要登录
                        .anyRequest().authenticated()
                .and()
                .formLogin()
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/posts", true)
                        .failureUrl("/login?error")
                        .permitAll()
                .and()
                .logout()
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/posts?logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .permitAll();

        return http.build();
    }
}
