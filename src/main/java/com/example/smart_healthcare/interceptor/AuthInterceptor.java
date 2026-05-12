package com.example.smart_healthcare.interceptor;

import com.example.smart_healthcare.enums.Role;
import com.example.smart_healthcare.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        HttpSession session = request.getSession(false);
        String uri = request.getRequestURI();

        // Cho phép truy cập các route công khai
        if (isPublicUri(uri)) {
            return true;
        }

        // Chưa đăng nhập -> redirect login
        if (session == null || session.getAttribute("loggedInUser") == null) {
            response.sendRedirect("/auth/login");
            return false;
        }

        User user = (User) session.getAttribute("loggedInUser");

        // CORE-02: Kiểm soát truy cập theo role
        if (uri.startsWith("/doctor") && user.getRole() != Role.DOCTOR) {
            response.sendRedirect("/access-denied");
            return false;
        }

        if (uri.startsWith("/admin") && user.getRole() != Role.ADMIN) {
            response.sendRedirect("/access-denied");
            return false;
        }

        if (uri.startsWith("/patient") && user.getRole() != Role.PATIENT) {
            response.sendRedirect("/access-denied");
            return false;
        }

        return true;
    }

    // Các URI không cần đăng nhập
    private boolean isPublicUri(String uri) {
        return uri.startsWith("/auth")
                || uri.startsWith("/css")
                || uri.startsWith("/js")
                || uri.startsWith("/images")
                || uri.equals("/")
                || uri.equals("/access-denied");
    }
}