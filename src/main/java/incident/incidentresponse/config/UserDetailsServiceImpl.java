package incident.incidentresponse.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return switch (username) {
            case "reporter" -> User.withUsername("reporter")
                    .password(passwordEncoder.encode("reporter123"))
                    .roles("REPORTER")
                    .build();
            case "analyst" -> User.withUsername("analyst")
                    .password(passwordEncoder.encode("analyst123"))
                    .roles("ANALYST")
                    .build();
            case "manager" -> User.withUsername("manager")
                    .password(passwordEncoder.encode("manager123"))
                    .roles("MANAGER")
                    .build();
            default -> throw new UsernameNotFoundException("User not found: " + username);
        };
    }
}