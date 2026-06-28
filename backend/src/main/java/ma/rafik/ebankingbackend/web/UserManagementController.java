package ma.rafik.ebankingbackend.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import ma.rafik.ebankingbackend.entities.AppRole;
import ma.rafik.ebankingbackend.entities.AppUser;
import ma.rafik.ebankingbackend.repositories.AppRoleRepository;
import ma.rafik.ebankingbackend.repositories.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@AllArgsConstructor
@Tag(name = "User Management", description = "Admin APIs for managing users and roles")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class UserManagementController {

    private AppUserRepository userRepository;
    private AppRoleRepository roleRepository;
    private PasswordEncoder passwordEncoder;

    @GetMapping("/users")
    @Operation(summary = "Get all users")
    public List<AppUser> getAllUsers() {
        return userRepository.findAll();
    }

    @PostMapping("/users")
    @Operation(summary = "Create new user")
    public ResponseEntity<AppUser> createUser(@RequestBody Map<String, String> body) {
        if (userRepository.existsByUsername(body.get("username"))) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        AppUser user = new AppUser();
        user.setUsername(body.get("username"));
        user.setEmail(body.get("email"));
        user.setPassword(passwordEncoder.encode(body.get("password")));
        AppRole userRole = roleRepository.findByRoleName("USER").orElse(null);
        if (userRole != null) user.getRoles().add(userRole);
        return ResponseEntity.status(HttpStatus.CREATED).body(userRepository.save(user));
    }

    @DeleteMapping("/users/{id}")
    @Operation(summary = "Delete user")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/roles")
    @Operation(summary = "Get all roles")
    public List<AppRole> getAllRoles() {
        return roleRepository.findAll();
    }

    @PostMapping("/users/{userId}/roles/{roleName}")
    @Operation(summary = "Assign role to user")
    public ResponseEntity<AppUser> addRoleToUser(@PathVariable Long userId, @PathVariable String roleName) {
        AppUser user = userRepository.findById(userId).orElse(null);
        AppRole role = roleRepository.findByRoleName(roleName).orElse(null);
        if (user == null || role == null) return ResponseEntity.notFound().build();
        if (!user.getRoles().contains(role)) user.getRoles().add(role);
        return ResponseEntity.ok(userRepository.save(user));
    }

    @DeleteMapping("/users/{userId}/roles/{roleName}")
    @Operation(summary = "Remove role from user")
    public ResponseEntity<AppUser> removeRoleFromUser(@PathVariable Long userId, @PathVariable String roleName) {
        AppUser user = userRepository.findById(userId).orElse(null);
        AppRole role = roleRepository.findByRoleName(roleName).orElse(null);
        if (user == null || role == null) return ResponseEntity.notFound().build();
        user.getRoles().removeIf(r -> r.getRoleName().equals(roleName));
        return ResponseEntity.ok(userRepository.save(user));
    }
}
