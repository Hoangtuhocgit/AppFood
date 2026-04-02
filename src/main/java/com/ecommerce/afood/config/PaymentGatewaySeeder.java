package com.ecommerce.afood.config;

import com.ecommerce.afood.model.PaymentGateway;
import com.ecommerce.afood.repository.PaymentGatewayRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentGatewaySeeder implements CommandLineRunner {

    private final PaymentGatewayRepository paymentGatewayRepository;

    @Override
    public void run(String... args) {
        seed("MOMO", "MoMo Wallet (Sandbox)", "Thanh toán ví MoMo");
        seed("VNPAY", "VNPAY Payment Gateway", "Thanh toán qua VNPAY QR");
        seed("ZALOPAY", "ZaloPay Wallet", "Ví điện tử ZaloPay");
        seed("SHOPEEPAY", "ShopeePay Wallet", "Ví điện tử ShopeePay");
    }

    private void seed(String code, String name, String desc) {
        if (paymentGatewayRepository.findByCode(code).isEmpty()) {
            PaymentGateway g = new PaymentGateway();
            g.setCode(code);
            g.setName(name);
            g.setDescription(desc);
            g.setActive(true);

            paymentGatewayRepository.save(g);  // Hibernate sẽ tự generate UUID
            System.out.println("🔹 Seeded Payment Gateway: " + code);
        }
    }
}
