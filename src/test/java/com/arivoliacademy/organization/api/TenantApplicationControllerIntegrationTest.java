package com.arivoliacademy.organization.api;

import com.arivoliacademy.organization.support.OrganizationTestJwtSupport;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TenantApplicationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void enableApplicationAndListByTenant() throws Exception {
        String token = OrganizationTestJwtSupport.adminToken();
        String tenantId = createTenant(token, "APP_T1");

        mockMvc.perform(post("/v1/tenant-applications")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tenantId": "%s",
                                  "applicationCode": "ECOMMERCE"
                                }
                                """.formatted(tenantId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.applicationCode").value("ECOMMERCE"))
                .andExpect(jsonPath("$.data.status").value("ENABLED"));

        mockMvc.perform(get("/v1/tenants/" + tenantId + "/applications")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1));
    }

    @Test
    void duplicateTenantApplicationRejected() throws Exception {
        String token = OrganizationTestJwtSupport.adminToken();
        String tenantId = createTenant(token, "APP_T2");

        String body = """
                {
                  "tenantId": "%s",
                  "applicationCode": "EDUCATION"
                }
                """.formatted(tenantId);

        mockMvc.perform(post("/v1/tenant-applications")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/v1/tenant-applications")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void onlySuperAdminChangesApplicationsTenantAdminReads() throws Exception {
        String superToken = OrganizationTestJwtSupport.adminToken();
        String tenantId = createTenant(superToken, "APP_T3");
        String applicationId = enable(superToken, tenantId, "ECOMMERCE");
        String tenantToken = OrganizationTestJwtSupport.tenantAdminToken(tenantId);

        mockMvc.perform(post("/v1/tenant-applications")
                        .header("Authorization", "Bearer " + tenantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tenantId": "%s", "applicationCode": "EDUCATION"}
                                """.formatted(tenantId)))
                .andExpect(status().isForbidden());
        patchStatus(tenantToken, applicationId, "DISABLED").andExpect(status().isForbidden());

        patchStatus(superToken, applicationId, "DISABLED")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DISABLED"));

        mockMvc.perform(get("/v1/tenants/" + tenantId + "/applications")
                        .header("Authorization", "Bearer " + tenantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].status").value("DISABLED"));
    }

    @Test
    void anyUserOfTheTenantReadsEnabledCodesButNotAnotherTenants() throws Exception {
        String superToken = OrganizationTestJwtSupport.adminToken();
        String tenantId = createTenant(superToken, "APP_T4");
        String otherTenantId = createTenant(superToken, "APP_T5");
        enable(superToken, tenantId, "EDUCATION");
        String ecommerceId = enable(superToken, tenantId, "ECOMMERCE");
        enable(superToken, tenantId, "RECRUITMENT");
        patchStatus(superToken, ecommerceId, "DISABLED").andExpect(status().isOk());

        mockMvc.perform(get("/v1/tenants/" + tenantId + "/applications/enabled")
                        .header("Authorization", "Bearer " + OrganizationTestJwtSupport.staffToken(tenantId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0]").value("EDUCATION"))
                .andExpect(jsonPath("$.data[1]").value("RECRUITMENT"));

        mockMvc.perform(get("/v1/tenants/" + otherTenantId + "/applications/enabled")
                        .header("Authorization", "Bearer " + OrganizationTestJwtSupport.staffToken(tenantId)))
                .andExpect(status().isForbidden());
    }

    private String enable(String token, String tenantId, String applicationCode) throws Exception {
        MvcResult result = mockMvc.perform(post("/v1/tenant-applications")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tenantId": "%s", "applicationCode": "%s"}
                                """.formatted(tenantId, applicationCode)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).path("data").path("id").asText();
    }

    private ResultActions patchStatus(String token, String id, String status)
            throws Exception {
        return mockMvc.perform(patch("/v1/tenant-applications/" + id + "/status")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"status": "%s"}
                        """.formatted(status)));
    }

    private String createTenant(String token, String code) throws Exception {
        MvcResult result = mockMvc.perform(post("/v1/tenants")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tenantCode":"%s","name":"%s"}
                                """.formatted(code, code)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).path("data").path("id").asText();
    }
}
