package com.bancaffee.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AdminAccessFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String uri = request.getRequestURI();
        if (uri != null && uri.startsWith(request.getContextPath() + "/admin")) {
            HttpSession session = request.getSession(false);
            boolean loggedIn = session != null && session.getAttribute("UserId") != null;
            boolean admin = loggedIn && (
                    "ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role"))) ||
                    "ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("Role"))) ||
                    "ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("roleName"))) ||
                    "ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("RoleName")))
            );
            if (!loggedIn) {
                response.sendRedirect(request.getContextPath() + "/user/login");
                return;
            }
            if (!admin) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập trang quản trị.");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}
