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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
