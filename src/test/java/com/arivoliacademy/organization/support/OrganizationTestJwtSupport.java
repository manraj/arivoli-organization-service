package com.arivoliacademy.organization.support;

import com.arivoliacademy.maan.security.jwt.JwtClaimsExtractor;
import com.arivoliacademy.organization.config.OrganizationPermissions;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class OrganizationTestJwtSupport {

    private static final String TEST_SECRET = "test-secret-key-must-be-at-least-256-bits-long-for-hmac-sha256";
    private static final String ISSUER = "arivoli-academy";

    private OrganizationTestJwtSupport() {
    }

    public static String adminToken() {
        return adminToken(randomAuthUserId());
    }

    public static String adminToken(String authUserId) {
        return token(authUserId, Set.of("SUPER_ADMIN"), Set.of(
                OrganizationPermissions.ORGANIZATION_TENANT_VIEW,
                OrganizationPermissions.ORGANIZATION_TENANT_CREATE,
                OrganizationPermissions.ORGANIZATION_TENANT_UPDATE,
                OrganizationPermissions.ORGANIZATION_VIEW,
                OrganizationPermissions.ORGANIZATION_CREATE,
                OrganizationPermissions.ORGANIZATION_UPDATE,
                OrganizationPermissions.ORGANIZATION_UNIT_VIEW,
                OrganizationPermissions.ORGANIZATION_UNIT_CREATE,
                OrganizationPermissions.ORGANIZATION_UNIT_UPDATE,
                OrganizationPermissions.ORGANIZATION_MEMBER_VIEW,
                OrganizationPermissions.ORGANIZATION_MEMBER_CREATE,
                OrganizationPermissions.ORGANIZATION_MEMBER_UPDATE,
                OrganizationPermissions.ORGANIZATION_LOCATION_VIEW,
                OrganizationPermissions.ORGANIZATION_LOCATION_CREATE,
                OrganizationPermissions.ORGANIZATION_LOCATION_UPDATE,
                OrganizationPermissions.ORGANIZATION_APPLICATION_VIEW,
                OrganizationPermissions.ORGANIZATION_APPLICATION_CREATE,
                OrganizationPermissions.ORGANIZATION_APPLICATION_UPDATE
        ));
    }

    public static String userToken() {
        return token(randomAuthUserId(), Set.of("USER"), Set.of());
    }

    private static String token(String authUserId, Set<String> roles, Set<String> permissions) {
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer(ISSUER)
                .subject(authUserId)
                .claim(JwtClaimsExtractor.CLAIM_USERNAME, "user-" + authUserId.substring(0, 8))
                .claim(JwtClaimsExtractor.CLAIM_EMAIL, authUserId + "@example.com")
                .claim(JwtClaimsExtractor.CLAIM_DISPLAY_NAME, "Test Admin")
                .claim(JwtClaimsExtractor.CLAIM_ROLES, List.copyOf(roles))
                .claim(JwtClaimsExtractor.CLAIM_PERMISSIONS, List.copyOf(permissions))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(3600)))
                .signWith(signingKey())
                .compact();
    }

    public static String randomAuthUserId() {
        return UUID.randomUUID().toString();
    }

    private static SecretKey signingKey() {
        return Keys.hmacShaKeyFor(TEST_SECRET.getBytes(StandardCharsets.UTF_8));
    }
}
