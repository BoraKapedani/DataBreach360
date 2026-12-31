package com.databreach360.auth.service;

import com.databreach360.auth.dto.CreateUserRequest;
import com.databreach360.auth.dto.UserSummary;
import com.databreach360.domain.entity.Role;
import com.databreach360.domain.entity.User;
import com.databreach360.repository.RoleRepository;
import com.databreach360.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserAdminService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwordEncoder;

    public UserAdminService(UserRepository users, RoleRepository roles, PasswordEncoder passwordEncoder) {
        this.users = users; this.roles = roles; this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public java.util.List<UserSummary> listUsers() {
        return users.findAllByOrderByCreatedAtDesc().stream().map(UserSummary::from).toList();
    }

    @Transactional
    public UserSummary createUser(CreateUserRequest request, Authentication actor) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }

        Set<String> codes = request.roleCodes().stream()
            .map(code -> code.trim().toUpperCase(Locale.ROOT)).collect(Collectors.toSet());

        if (codes.contains("SYSTEM_ADMINISTRATOR") &&
                !actor.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_SYSTEM_ADMINISTRATOR"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only a system administrator can assign the administrator role.");
        }

        var assignedRoles = roles.findAllByCodeIn(codes);
        if (assignedRoles.size() != codes.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more role codes are invalid.");
        }

        User user = new User(request.fullName().trim(), email, passwordEncoder.encode(request.password()));
        assignedRoles.forEach(user::addRole);
        return UserSummary.from(users.save(user));
    }

    @Transactional
    public void disableUser(Long id, Authentication actor) {
        User target = users.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));
        if (target.getEmail().equalsIgnoreCase(actor.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot disable your own account.");
        }
        target.disable();
    }
}
