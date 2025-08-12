package com.parth.Skyshare.Security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.security.PublicKey;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;

@Component
@RequiredArgsConstructor
public class ClerkJwtAuthFilter extends OncePerRequestFilter {

    @Value("${clerk.issuer}")
    private String clerkIssuer;

    private final ClerkJwksProvider jwksProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 1️⃣ Skip JWT validation for webhooks
        if (request.getRequestURI().contains("/webhooks")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2️⃣ Extract Authorization header
        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing or invalid Authorization header");
            return;
        }

        try {
            // 3️⃣ Extract token
            String token = authorizationHeader.substring(7);

            // 4️⃣ Validate token format
            String[] chunks = token.split("\\.");
            if (chunks.length < 3) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid JWT token format");
                return;
            }

            // 5️⃣ Decode JWT header to get Key ID (kid)
            String headerJson = new String(Base64.getUrlDecoder().decode(chunks[0]));
            ObjectMapper mapper = new ObjectMapper();
            JsonNode headerNode = mapper.readTree(headerJson);

            if (!headerNode.has("kid")) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "JWT token missing 'kid' in header");
                return;
            }
            String keyId = headerNode.get("kid").asText();

            // 6️⃣ Get the public key from JWKS provider
            PublicKey publicKey = jwksProvider.getPublicKey(keyId);

            // 7️⃣ Parse & validate JWT using JJWT 0.12.6 syntax
            Claims claims = Jwts.parser()
                    .verifyWith(publicKey)
                    .clockSkewSeconds(60)
                    .requireIssuer(clerkIssuer)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            // 8️⃣ Create Spring Security authentication object
            String clerkId = claims.getSubject();
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            clerkId,
                            null,
                            Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"))
                    );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 9️⃣ Continue filter chain
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid JWT token: " + e.getMessage());
            return;
        }
    }
}


//@Component
//@RequiredArgsConstructor
//public class ClerkJwtAuthFilter extends OncePerRequestFilter {
//
//    @Value("${clerk.issuer}")
//    private String clerkIssuer;
//
//    private final ClerkJwksProvider JwksProvider;
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest request,
//                                    HttpServletResponse response,
//                                    FilterChain filterChain) throws ServletException, IOException {
//        if(request.getRequestURI().contains("/webhooks")){
//            filterChain.doFilter(request, response);
//            return;
//        }
//        String authorizationHeader = request.getHeader("Authorization");
//        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
//            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing or invalid Authorization header");
//            return;
//        }
//        try {
//            String token = authorizationHeader.substring(7);
//            String[] chunks = token.split("\\.");
//            if (chunks.length != 3) {
//                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid JWT token format");
//                return;
//            }
//
//            String header = new String(Base64.getUrlDecoder().decode(chunks[0]));
//            ObjectMapper mapper = new ObjectMapper();
//            JsonNode headerNode = mapper.readTree(header);
//
//            if(!headerNode.has("kid")) {
//                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "JWT token missing 'kid' in header");
//                return;
//            }
//            String keyId = headerNode.get("kid").asText();
//
//            PublicKey publicKey = JwksProvider.getPublicKey(keyId);
//
//            Claims claims = Jwts.parser()
//                    .verifyWith(publicKey)
//                    .clockSkewSeconds(60)
//                    .requireIssuer(clerkIssuer)
//                    .build()
//                    .parseSignedClaims(token)
//                    .getPayload();
//
//            String clerkId = claims.getSubject();
//
//            UsernamePasswordAuthenticationToken authentication =
//                    new UsernamePasswordAuthenticationToken(clerkId, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
//
//            SecurityContextHolder.getContext().setAuthentication(authentication);
//
//            filterChain.doFilter(request, response);
//
//
//
//        } catch (Exception e) {
//            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid JWT token: " + e.getMessage());
//            return;
//        }
//
//    }
//
//}
