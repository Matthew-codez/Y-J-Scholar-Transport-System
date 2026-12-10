package com.ywshuttle.transport.factory;

import com.ywshuttle.transport.domain.UserAccount;

public class UserAccountFactory {
    public static UserAccount createUserAccount(String username, String email, String password, String role) {
        return new UserAccount(username, email, password, role);
    }
}
