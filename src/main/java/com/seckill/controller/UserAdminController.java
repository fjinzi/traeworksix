package com.seckill.controller;

import com.seckill.dto.PageResult;
import com.seckill.dto.Result;
import com.seckill.dto.UserCreateDTO;
import com.seckill.dto.UserInfoDTO;
import com.seckill.dto.UserQueryDTO;
import com.seckill.service.UserService;
import com.seckill.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/admin/users")
public class UserAdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping
    public ResponseEntity<Result<PageResult<UserInfoDTO>>> listUsers(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) Integer roleType,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        
        log.info("管理员查询用户列表: username={}, nickname={}, roleType={}, page={}, pageSize={}", 
                username, nickname, roleType, page, pageSize);
        
        try {
            Integer roleTypeFromToken = (Integer) request.getAttribute("roleType");
            if (roleTypeFromToken == null || roleTypeFromToken != 1) {
                return ResponseEntity.ok(Result.fail("无权限访问"));
            }

            UserQueryDTO query = new UserQueryDTO();
            query.setUsername(username);
            query.setNickname(nickname);
            query.setRoleType(roleType);
            query.setPage(page);
            query.setPageSize(pageSize);

            PageResult<UserInfoDTO> result = userService.listUsers(query);
            return ResponseEntity.ok(Result.success(result));
        } catch (Exception e) {
            log.error("查询用户列表失败", e);
            return ResponseEntity.ok(Result.fail(e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<Result<UserInfoDTO>> createUser(
            @Valid @RequestBody UserCreateDTO dto,
            HttpServletRequest request) {
        
        log.info("管理员创建用户: username={}", dto.getUsername());
        
        try {
            Integer roleTypeFromToken = (Integer) request.getAttribute("roleType");
            if (roleTypeFromToken == null || roleTypeFromToken != 1) {
                return ResponseEntity.ok(Result.fail("无权限访问"));
            }

            UserInfoDTO result = userService.createUser(dto);
            return ResponseEntity.ok(Result.success("用户创建成功", result));
        } catch (Exception e) {
            log.error("创建用户失败", e);
            return ResponseEntity.ok(Result.fail(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Result<Void>> deleteUser(
            @PathVariable Long id,
            HttpServletRequest request) {
        
        log.info("管理员删除用户: userId={}", id);
        
        try {
            Integer roleTypeFromToken = (Integer) request.getAttribute("roleType");
            if (roleTypeFromToken == null || roleTypeFromToken != 1) {
                return ResponseEntity.ok(Result.fail("无权限访问"));
            }

            Long currentUserId = (Long) request.getAttribute("userId");
            if (currentUserId.equals(id)) {
                return ResponseEntity.ok(Result.fail("不能删除自己的账户"));
            }

            boolean success = userService.deleteUser(id);
            if (success) {
                return ResponseEntity.ok(Result.success("用户删除成功", null));
            } else {
                return ResponseEntity.ok(Result.fail("删除用户失败"));
            }
        } catch (Exception e) {
            log.error("删除用户失败", e);
            return ResponseEntity.ok(Result.fail(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Result<UserInfoDTO>> getUserById(
            @PathVariable Long id,
            HttpServletRequest request) {
        
        log.info("管理员查询用户详情: userId={}", id);
        
        try {
            Integer roleTypeFromToken = (Integer) request.getAttribute("roleType");
            if (roleTypeFromToken == null || roleTypeFromToken != 1) {
                return ResponseEntity.ok(Result.fail("无权限访问"));
            }

            UserInfoDTO result = userService.getUserInfo(id);
            if (result == null) {
                return ResponseEntity.ok(Result.fail("用户不存在"));
            }
            return ResponseEntity.ok(Result.success(result));
        } catch (Exception e) {
            log.error("查询用户详情失败", e);
            return ResponseEntity.ok(Result.fail(e.getMessage()));
        }
    }
}
