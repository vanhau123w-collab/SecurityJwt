package LapTrinhWeb.Thymeleaf.interceptor;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class RoleInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String requestURI = request.getRequestURI();
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Nếu chưa login
        if (authentication == null || !authentication.isAuthenticated()) {
            response.sendRedirect("/login");
            return false;
        }

        // Lấy role của user
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        boolean isUser = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_USER"));

        // Kiểm tra quyền vào các trang ADMIN
        if (requestURI.startsWith("/categories") || requestURI.startsWith("/users")) {
            if (!isAdmin) {
                response.sendRedirect("/user-home");
                return false;
            }
        }

        // Kiểm tra quyền vào trang USER
        if (requestURI.startsWith("/user-home")) {
            if (!isUser && !isAdmin) {
                response.sendRedirect("/login");
                return false;
            }
        }

        // Kiểm tra quyền vào trang ADMIN HOME
        if (requestURI.startsWith("/admin-home")) {
            if (!isAdmin) {
                response.sendRedirect("/user-home");
                return false;
            }
        }

        return true;
    }
}
