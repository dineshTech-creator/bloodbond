package com.bloodbond.config;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/** Redirects to a login page when the required session attribute is missing. */
public class LoginInterceptor implements HandlerInterceptor {

    private final String sessionAttribute;
    private final String loginPath;

    public LoginInterceptor(String sessionAttribute, String loginPath) {
        this.sessionAttribute = sessionAttribute;
        this.loginPath = loginPath;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(sessionAttribute) == null) {
            response.sendRedirect(request.getContextPath() + loginPath);
            return false;
        }
        return true;
    }
}
