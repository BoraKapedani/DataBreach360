package com.databreach360.auth;

import com.databreach360.auth.dto.CreateUserRequest;
import com.databreach360.auth.dto.UserSummary;
import com.databreach360.auth.service.UserAdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasAuthority('USERS_MANAGE')")
public class AdminUserController {
    private final UserAdminService service;
    public AdminUserController(UserAdminService service) { this.service = service; }

    @GetMapping
    public List<UserSummary> listUsers() { return service.listUsers(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserSummary createUser(@Valid @RequestBody CreateUserRequest request, Authentication actor) {
        return service.createUser(request, actor);
    }

    @PatchMapping("/{id}/disable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void disableUser(@PathVariable Long id, Authentication actor) {
        service.disableUser(id, actor);
    }
}
