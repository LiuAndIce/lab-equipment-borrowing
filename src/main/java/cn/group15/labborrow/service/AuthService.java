package cn.group15.labborrow.service;

import cn.group15.labborrow.dto.LoginRequest;
import cn.group15.labborrow.vo.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
}
