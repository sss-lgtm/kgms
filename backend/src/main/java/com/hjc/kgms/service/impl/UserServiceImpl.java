package com.hjc.kgms.service.impl;

import com.hjc.kgms.exception.BusinessException;
import com.hjc.kgms.mapper.RoleMapper;
import com.hjc.kgms.mapper.UserMapper;
import com.hjc.kgms.model.dto.UserCreateDTO;
import com.hjc.kgms.model.dto.UserRoleUpdateDTO;
import com.hjc.kgms.model.dto.UserUpdateDTO;
import com.hjc.kgms.model.entity.SysRole;
import com.hjc.kgms.model.entity.SysUser;
import com.hjc.kgms.model.vo.UserVO;
import com.hjc.kgms.service.UserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserMapper userMapper, RoleMapper roleMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<UserVO> listUsers(String keyword) {
        List<UserVO> users = userMapper.selectUsers(keyword);
        users.forEach(this::fillUserRoles);
        return users;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO createUser(UserCreateDTO dto) {
        validateUsername(dto.getUsername(), null);
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setClassId(dto.getClassId());
        user.setEnabled(dto.getEnabled() == null ? 1 : dto.getEnabled());
        userMapper.insertUser(user);
        bindRoles(user.getId(), dto.getRoles());

        return listUsers(dto.getUsername()).stream().filter(u -> u.getId().equals(user.getId())).findFirst()
                .orElseThrow(() -> new BusinessException("创建用户失败"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO updateUser(Long userId, UserUpdateDTO dto) {
        SysUser existing = userMapper.selectById(userId);
        if (existing == null) {
            throw new BusinessException(404, "用户不存在");
        }

        existing.setRealName(dto.getRealName());
        existing.setClassId(dto.getClassId());
        existing.setEnabled(dto.getEnabled() == null ? 1 : dto.getEnabled());
        userMapper.updateUser(existing);
        bindRoles(userId, dto.getRoles());

        return listUsers(existing.getUsername()).stream().filter(u -> u.getId().equals(userId)).findFirst()
                .orElseThrow(() -> new BusinessException("更新用户失败"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRoles(Long userId, UserRoleUpdateDTO dto) {
        if (userMapper.selectById(userId) == null) {
            throw new BusinessException(404, "用户不存在");
        }
        bindRoles(userId, dto.getRoles());
    }

    @Override
    public List<SysRole> listRoles() {
        return roleMapper.selectAll();
    }

    private void validateUsername(String username, Long excludeId) {
        if (userMapper.countByUsername(username, excludeId) > 0) {
            throw new BusinessException("用户名已存在");
        }
    }

    private void bindRoles(Long userId, List<String> roles) {
        List<String> codes = roles.stream().map(String::toUpperCase).collect(Collectors.toList());
        List<Long> roleIds = userMapper.selectRoleIdsByCodes(codes);
        if (roleIds == null || roleIds.size() != codes.size()) {
            throw new BusinessException("角色参数不合法");
        }
        userMapper.deleteUserRolesByUserId(userId);
        for (Long roleId : roleIds) {
            userMapper.insertUserRole(userId, roleId);
        }
    }

    private void fillUserRoles(UserVO userVO) {
        if (StringUtils.isBlank(userVO.getRolesCsv())) {
            userVO.setRoles(Collections.emptyList());
            return;
        }
        userVO.setRoles(Arrays.stream(userVO.getRolesCsv().split(","))
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList()));
    }
}
