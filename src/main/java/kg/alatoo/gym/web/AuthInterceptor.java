package kg.alatoo.gym.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

/** Simple session based access control: /admin/** needs the admin password, /customer/** needs a member id. */
public class AuthInterceptor implements HandlerInterceptor {
    public static final String ADMIN = "admin";
    public static final String MEMBER_ID = "memberId";

    private static final Set<String> PUBLIC = Set.of("/admin/login", "/customer/login", "/customer/signup");

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String path = request.getRequestURI();
        if (PUBLIC.contains(path)) return true;
        HttpSession session = request.getSession(false);
        if (path.startsWith("/admin")) {
            if (session != null && Boolean.TRUE.equals(session.getAttribute(ADMIN))) return true;
            response.sendRedirect("/admin/login");
            return false;
        }
        if (path.startsWith("/customer")) {
            if (session != null && session.getAttribute(MEMBER_ID) != null) return true;
            response.sendRedirect("/customer/login");
            return false;
        }
        return true;
    }
}
