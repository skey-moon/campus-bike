package com.campusbike.common.auth;

import com.campusbike.common.exception.ForbiddenException;
import com.campusbike.user.User;
import com.campusbike.user.UserRole;

public final class AuthGuards {
    private AuthGuards() {
    }

    public static User requireUser() {
        User user = AuthContext.get();
        if (user == null) {
            throw new ForbiddenException("未登录");
        }
        return user;
    }

    public static void requireAdmin() {
        User user = requireUser();
        if (user.getRole() != UserRole.ADMIN) {
            throw new ForbiddenException("无权限");
        }
    }
}
