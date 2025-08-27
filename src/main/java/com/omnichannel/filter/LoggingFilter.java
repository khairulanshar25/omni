package com.omnichannel.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;

public class LoggingFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws IOException, ServletException {
        // Log the request details
        System.out.println("LoggingFilter Incoming request: " + request.getMethod() + " " + request.getRequestURI());

        // Proceed with the next filter in the chain
        filterChain.doFilter(request, response);

        // Log the response details
        System.out.println("LoggingFilter Outgoing response: " + response.getStatus());
    }
    
}
