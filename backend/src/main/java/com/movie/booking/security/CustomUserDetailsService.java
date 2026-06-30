package com.movie.booking.security;

import com.movie.booking.entity.User;
import com.movie.booking.entity.UserStatus;
import com.movie.booking.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        if (user.getStatus() == UserStatus.BANNED) {
            throw new UsernameNotFoundException("User account is banned: " + email);
        }

        if (user.getStatus() == UserStatus.PENDING_VERIFICATION) {
            throw new UsernameNotFoundException("User account is pending verification: " + email);
        }

        if (user.getStatus() == UserStatus.DELETED) {
            throw new UsernameNotFoundException("User account was deleted: " + email);
        }

        return org.springframework.security.core.userdetails.User.withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole())))
                .build();
    }
}
