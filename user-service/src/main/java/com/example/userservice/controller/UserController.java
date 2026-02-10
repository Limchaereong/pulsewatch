package com.example.userservice.controller;

import com.example.userservice.dto.UserRequest;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * User REST Controller
 * 
 * 모든 HTTP 요청은 PulseEventFilter에 의해 자동으로 캡처되어 Kafka로 전송됩니다.
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    /**
     * 모든 사용자 조회
     * GET /api/users
     */
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
    
    /**
     * ID로 사용자 조회
     * GET /api/users/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        try {
            UserResponse user = userService.getUserById(id);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            log.error("User not found: {}", id);
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 사용자 생성
     * POST /api/users
     */
    @PostMapping
    public ResponseEntity<UserResponse> createUser(@RequestBody UserRequest request) {
        try {
            UserResponse user = userService.createUser(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(user);
        } catch (RuntimeException e) {
            log.error("Failed to create user: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * 사용자 수정
     * PUT /api/users/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @RequestBody UserRequest request) {
        try {
            UserResponse user = userService.updateUser(id, request);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            log.error("Failed to update user: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 사용자 삭제
     * DELETE /api/users/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("Failed to delete user: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Health Check
     * GET /api/users/health
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("User Service is running!");
    }
    
    // ========== 테스트용 에러 발생 엔드포인트 ==========
    
    /**
     * 500 에러 발생 (Internal Server Error)
     * GET /api/users/test/error-500
     */
    @GetMapping("/test/error-500")
    public ResponseEntity<String> triggerError500() {
        throw new RuntimeException("Simulated internal server error");
    }
    
    /**
     * 느린 응답 (Latency 테스트)
     * GET /api/users/test/slow?delay=3000
     */
    @GetMapping("/test/slow")
    public ResponseEntity<String> triggerSlowResponse(
            @RequestParam(defaultValue = "3000") int delay) {
        try {
            Thread.sleep(delay);
            return ResponseEntity.ok("Slow response completed after " + delay + "ms");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Sleep interrupted");
        }
    }
    
    /**
     * 404 에러 발생 (Not Found)
     * GET /api/users/test/not-found
     */
    @GetMapping("/test/not-found")
    public ResponseEntity<String> triggerError404() {
        return ResponseEntity.notFound().build();
    }
    
    /**
     * 503 에러 발생 (Service Unavailable)
     * GET /api/users/test/unavailable
     */
    @GetMapping("/test/unavailable")
    public ResponseEntity<String> triggerError503() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
            .body("Service temporarily unavailable");
    }
    
    /**
     * 랜덤 에러 발생 (50% 확률)
     * GET /api/users/test/random-error
     */
    @GetMapping("/test/random-error")
    public ResponseEntity<String> triggerRandomError() {
        if (Math.random() < 0.5) {
            throw new RuntimeException("Random error occurred");
        }
        return ResponseEntity.ok("Success");
    }
}
