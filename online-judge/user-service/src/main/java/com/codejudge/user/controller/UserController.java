package com.codejudge.user.controller;

import com.codejudge.user.dto.UserProfileResponse;
import com.codejudge.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{id}/profile")
    public ResponseEntity<UserProfileResponse> getProfile(@PathVariable Long id) {
        UserProfileResponse profile = userService.getProfile(id);
        return ResponseEntity.ok(profile);
    }
}
