package com.example.assesmentfinal.infrastructure.adapter.out.security;

import com.example.assesmentfinal.domain.port.out.CurrentUserPort;
import com.example.assesmentfinal.infrastructure.adapter.out.persistence.entity.UserEntity;
import com.example.assesmentfinal.infrastructure.adapter.out.persistence.repository.JpaUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CurrentUserAdapter implements CurrentUserPort {

    private final JpaUserRepository userRepository;

    public CurrentUserAdapter(JpaUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UUID getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            String username = ((UserDetails) authentication.getPrincipal()).getUsername();
            UserEntity user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            return user.getId();
        }
        throw new RuntimeException("No authenticated user found");
    }
}
