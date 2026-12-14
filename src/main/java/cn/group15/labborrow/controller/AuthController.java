package cn.group15.labborrow.controller;

import cn.group15.labborrow.dto.LoginRequest;
import cn.group15.labborrow.service.AuthService;
import cn.group15.labborrow.vo.ApiResponse;
import cn.group15.labborrow.vo.LoginResponse;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import cn.group15.labborrow.entity.User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        LoginResponse result = authService.login(request);
        if (http.getSession(false) != null) http.getSession().invalidate();
        http.getSession(true).setAttribute("userId", result.getUserId());
        return ApiResponse.ok(result);
    }

    @GetMapping("/me")
    public ApiResponse<LoginResponse> me(HttpServletRequest http) {
        User user = (User) http.getAttribute("currentUser");
        LoginResponse result = new LoginResponse();
        result.setUserId(user.getId());
        result.setUsername(user.getUsername());
        result.setRealName(user.getRealName());
        result.setRole(user.getRole());
        return ApiResponse.ok(result);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest http) {
        http.getSession().invalidate();
        return ApiResponse.ok(null);
    }
}
