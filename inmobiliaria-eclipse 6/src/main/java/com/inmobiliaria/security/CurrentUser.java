package com.inmobiliaria.security;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class CurrentUser {

    private final HttpSession session;

    public CurrentUser(HttpSession session) {
        this.session = session;
    }

    public Integer getId() {
        Integer id = (Integer) session.getAttribute("userId");
        if (id == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return id;
    }

    public String getRole() {
        return (String) session.getAttribute("role");
    }

    public boolean isLoggedIn() {
        return session.getAttribute("userId") != null;
    }

    public boolean isAdmin() {
        return "ADMIN".equals(getRole());
    }
}
