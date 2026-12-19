package com.way2news.security;

import com.way2news.model.Admin;
import com.way2news.model.User;
import com.way2news.repository.AdminRepository;
import com.way2news.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** Loads a login account by e-mail from the users collection first, then from the admins collection. */
@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;

    public AppUserDetailsService(UserRepository userRepository, AdminRepository adminRepository) {
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String email = username == null ? "" : username.trim().toLowerCase();

        Optional<User> user = userRepository.findByEmail(email);
        if (user.isPresent()) {
            User u = user.get();
            return new AppPrincipal(u.getId(), u.getName(), u.getEmail(), u.getPasswordHash(), AppPrincipal.ROLE_USER);
        }
        Optional<Admin> admin = adminRepository.findByEmail(email);
        if (admin.isPresent()) {
            Admin a = admin.get();
            return new AppPrincipal(a.getId(), a.getName(), a.getEmail(), a.getPasswordHash(), AppPrincipal.ROLE_ADMIN);
        }
        throw new UsernameNotFoundException("No account found for " + email);
    }
}
