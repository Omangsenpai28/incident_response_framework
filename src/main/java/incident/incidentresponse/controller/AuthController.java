package incident.incidentresponse.controller;

import incident.incidentresponse.config.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {

    @Autowired private UserDetailsService userDetailsService;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;  // INJECTED!

    @PostMapping("/login")
    public String login(@RequestBody LoginRequest req) {
        UserDetails user = userDetailsService.loadUserByUsername(req.username());
        if (passwordEncoder.matches(req.password(), user.getPassword())) {
            return jwtUtil.generateToken(user.getUsername());  // Now works!
        }
        throw new RuntimeException("Invalid credentials");
    }

    @GetMapping("/user/role")
    public String getRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null || auth.getAuthorities().isEmpty()) {
            return "UNKNOWN";
        }
        return auth.getAuthorities().stream()
                .findFirst()
                .map(granted -> granted.getAuthority().replace("ROLE_", ""))
                .orElse("UNKNOWN");
    }
}

record LoginRequest(String username, String password) {}