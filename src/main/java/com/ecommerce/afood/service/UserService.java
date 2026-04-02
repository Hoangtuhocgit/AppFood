package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.UserDto;
import com.ecommerce.afood.dto.UserProfileUpdateRequest;

import java.util.List;
import java.util.UUID;

/**
 * UserService
 * ------------
 * Cung cấp các thao tác quản lý người dùng:
 *  - Admin có thể tạo, cập nhật, xóa, và xem danh sách toàn bộ user.
 *  - User thường chỉ có thể xem và cập nhật thông tin cá nhân của chính mình.
 */
public interface UserService {

    /**
     * Tạo mới 1 user (chỉ dành cho ADMIN)
     * @param dto dữ liệu người dùng
     * @return UserDto đã được lưu
     */
    UserDto create(UserDto dto);

    /**
     * Lấy toàn bộ user trong hệ thống (ADMIN)
     * @return danh sách user
     */
    List<UserDto> getAll();

    /**
     * Lấy thông tin user theo ID (ADMIN hoặc chính chủ)
     * @param id id người dùng
     * @return thông tin người dùng
     */
    UserDto getById(UUID id);

    /**
     * Lấy user theo email (dùng cho GET /users/me)
     * @param email email người dùng
     * @return UserDto tương ứng
     */
    UserDto getByEmail(String email);

    /**
     * User tự cập nhật thông tin cá nhân (PUT /users/me)
     * @param email email người dùng đang đăng nhập
//     * @param dto dữ liệu cập nhật
     * @return UserDto sau khi cập nhật
     */
    UserDto updateMyProfile(String email, UserProfileUpdateRequest req);


    /**
     * Admin cập nhật thông tin user (role, status, v.v.)
     * @param id id của user cần cập nhật
     * @param dto dữ liệu cập nhật
     * @return UserDto sau khi cập nhật
     */
    UserDto adminUpdate(UUID id, UserDto dto);

    /**
     * Xóa 1 user (ADMIN)
     * @param id id user cần xóa
     */


    void delete(UUID id);

    void adminResetPassword(UUID userId, String newPassword);
}
