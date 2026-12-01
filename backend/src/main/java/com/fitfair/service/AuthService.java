package com.fitfair.service;

import com.fitfair.dto.LoginRequest;
import com.fitfair.dto.RegisterRequest;
import com.fitfair.dto.UserDto;
import com.fitfair.entity.Membership;
import com.fitfair.entity.User;
import com.fitfair.enums.ActionType;
import com.fitfair.enums.Role;
import com.fitfair.exception.BadRequestException;
import com.fitfair.exception.ConflictException;
import com.fitfair.exception.ResourceNotFoundException;
import com.fitfair.repository.MembershipRepository;
import com.fitfair.repository.UserRepository;
import com.fitfair.security.CustomUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;
    private final com.fitfair.repository.MembershipHistoryRepository historyRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public AuthService(UserRepository userRepository,
                       MembershipRepository membershipRepository,
                       com.fitfair.repository.MembershipHistoryRepository historyRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       SecurityContextRepository securityContextRepository) {
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
        this.historyRepository = historyRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    @Transactional
    public UserDto register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("Username '" + request.getUsername() + "' is already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email '" + request.getEmail() + "' is already registered");
        }

        // Public registration STRICTLY assigns MEMBER role
        User user = new User(
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),
                request.getFullName(),
                request.getEmail(),
                request.getPhone(),
                Role.ROLE_MEMBER
        );

        User savedUser = userRepository.save(user);

        // Automatically assign an initial standard 1-year membership for new members
        LocalDate startDate = LocalDate.now();
        LocalDate expiryDate = startDate.plusYears(1);
        String membershipNumber = "MEM-" + LocalDate.now().getYear() + "-" + String.format("%04d", savedUser.getId());

        Membership membership = new Membership(
                membershipNumber,
                savedUser,
                "Annual Standard Plan",
                startDate,
                expiryDate
        );
        Membership savedMembership = membershipRepository.save(membership);

        // Record initial creation in audit trail
        com.fitfair.entity.MembershipHistory initialHistory = new com.fitfair.entity.MembershipHistory(
                savedMembership,
                expiryDate,
                expiryDate,
                0,
                ActionType.INITIAL_CREATION,
                "Initial membership subscription (Annual Standard Plan)",
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getRole().name()
        );
        historyRepository.save(initialHistory);

        return toDto(savedUser);
    }

    public UserDto login(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        return toDto(userDetails.getUser());
    }

    public void logout(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    @Transactional(readOnly = true)
    public User getCurrentAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }

        if (authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            return userRepository.findById(userDetails.getId()).orElse(null);
        }

        return userRepository.findByUsername(authentication.getName()).orElse(null);
    }

    @Transactional(readOnly = true)
    public UserDto getCurrentUserDto() {
        User user = getCurrentAuthenticatedUser();
        return user != null ? toDto(user) : null;
    }

    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserDto createStaff(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("Username '" + request.getUsername() + "' is already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email '" + request.getEmail() + "' is already registered");
        }

        User staff = new User(
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),
                request.getFullName(),
                request.getEmail(),
                request.getPhone(),
                Role.ROLE_STAFF
        );

        return toDto(userRepository.save(staff));
    }

    @Transactional
    public UserDto toggleUserActive(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // Prevent deactivating own account
        User current = getCurrentAuthenticatedUser();
        if (current != null && current.getId().equals(user.getId())) {
            throw new BadRequestException("You cannot deactivate your own account");
        }

        user.setActive(!user.isActive());
        return toDto(userRepository.save(user));
    }

    public UserDto toDto(User user) {
        if (user == null) return null;
        return new UserDto(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt()
        );
    }
}
