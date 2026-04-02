package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.AdminDto;
import com.ecommerce.afood.dto.CustomerDto;
import com.ecommerce.afood.dto.RestaurantDto;
import com.ecommerce.afood.dto.ShipperDto;
import com.ecommerce.afood.dto.auth.AuthResponse;
import com.ecommerce.afood.enums.RestaurantStatus;
import com.ecommerce.afood.enums.ShipperStatus;
import com.ecommerce.afood.enums.UserRole;
import com.ecommerce.afood.enums.UserStatus;
import com.ecommerce.afood.model.*;
import com.ecommerce.afood.repository.*;
import com.ecommerce.afood.service.AuthService;
import com.ecommerce.afood.util.FirebaseUtil;
import com.ecommerce.afood.util.JwtUtil;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final ShipperRepository shipperRepository;
    private final CartRepository cartRepository;

    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    private final FirebaseUtil firebaseUtil;

    private void validateEmail(String email) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email đã được sử dụng!");
        }
    }

    // =========================================================
    // 🔐 ADMIN
    // =========================================================
    @Override
    public AuthResponse registerAdmin(AdminDto dto) {
        validateEmail(dto.getEmail());

        Admin admin = new Admin();
        admin.setFullName(dto.getFullName());
        admin.setEmail(dto.getEmail());
        admin.setPassword(passwordEncoder.encode(dto.getPassword()));
        admin.setPhone(dto.getPhone());
        admin.setAddress(dto.getAddress());
        admin.setPermission(dto.getPermission());
        admin.setRole(UserRole.ADMIN);
        admin.setStatus(UserStatus.ACTIVE);

        adminRepository.save(admin);

        String access = jwtUtil.generateAccessToken(admin.getEmail(), admin.getRole().name());
        String refresh = jwtUtil.generateRefreshToken(admin.getEmail());
        return new AuthResponse(access, refresh);
    }

    // =========================================================
    // 👤 CUSTOMER
    // =========================================================
    @Override
    public AuthResponse registerCustomer(CustomerDto dto) {
        validateEmail(dto.getEmail());

        // 1️⃣ Tạo customer
        Customer customer = new Customer();
        customer.setFullName(dto.getFullName());
        customer.setEmail(dto.getEmail());
        customer.setPassword(passwordEncoder.encode(dto.getPassword()));
        customer.setAddress(dto.getAddress());
        customer.setPhone(dto.getPhone());
        customer.setPoint(dto.getPoints() != null ? dto.getPoints() : 0);
        customer.setFavoriteRestaurants(dto.getFavoriteRestaurants());
        customer.setAvatar(dto.getAvatar());
        customer.setRole(UserRole.CUSTOMER);
        customer.setStatus(UserStatus.ACTIVE);

        customer = customerRepository.save(customer);

        // 2️⃣ Tự động tạo cart
        Cart cart = new Cart();
        cart.setCustomer(customer);
        cartRepository.save(cart);

        // 3️⃣ Tạo token
        String access = jwtUtil.generateAccessToken(customer.getEmail(), UserRole.CUSTOMER.name());
        String refresh = jwtUtil.generateRefreshToken(customer.getEmail());

        return new AuthResponse(access, refresh, "Đăng ký thành công!");
    }


    // =========================================================
    // 🍔 RESTAURANT (chờ duyệt)
    // =========================================================
    @Override
    public AuthResponse registerRestaurant(RestaurantDto dto) {
        validateEmail(dto.getEmail());

        Restaurant r = new Restaurant();
        r.setFullName(dto.getFullName());
        r.setEmail(dto.getEmail());
        r.setPassword(passwordEncoder.encode(dto.getPassword()));
        r.setRestaurantName(dto.getRestaurantName());
        r.setAddress(dto.getAddress());
        r.setPhone(dto.getPhone());
        r.setOpenTime(dto.getOpenTime());
        r.setCloseTime(dto.getCloseTime());
        r.setRating(dto.getRating());
        r.setAvatar(dto.getAvatar());

        r.setRestaurantStatus(RestaurantStatus.PENDING); // 🕒 chờ duyệt
        r.setRole(UserRole.RESTAURANT);
        r.setStatus(UserStatus.PENDING); // 🕒 chờ duyệt user

        restaurantRepository.save(r);

        return new AuthResponse(null, null, "Đăng ký thành công, vui lòng chờ admin duyệt!");
    }

    // =========================================================
    // 🚚 SHIPPER (chờ duyệt)
    // =========================================================
    @Override
    public AuthResponse registerShipper(ShipperDto dto) {
        validateEmail(dto.getEmail());

        Shipper s = new Shipper();
        s.setFullName(dto.getFullName());
        s.setEmail(dto.getEmail());
        s.setPassword(passwordEncoder.encode(dto.getPassword()));
        s.setPhone(dto.getPhone());
        s.setAddress(dto.getAddress());
        s.setLicensePlate(dto.getLicensePlate());
        s.setAvatar(dto.getAvatar());
//        s.setCurrentLocation(dto.getCurrentLocation());
//        s.setCurrentLatitude(dto.getCurrentLatitude());
//        s.setCurrentLongitude(dto.getCurrentLongitude());

        s.setShipperStatus(ShipperStatus.PENDING);
        s.setRole(UserRole.SHIPPER);
        s.setStatus(UserStatus.PENDING);

        shipperRepository.save(s);

        return new AuthResponse(null, null, "Đăng ký shipper thành công, vui lòng chờ admin duyệt!");
    }

    // =========================================================
    // 🔑 LOGIN
    // =========================================================
    @Override
    public AuthResponse login(String email, String password) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // ❌ chặn đăng nhập nếu chưa được duyệt
        if (user.getStatus() == UserStatus.PENDING) {
            throw new RuntimeException("Tài khoản của bạn đang chờ admin duyệt!");
        }
        if (user.getStatus() == UserStatus.BANNED) {
            throw new RuntimeException("Tài khoản của bạn đã bị khóa!");
        }

        String access = jwtUtil.generateAccessToken(email, user.getRole().name());
        String refresh = jwtUtil.generateRefreshToken(email);
        return new AuthResponse(access, refresh);
    }

    // =========================================================
    // 🔁 REFRESH TOKEN
    // =========================================================
    @Override
    public AuthResponse refresh(String refreshToken) {
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new RuntimeException("Invalid refresh token");
        }

        String email = jwtUtil.extractUsername(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String newAccess = jwtUtil.generateAccessToken(email, user.getRole().name());
        return new AuthResponse(newAccess, refreshToken);
    }

    @Override
    public AuthResponse loginWithGoogle(String idToken) {
        // 1. Sử dụng FirebaseUtil để xác thực token
        FirebaseToken decodedToken = firebaseUtil.verifyGoogleToken(idToken);

        if (decodedToken == null) {
            log.error(">>> Token Google không hợp lệ hoặc đã hết hạn");
            throw new RuntimeException("Xác thực Google thất bại. Vui lòng thử lại!");
        }

        String email = decodedToken.getEmail();
        String fullName = decodedToken.getName();
        String avatar = decodedToken.getPicture();

        // Khai báo biến ở đầu để tránh lỗi Scope (Cannot resolve symbol)
        String access;
        String refresh;
        String message;

        // 2. Kiểm tra sự tồn tại của người dùng trong hệ thống
        User user = userRepository.findByEmail(email).orElse(null);

        if (user != null) {
            // Trường hợp: Đã có tài khoản
            if (user.getStatus() == UserStatus.BANNED) {
                log.warn(">>> Truy cập bị từ chối: Tài khoản {} đã bị khóa", email);
                throw new RuntimeException("Tài khoản của bạn đã bị khóa!");
            }

            access = jwtUtil.generateAccessToken(user.getEmail(), user.getRole().name());
            refresh = jwtUtil.generateRefreshToken(user.getEmail());
            message = "Đăng nhập Google thành công!";
            log.info(">>> Người dùng {} đăng nhập thành công", email);
        } else {
            // Trường hợp: Đăng ký tự động cho người dùng mới
            log.info(">>> Đang tạo tài khoản mới cho: {}", email);

            Customer customer = new Customer();
            customer.setEmail(email);
            customer.setFullName(fullName);
            customer.setAvatar(avatar);
            customer.setRole(UserRole.CUSTOMER);
            customer.setStatus(UserStatus.ACTIVE);
            // Mật khẩu giả định cho tài khoản đăng ký qua Google
            customer.setPassword(passwordEncoder.encode("GOOGLE_AUTH_" + System.currentTimeMillis()));

            customer = customerRepository.save(customer);

            // Tự động khởi tạo giỏ hàng cho Customer mới
            Cart cart = new Cart();
            cart.setCustomer(customer);
            cartRepository.save(cart);

            access = jwtUtil.generateAccessToken(email, UserRole.CUSTOMER.name());
            refresh = jwtUtil.generateRefreshToken(email);
            message = "Đăng ký thành công bằng tài khoản Google!";
        }

        // 3. Trả về Response DTO
        return new AuthResponse(access, refresh, message);
    }
}
