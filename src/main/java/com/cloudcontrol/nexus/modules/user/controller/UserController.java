package com.cloudcontrol.nexus.modules.user.controller;

import com.cloudcontrol.nexus.common.util.JwtUtils;
import com.cloudcontrol.nexus.common.util.Result;
import com.cloudcontrol.nexus.modules.user.dto.UserLoginRequest;
import com.cloudcontrol.nexus.modules.user.dto.UserLoginResponse;
import com.cloudcontrol.nexus.modules.user.dto.UserRegisterRequest;
import com.cloudcontrol.nexus.modules.user.dto.UserRegisterResponse;
import com.cloudcontrol.nexus.modules.user.entity.User;
import com.cloudcontrol.nexus.modules.user.enums.UserRole;
import com.cloudcontrol.nexus.modules.user.service.UserService;
import com.cloudcontrol.nexus.modules.user.service.impl.UserServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 用户控制器
 *
 * @author CloudControl
 */
@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserServiceImpl userServiceImpl;

    /**
     * 用户登录
     */
    @PostMapping("/auth/login")
    public ResponseEntity<Result<UserLoginResponse>> login(@Valid @RequestBody UserLoginRequest loginRequest) {
        try {
            // 验证用户名或邮箱和密码
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getLog(), loginRequest.getPwd()));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            // 生成JWT令牌
            String jwt = jwtUtils.generateJwtToken(authentication);
            String refreshToken = jwtUtils.generateRefreshToken(loginRequest.getLog());

            // 获取用户信息
            User user = (User) authentication.getPrincipal();
            
            // 更新最后登录时间
            userServiceImpl.updateLastLogin(user.getId());

            // 构建响应
            UserLoginResponse response = new UserLoginResponse();
            response.setResult("success");
            response.setToken(jwt);
            response.setRefreshToken(refreshToken);

            // 构建用户信息
            UserLoginResponse.UserInfo userInfo = new UserLoginResponse.UserInfo();
            userInfo.setId(user.getId());
            userInfo.setUsername(user.getUsername());
            userInfo.setEmail(user.getEmail());
            userInfo.setNickname(user.getNickname());
            userInfo.setRole(user.getRole() != null ? user.getRole().name() : null);
            userInfo.setUserStatus(user.getStatus() != null ? user.getStatus().getCode() : null);
            userInfo.setTermId(user.getTermId());
            userInfo.setAssignedSize(user.getAssignedSize());
            response.setUser(userInfo);

            return ResponseEntity.ok(Result.success("登录成功", response));
        } catch (BadCredentialsException e) {
            return ResponseEntity.ok(Result.error(401, "用户名或密码错误"));
        } catch (Exception e) {
            return ResponseEntity.ok(Result.error(500, "登录失败: " + e.getMessage()));
        }
    }

    /**
     * 用户注册
     */
    @PostMapping("/auth/register")
    public ResponseEntity<Result<UserRegisterResponse>> register(@Valid @RequestBody UserRegisterRequest registerRequest) {
        // 创建用户对象
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(registerRequest.getPassword());
        user.setNickname(registerRequest.getNickname());
        user.setTermId(registerRequest.getTermId());
        user.setAssignedSize(registerRequest.getAssignedSize());
        
        // 设置角色
        if (registerRequest.getRole() != null) {
            UserRole role = UserRole.fromString(registerRequest.getRole());
            if (role != null) {
                user.setRole(role);
            }
        }
        
        // 创建用户
        User createdUser = userService.createUser(user);
        
        // 构建响应
        UserRegisterResponse response = new UserRegisterResponse(createdUser.getId());
        return ResponseEntity.ok(Result.success("注册成功", response));
    }

    /**
     * 刷新令牌
     */
    @PostMapping("/auth/refresh")
    public ResponseEntity<Result<Map<String, String>>> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");

        if (jwtUtils.validateJwtToken(refreshToken)) {
            String username = jwtUtils.getUsernameFromJwtToken(refreshToken);
            String newToken = jwtUtils.generateTokenFromUsername(username);
            String newRefreshToken = jwtUtils.generateRefreshToken(username);

            Map<String, String> response = new HashMap<>();
            response.put("token", newToken);
            response.put("refreshToken", newRefreshToken);

            return ResponseEntity.ok(Result.success("令牌刷新成功", response));
        }

        return ResponseEntity.ok(Result.error(401, "无效的刷新令牌"));
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/me")
    public ResponseEntity<Result<User>> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        Optional<User> user = userService.findByUsername(username);
        if (user.isPresent()) {
            return ResponseEntity.ok(Result.success("获取用户信息成功", user.get()));
        }

        return ResponseEntity.ok(Result.error(404, "用户不存在"));
    }

    /**
     * 获取所有用户
     */
    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Result<List<User>>> getAllUsers() {
        List<User> users = userService.findAllUsers();
        return ResponseEntity.ok(Result.success("获取用户列表成功", users));
    }

    /**
     * 分页查询用户
     */
    @GetMapping("/page")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Result<Page<User>>> getUsersByPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        Page<User> userPage = userService.findUsersByPage(pageable);
        return ResponseEntity.ok(Result.success("分页查询用户成功", userPage));
    }

    /**
     * 根据ID获取用户
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER') or @userService.findById(#id).get().username == authentication.name")
    public ResponseEntity<Result<User>> getUserById(@PathVariable Long id) {
        Optional<User> user = userService.findById(id);
        if (user.isPresent()) {
            return ResponseEntity.ok(Result.success("获取用户成功", user.get()));
        }
        return ResponseEntity.ok(Result.error(404, "用户不存在"));
    }

    /**
     * 创建用户（管理员）
     */
    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Result<User>> createUser(@RequestBody User user) {
        User createdUser = userService.createUser(user);
        return ResponseEntity.ok(Result.success("创建用户成功", createdUser));
    }

    /**
     * 更新用户
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER') or @userService.findById(#id).get().username == authentication.name")
    public ResponseEntity<Result<User>> updateUser(@PathVariable Long id, @RequestBody User user) {
        User updatedUser = userService.updateUser(id, user);
        return ResponseEntity.ok(Result.success("更新用户成功", updatedUser));
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Result<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(Result.success("删除用户成功", null));
    }

    /**
     * 重置密码
     */
    @PostMapping("/{id}/reset-password")
    @PreAuthorize("hasRole('MANAGER') or @userService.findById(#id).get().username == authentication.name")
    public ResponseEntity<Result<Void>> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String newPassword = request.get("newPassword");
        userService.resetPassword(id, newPassword);
        return ResponseEntity.ok(Result.success("密码重置成功", null));
    }

    /**
     * 启用/禁用用户
     */
    @PostMapping("/{id}/toggle-status")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Result<Void>> toggleUserStatus(@PathVariable Long id) {
        userService.toggleUserStatus(id);
        return ResponseEntity.ok(Result.success("用户状态切换成功", null));
    }
}
