package com.ubi.pt.LojaComercial;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import com.ubi.pt.LojaComercial.config.JwtConfig;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.List;
import com.ubi.pt.LojaComercial.entities.User;
import com.ubi.pt.LojaComercial.repositories.UserRepository;

public class jwtAuthFilter extends OncePerRequestFilter {
    private final JwtConfig jwtConfig;
    private final UserRepository userRepository;

    public jwtAuthFilter(JwtConfig jwtConfig, UserRepository userRepository) {
        this.jwtConfig = jwtConfig;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String path = request.getServletPath();

        // System.out.println("Filtro ativado para a rota: " + request.getRequestURI());

        // Se for login, deixa passar sem verificar o JWT
        if (path.contains("/auth/login")) {
            filterChain.doFilter(request, response);
            return;
        }

        // inicializar o token vazio
        String token = null;

        // verificar se existem cookies para ir buscar o token
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("jwt_token".equals(cookie.getName())) {
                    token = cookie.getValue();
                }
            }
        }

        // verificar se o token existe e é válido
        if (token != null && jwtConfig.isTokenValid(token)) {
            String username = jwtConfig.getUsernameFromToken(token);

            User user = userRepository.findByEmail(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));

            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(username, null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole())));

            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            // avisa o resto de sistema que o utilizador esta autenticado
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        // passa para o proximo
        // e se o securityholdercontext nao estiver com autenticacao nao deixa aceder
        filterChain.doFilter(request, response);
    }
}
