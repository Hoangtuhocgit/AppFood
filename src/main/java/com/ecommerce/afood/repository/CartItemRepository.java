package com.ecommerce.afood.repository;

import com.ecommerce.afood.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CartItemRepository extends JpaRepository<CartItem, UUID> {
    // lấy tất cả item thuộc 1 giỏ
    /**
     * Lấy tất cả item theo cartId (để hiển thị giỏ hàng)
     */
    List<CartItem> findByCartId(UUID cartId);

    /**
     * Xóa tất cả item thuộc cart (dùng khi checkout xong)
     */
    void deleteByCartId(UUID cartId);
}
