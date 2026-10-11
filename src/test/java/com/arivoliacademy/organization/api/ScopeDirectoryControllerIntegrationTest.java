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
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ScopeDirectoryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void anySignedInUserGetsNamesAndParents() throws Exception {
        String adminToken = OrganizationTestJwtSupport.adminToken();
        String tenantId = create(adminToken, "/v1/tenants", """
                {"tenantCode":"DIR_T1","name":"Directory Tenant"}
                """);
        String orgId = create(adminToken, "/v1/organizations", """
                {"tenantId":"%s","organizationCode":"DIR_ORG","name":"Directory Org","type":"COMPANY"}
                """.formatted(tenantId));
        String unitId = create(adminToken, "/v1/organization-units", """
                {"tenantId":"%s","organizationId":"%s","unitCode":"DIR_U1","name":"Main Store","type":"DEPARTMENT"}
                """.formatted(tenantId, orgId));

        mockMvc.perform(post("/v1/scope-directory/lookup")
                        .header("Authorization", "Bearer " + OrganizationTestJwtSupport.userToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tenantIds":["%s"],"organizationIds":["%s"],"organizationUnitIds":["%s","missing-unit"]}
                                """.formatted(tenantId, orgId, unitId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tenants[0].name").value("Directory Tenant"))
                .andExpect(jsonPath("$.data.organizations[0].name").value("Directory Org"))
                .andExpect(jsonPath("$.data.organizations[0].tenantId").value(tenantId))
                .andExpect(jsonPath("$.data.organizationUnits.length()").value(1))
                .andExpect(jsonPath("$.data.organizationUnits[0].name").value("Main Store"))
                .andExpect(jsonPath("$.data.organizationUnits[0].organizationId").value(orgId))
                .andExpect(jsonPath("$.data.organizationUnits[0].tenantId").value(tenantId));
    }

    @Test
    void lookupRequiresSignIn() throws Exception {
        mockMvc.perform(post("/v1/scope-directory/lookup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tenantIds\":[\"any\"]}"))
                .andExpect(status().isUnauthorized());
    }

    private String create(String token, String path, String body) throws Exception {
        MvcResult result = mockMvc.perform(post(path)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).path("data").path("id").asText();
    }
}
