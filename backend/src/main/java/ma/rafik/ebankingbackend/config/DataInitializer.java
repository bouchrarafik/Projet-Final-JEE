package ma.rafik.ebankingbackend.config;

import lombok.RequiredArgsConstructor;
import ma.rafik.ebankingbackend.entities.AppRole;
import ma.rafik.ebankingbackend.entities.AppUser;
import ma.rafik.ebankingbackend.repositories.AppRoleRepository;
import ma.rafik.ebankingbackend.repositories.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository userRepository;
    private final AppRoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        AppRole adminRole = roleRepository.findByRoleName("ADMIN")
                .orElseGet(() -> roleRepository.save(new AppRole(null, "ADMIN")));

        AppRole userRole = roleRepository.findByRoleName("USER")
                .orElseGet(() -> roleRepository.save(new AppRole(null, "USER")));

        if (!userRepository.existsByUsername("admin")) {
            AppUser admin = new AppUser();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("1234"));
            admin.setEmail("admin@ebanking.com");
            admin.setRoles(List.of(adminRole));
            userRepository.save(admin);
        }

        if (!userRepository.existsByUsername("user1")) {
            AppUser user = new AppUser();
            user.setUsername("user1");
            user.setPassword(passwordEncoder.encode("1234"));
            user.setEmail("user1@ebanking.com");
            user.setRoles(List.of(userRole));
            userRepository.save(user);
        }
    }
}
