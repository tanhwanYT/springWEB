package com.tanhwanjungle.tanhwanjungle.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class RequestLoggingFilterConfig implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        if (request instanceof HttpServletRequest req) {
            System.out.println("[HTTP REQUEST] " + req.getMethod() + " " + req.getRequestURI() + " from " + req.getRemoteAddr());
        }
        chain.doFilter(request, response);
    }
}