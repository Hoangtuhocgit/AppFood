package com.ecommerce.afood.security;

import com.ecommerce.afood.enums.UserRole;
import com.ecommerce.afood.enums.UserStatus;
import com.ecommerce.afood.model.Cart;
import com.ecommerce.afood.model.Customer;
import com.ecommerce.afood.model.User;
import com.ecommerce.afood.repository.CartRepository;
import com.ecommerce.afood.repository.CustomerRepository;
import com.ecommerce.afood.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final CartRepository cartRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        // Lấy thông tin từ Google
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        String avatar = oAuth2User.getAttribute("picture");

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            // Logic Đăng ký mới (giống AuthServiceImpl cũ của bạn)
            Customer customer = new Customer();
            customer.setEmail(email);
            customer.setFullName(name);
            customer.setAvatar(avatar);
            customer.setRole(UserRole.CUSTOMER);
            customer.setStatus(UserStatus.ACTIVE);
            // Password giả vì dùng OAuth2
            customer.setPassword("GOOGLE_OAUTH2_" + System.currentTimeMillis());

            customer = customerRepository.save(customer);

            Cart cart = new Cart();
            cart.setCustomer(customer);
            cartRepository.save(cart);

            // Trả về User vừa tạo (cần map sang UserDetails nếu muốn chuẩn Security)
            return oAuth2User;
        } else {
            // Logic User cũ: Cập nhật thông tin nếu cần
            // Kiểm tra bị khóa hay không...
            if (user.getStatus() == UserStatus.BANNED) {
                throw new OAuth2AuthenticationException("Tài khoản đã bị khóa");
            }
            return oAuth2User;
        }
    }
}