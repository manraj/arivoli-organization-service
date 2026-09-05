package com.arivoliacademy.organization.api;

import com.arivoliacademy.organization.support.OrganizationTestJwtSupport;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OrganizationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createOrganizationSuccess() throws Exception {
        String token = OrganizationTestJwtSupport.adminToken();
        String tenantId = createTenant(token, "ORG_T1");

        mockMvc.perform(post("/v1/organizations")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tenantId": "%s",
                                  "organizationCode": "hq",
                                  "name": "Headquarters",
                                  "type": "COMPANY"
                                }
                                """.formatted(tenantId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.organizationCode").value("HQ"));
    }

    @Test
    void duplicateCodeWithinTenantRejected() throws Exception {
        String token = OrganizationTestJwtSupport.adminToken();
        String tenantId = createTenant(token, "ORG_T2");
        createOrganization(token, tenantId, "SAME", "First");

        mockMvc.perform(post("/v1/organizations")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tenantId": "%s",
                                  "organizationCode": "same",
                                  "name": "Second",
                                  "type": "COMPANY"
                                }
                                """.formatted(tenantId)))
                .andExpect(status().isConflict());
    }

    @Test
    void sameCodeDifferentTenantsAllowed() throws Exception {
        String token = OrganizationTestJwtSupport.adminToken();
        String tenantA = createTenant(token, "ORG_TA");
        String tenantB = createTenant(token, "ORG_TB");
        createOrganization(token, tenantA, "SHARED", "Org A");

        mockMvc.perform(post("/v1/organizations")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tenantId": "%s",
                                  "organizationCode": "SHARED",
                                  "name": "Org B",
                                  "type": "COMPANY"
                                }
                                """.formatted(tenantB)))
                .andExpect(status().isCreated());
    }

    @Test
    void selfParentRejected() throws Exception {
        String token = OrganizationTestJwtSupport.adminToken();
        String tenantId = createTenant(token, "ORG_T3");
        String orgId = createOrganization(token, tenantId, "SELF", "Self Org");

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/v1/organizations/" + orgId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Self Org",
                                  "type": "COMPANY",
                                  "parentOrganizationId": "%s"
                                }
                                """.formatted(orgId)))
                .andExpect(status().isBadRequest());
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

    private String createOrganization(String token, String tenantId, String code, String name) throws Exception {
        MvcResult result = mockMvc.perform(post("/v1/organizations")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tenantId": "%s",
                                  "organizationCode": "%s",
                                  "name": "%s",
                                  "type": "COMPANY"
                                }
                                """.formatted(tenantId, code, name)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode data = objectMapper.readTree(result.getResponse().getContentAsString()).path("data");
        return data.path("id").asText();
    }
}
