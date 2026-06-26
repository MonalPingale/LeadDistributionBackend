package in.sp.main.service;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        System.out.println("==================================");
        System.out.println("REQUEST : " + request.getRequestURI());

        String authHeader = request.getHeader("Authorization");

        System.out.println("AUTH HEADER : " + authHeader);

        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            try {

                String token = authHeader.substring(7);

                System.out.println("TOKEN : " + token);

                Claims claims = jwtService.extractClaims(token);

                String email = claims.getSubject();
                String role = claims.get("role", String.class);

                System.out.println("EMAIL : " + email);
                System.out.println("ROLE : " + role);

                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                List.of(
                                        new SimpleGrantedAuthority(
                                                "ROLE_" + role)));

                SecurityContextHolder
                        .getContext()
                        .setAuthentication(auth);

                System.out.println("AUTHENTICATION SUCCESS");

            } catch (Exception e) {

                System.out.println("JWT ERROR : " + e.getMessage());
                e.printStackTrace();
            }

        } else {

            System.out.println("NO AUTH HEADER FOUND");
        }

        filterChain.doFilter(request, response);
    }
}
