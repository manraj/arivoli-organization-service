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
class LocationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createLocationSuccess() throws Exception {
        String token = OrganizationTestJwtSupport.adminToken();
        String tenantId = createTenant(token, "LOC_T1");
        String orgId = createOrganization(token, tenantId, "LOC_ORG");

        mockMvc.perform(post("/v1/locations")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tenantId": "%s",
                                  "organizationId": "%s",
                                  "locationCode": "store-1",
                                  "name": "Main Store",
                                  "type": "STORE",
                                  "city": "Chennai"
                                }
                                """.formatted(tenantId, orgId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.locationCode").value("STORE-1"));
    }

    @Test
    void duplicateLocationCodeInOrgRejected() throws Exception {
        String token = OrganizationTestJwtSupport.adminToken();
        String tenantId = createTenant(token, "LOC_T2");
        String orgId = createOrganization(token, tenantId, "LOC_ORG2");

        String body = """
                {
                  "tenantId": "%s",
                  "organizationId": "%s",
                  "locationCode": "HQ",
                  "name": "HQ One",
                  "type": "HEAD_OFFICE"
                }
                """.formatted(tenantId, orgId);

        mockMvc.perform(post("/v1/locations")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/v1/locations")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());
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

    private String createOrganization(String token, String tenantId, String code) throws Exception {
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
                                """.formatted(tenantId, code, code)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).path("data").path("id").asText();
    }
}
