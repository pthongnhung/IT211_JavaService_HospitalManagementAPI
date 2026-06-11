package com.hospital.api.config;

import com.hospital.api.model.entity.User;
import com.hospital.api.model.enums.RoleName;
import com.hospital.api.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedDefaultUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            createUserIfMissing(userRepository, passwordEncoder, "admin", "admin@gmail.com", "Quản trị viên", RoleName.ROLE_ADMIN);
            createUserIfMissing(userRepository, passwordEncoder, "doctor01", "doctor01@gmail.com", "Bác sĩ Nguyễn Văn A", RoleName.ROLE_DOCTOR);
            createUserIfMissing(userRepository, passwordEncoder, "patient01", "patient01@gmail.com", "Bệnh nhân Trần Văn B", RoleName.ROLE_PATIENT);
        };
    }

    private void createUserIfMissing(UserRepository userRepository, PasswordEncoder passwordEncoder,
                                     String username, String email, String fullName, RoleName role) {
        if (userRepository.existsByUsername(username)) return;
        User user = new User(username, passwordEncoder.encode("123456"), email, fullName, role);
        user.setPhone("0900000000");
        user.setAddress("Hà Nội");
        userRepository.save(user);
    }
}
