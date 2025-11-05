package com.cloudcontrol.nexus.modules.user.service.impl;

import com.cloudcontrol.nexus.common.constant.Constants;
import com.cloudcontrol.nexus.common.exception.BusinessException;
import com.cloudcontrol.nexus.modules.user.entity.User;
import com.cloudcontrol.nexus.modules.user.enums.UserStatus;
import com.cloudcontrol.nexus.modules.user.repository.UserRepository;
import com.cloudcontrol.nexus.modules.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 用户服务实现类
 *
 * @author CloudControl
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    // @CacheEvict(value = {Constants.CACHE_USER_KEY + "*"}, allEntries = true)  // 暂时禁用缓存
    public User createUser(User user) {
        if (existsByUsername(user.getUsername())) {
            throw new BusinessException(400, "用户名已存在");
        }
        if (user.getEmail() != null && !user.getEmail().isEmpty() && existsByEmail(user.getEmail())) {
            throw new BusinessException(400, "邮箱已存在");
        }

        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEnabled(true);
        user.setAccountNonExpired(true);
        user.setAccountNonLocked(true);
        user.setCredentialsNonExpired(true);
        
        // 设置默认状态
        if (user.getStatus() == null) {
            user.setStatus(UserStatus.ACTIVE);
        }

        User savedUser = userRepository.save(user);
        return savedUser;
    }

    @Override
    @Transactional
    // @CacheEvict(value = {Constants.CACHE_USER_KEY + "*"}, allEntries = true)  // 暂时禁用缓存
    public User updateUser(Long id, User user) {
        User existingUser = findById(id)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));

        // 检查用户名是否被其他用户使用
        if (!existingUser.getUsername().equals(user.getUsername()) && existsByUsername(user.getUsername())) {
            throw new BusinessException(400, "用户名已存在");
        }

        // 检查邮箱是否被其他用户使用
        if (user.getEmail() != null && !user.getEmail().isEmpty() 
            && !user.getEmail().equals(existingUser.getEmail()) && existsByEmail(user.getEmail())) {
            throw new BusinessException(400, "邮箱已存在");
        }

        // 更新字段
        existingUser.setUsername(user.getUsername());
        if (user.getEmail() != null) {
            existingUser.setEmail(user.getEmail());
        }
        existingUser.setNickname(user.getNickname());
        existingUser.setRole(user.getRole());
        existingUser.setStatus(user.getStatus());
        existingUser.setTermId(user.getTermId());
        existingUser.setAssignedSize(user.getAssignedSize());

        return userRepository.save(existingUser);
    }

    @Override
    @Transactional
    // @CacheEvict(value = {Constants.CACHE_USER_KEY + "*"}, allEntries = true)  // 暂时禁用缓存
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new BusinessException(404, "用户不存在");
        }
        userRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    // @Cacheable(value = Constants.CACHE_USER_KEY + "id", key = "#id")  // 暂时禁用缓存
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    // @Cacheable(value = Constants.CACHE_USER_KEY + "username", key = "#username")  // 暂时禁用缓存
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    // @Cacheable(value = Constants.CACHE_USER_KEY + "email", key = "#email")  // 暂时禁用缓存
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsernameOrEmail(String usernameOrEmail) {
        return userRepository.findByUsernameOrEmail(usernameOrEmail);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User> findUsersByPage(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    @Transactional
    // @CacheEvict(value = {Constants.CACHE_USER_KEY + "*"}, allEntries = true)  // 暂时禁用缓存
    public void resetPassword(Long id, String newPassword) {
        User user = findById(id)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Override
    @Transactional
    // @CacheEvict(value = {Constants.CACHE_USER_KEY + "*"}, allEntries = true)  // 暂时禁用缓存
    public void toggleUserStatus(Long id) {
        User user = findById(id)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));

        user.setEnabled(!user.getEnabled());
        
        // 如果禁用，设置状态为BANNED；如果启用，设置状态为ACTIVE
        if (!user.getEnabled()) {
            user.setStatus(UserStatus.BANNED);
        } else {
            user.setStatus(UserStatus.ACTIVE);
        }
        
        userRepository.save(user);
    }

    /**
     * 更新用户最后登录时间
     */
    @Transactional
    // @CacheEvict(value = {Constants.CACHE_USER_KEY + "*"}, allEntries = true)  // 暂时禁用缓存
    public void updateLastLogin(Long id) {
        User user = findById(id)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);
    }
}
