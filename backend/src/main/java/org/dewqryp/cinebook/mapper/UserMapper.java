package org.dewqryp.cinebook.mapper;

import org.dewqryp.cinebook.dto.request.user.UserRegisterRequest;
import org.dewqryp.cinebook.dto.request.user.UserUpdateRequest;
import org.dewqryp.cinebook.dto.response.user.UserResponse;
import org.dewqryp.cinebook.entity.User;

public class UserMapper {

    private UserMapper() {
    }

    public static UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getSecondName(),
                user.getCreatedAt()
        );
    }

    public static User toUser(UserRegisterRequest request, String encodedPassword) {
        return new User(
                request.email().trim().toLowerCase(java.util.Locale.ROOT),
                encodedPassword,
                request.firstName(),
                request.secondName()
        );
    }

    public static void updateUser(User user, UserUpdateRequest request) {
        user.setFirstName(request.firstName());
        user.setSecondName(request.secondName());
    }
}