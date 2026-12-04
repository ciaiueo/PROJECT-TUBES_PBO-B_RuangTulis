package com.ruangtulis.util;

import com.ruangtulis.model.User;

//Class Session menyimpan data pengguna yang sedang login.
public class Session {

    private static User userLogin;

    public static void setUserLogin(User user) {
        userLogin = user;
    }

    public static User getUserLogin() {
        return userLogin;
    }

    public static boolean isLogin() {
        return userLogin != null;
    }

    public static void logout() {
        userLogin = null;
    }
}