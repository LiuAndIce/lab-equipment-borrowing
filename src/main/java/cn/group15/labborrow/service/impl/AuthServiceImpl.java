package cn.group15.labborrow.service.impl;

import cn.group15.labborrow.dto.LoginRequest;
import cn.group15.labborrow.entity.User;
import cn.group15.labborrow.exception.BusinessException;
import cn.group15.labborrow.mapper.UserMapper;
import cn.group15.labborrow.service.AuthService;
import cn.group15.labborrow.vo.LoginResponse;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserMapper userMapper;

    public AuthServiceImpl(UserMapper userMapper) { this.userMapper = userMapper; }

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userMapper.findByLogin(request.getUsername());
        if (user == null || !matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        LoginResponse response = new LoginResponse();
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setRealName(user.getRealName());
        response.setRole(user.getRole());
        return response;
    }

    private boolean matches(String password, String encoded) {
        String[] fields = encoded.split(":", 2);
        if (fields.length != 2) return false;
        try {
            byte[] salt = Base64.getDecoder().decode(fields[0]);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 600_000, 256);
            byte[] derived = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return MessageDigest.isEqual(derived, Base64.getDecoder().decode(fields[1]));
        } catch (IllegalArgumentException invalidHash) {
            return false;
        } catch (GeneralSecurityException failure) {
            throw new IllegalStateException(failure);
        }
    }
}
