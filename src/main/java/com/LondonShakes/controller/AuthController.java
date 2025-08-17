package com.LondonShakes.controller;


import com.LondonShakes.dto.AuthRequest;
import com.LondonShakes.dto.AuthResponse;
import com.LondonShakes.dto.SignupRequestDTO;
import com.LondonShakes.entity.User;
import com.LondonShakes.enums.Role;
import com.LondonShakes.repository.UserRepository;
import com.LondonShakes.security.CustomerUserDetailService;
import com.LondonShakes.security.CustomerUserDetails;
import com.LondonShakes.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {


    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private CustomerUserDetailService userDetailService;

    @Autowired
    private JwtUtils jwtUtil;


    @PostMapping("/signup")
    public ResponseEntity<?>signup(@RequestBody SignupRequestDTO request){

     if(userRepository.findByEmail(request.getEmail()).isPresent()){
         return ResponseEntity.badRequest().body("Email already exists");
     }

        User user=new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.ROLE_USER);
        userRepository.save(user);
        return ResponseEntity.ok("Signup successful!");
    }

    @PostMapping("/login")
    public ResponseEntity<?>login(@RequestBody AuthRequest request){
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
            final UserDetails userDetails = userDetailService.loadUserByUsername(request.getEmail());
            final String token = jwtUtil.generateToken(userDetails);
            return ResponseEntity.ok(new AuthResponse(token, "Login successful!"));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthResponse(null, "Invalid email or password"));
        }
    }
}
