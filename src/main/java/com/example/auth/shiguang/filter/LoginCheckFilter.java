package com.example.auth.shiguang.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.util.AntPathMatcher;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter(filterName = "loginCheckFilter", urlPatterns = "/*")
@Slf4j
public class LoginCheckFilter implements Filter {

    public static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String uri = request.getRequestURI();
        log.info("拦截请求 uri = {}", uri);

        String[] urls = new String[]{
                "/admin/employee/login",
                "/admin/employee/logout",
                "/backend/**",
                "/front/**",
                "/favicon.ico",
                "/user/sendCode",
                "/user/login"
        };

        boolean isPass = check(urls, uri);
        if (isPass) {
            log.info("放行：{}", uri);
            filterChain.doFilter(request, response);
            return;
        }

        // 员工登录放行
        if (request.getSession().getAttribute("employee") != null) {
            filterChain.doFilter(request, response);
            return;
        }
        // 如果需要移动端用户登录判断，再加：
        // if (request.getSession().getAttribute("user") != null) {
        //     filterChain.doFilter(request, response);
        //     return;
        // }

        // 未登录返回
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":0,\"msg\":\"NOTLOGIN\"}");
    }

    public boolean check(String[] urls, String uri) {
        for (String pattern : urls) {
            boolean match = PATH_MATCHER.match(pattern, uri);
            log.info("pattern:{}  vs uri:{}  match:{}", pattern, uri, match);
            if (match) {
                return true;
            }
        }
        return false;
    }
}