package com.ecommerce.afood.util;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j // Giúp in log ra console IntelliJ để debug
public class FirebaseUtil {

    /**
     * Xác thực idToken từ Frontend gửi lên và trả về thông tin người dùng Google
     */
    public FirebaseToken verifyGoogleToken(String idToken) {
        try {
            // Xác thực token thông qua Firebase Admin SDK
            FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(idToken);
            log.info(">>> Xác thực Google thành công cho: {}", decodedToken.getEmail());
            return decodedToken;
        } catch (Exception e) {
            // Nếu token hết hạn hoặc sai, log sẽ hiện ở đây
            log.error(">>> Lỗi xác thực Token Google: {}", e.getMessage());
            return null;
        }
    }
}