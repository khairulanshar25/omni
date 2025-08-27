package com.omnichannel.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class AuthFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws IOException, ServletException {
        // Log the request details
        System.out.println("AuthFilter Incoming request: " + request.getMethod() + " " + request.getRequestURI());

        // Proceed with the next filter in the chain
        filterChain.doFilter(request, response);

        // Log the response details
        System.out.println("AuthFilter Outgoing response: " + response.getStatus());
    }

}
