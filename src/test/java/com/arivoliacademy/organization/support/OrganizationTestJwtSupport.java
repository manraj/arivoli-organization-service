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

    /** A tenant admin working in {@code tenantId}, holding every application permission the seed gives that role. */
    public static String tenantAdminToken(String tenantId) {
        return token(randomAuthUserId(), Set.of("TENANT_ADMIN"), Set.of(
                OrganizationPermissions.ORGANIZATION_TENANT_VIEW,
                OrganizationPermissions.ORGANIZATION_APPLICATION_VIEW,
                OrganizationPermissions.ORGANIZATION_APPLICATION_CREATE,
                OrganizationPermissions.ORGANIZATION_APPLICATION_UPDATE
        ), tenantId);
    }

    /** Store staff in {@code tenantId}: no organization permissions at all. */
    public static String staffToken(String tenantId) {
        return token(randomAuthUserId(), Set.of("STAFF"), Set.of(), tenantId);
    }

    /** An organization admin whose session is active at {@code organizationId}. */
    public static String orgAdminToken(String tenantId, String organizationId) {
        return activeLevelToken("ORG_ADMIN", tenantId, organizationId, null);
    }

    /** A store admin whose session is active at the store {@code organizationUnitId}. */
    public static String storeAdminToken(String tenantId, String organizationId, String organizationUnitId) {
        return activeLevelToken("ORG_UNIT_ADMIN", tenantId, organizationId, organizationUnitId);
    }

    private static String activeLevelToken(String role, String tenantId, String organizationId, String organizationUnitId) {
        return token(randomAuthUserId(), Set.of(role), Set.of(
                OrganizationPermissions.ORGANIZATION_VIEW,
                OrganizationPermissions.ORGANIZATION_UNIT_VIEW,
                OrganizationPermissions.ORGANIZATION_MEMBER_VIEW,
                OrganizationPermissions.ORGANIZATION_LOCATION_VIEW
        ), tenantId, organizationId, organizationUnitId);
    }

    private static String token(String authUserId, Set<String> roles, Set<String> permissions) {
        return token(authUserId, roles, permissions, null);
    }

    private static String token(String authUserId, Set<String> roles, Set<String> permissions, String tenantId) {
        return token(authUserId, roles, permissions, tenantId, null, null);
    }

    private static String token(
            String authUserId,
            Set<String> roles,
            Set<String> permissions,
            String tenantId,
            String organizationId,
            String organizationUnitId
    ) {
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer(ISSUER)
                .subject(authUserId)
                .claim(JwtClaimsExtractor.CLAIM_TENANT_ID, tenantId)
                .claim(JwtClaimsExtractor.CLAIM_ORGANIZATION_ID, organizationId)
                .claim(JwtClaimsExtractor.CLAIM_ORGANIZATION_UNIT_ID, organizationUnitId)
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
