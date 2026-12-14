package cn.group15.labborrow.config;

import cn.group15.labborrow.entity.User;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import cn.group15.labborrow.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginInterceptor implements HandlerInterceptor {
    private final UserMapper userMapper;

    public LoginInterceptor(UserMapper userMapper) { this.userMapper = userMapper; }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        HttpSession session = request.getSession(false);
        Long userId = session == null ? null : (Long) session.getAttribute("userId");
        User user = userId == null ? null : userMapper.findById(userId);
        response.setContentType("application/json;charset=UTF-8");
        if (user == null || !Boolean.TRUE.equals(user.getEnabled())) {
            response.setStatus(401);
            response.getWriter().write("{\"success\":false,\"message\":\"请重新登录\"}");
            return false;
        }
        if (!"GET".equals(request.getMethod()) && !"lab-borrow".equals(request.getHeader("X-Requested-With"))) {
            response.setStatus(403);
            response.getWriter().write("{\"success\":false,\"message\":\"请求来源无效\"}");
            return false;
        }
        request.setAttribute("currentUser", user);
        return true;
    }
}
