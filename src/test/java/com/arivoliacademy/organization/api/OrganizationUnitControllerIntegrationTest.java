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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OrganizationUnitControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createRootAndChildAndTree() throws Exception {
        String token = OrganizationTestJwtSupport.adminToken();
        String tenantId = createTenant(token, "UNIT_T1");
        String orgId = createOrganization(token, tenantId, "UNIT_ORG");
        String rootId = createUnit(token, tenantId, orgId, null, "ROOT", "Root Unit");

        mockMvc.perform(post("/v1/organization-units")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tenantId": "%s",
                                  "organizationId": "%s",
                                  "parentUnitId": "%s",
                                  "unitCode": "child",
                                  "name": "Child Unit",
                                  "type": "DEPARTMENT"
                                }
                                """.formatted(tenantId, orgId, rootId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.unitCode").value("CHILD"));

        mockMvc.perform(get("/v1/organizations/" + orgId + "/units/tree")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].unitCode").value("ROOT"))
                .andExpect(jsonPath("$.data[0].children.length()").value(1))
                .andExpect(jsonPath("$.data[0].children[0].unitCode").value("CHILD"));
    }

    @Test
    void parentFromOtherOrganizationRejected() throws Exception {
        String token = OrganizationTestJwtSupport.adminToken();
        String tenantId = createTenant(token, "UNIT_T2");
        String orgA = createOrganization(token, tenantId, "ORG_A");
        String orgB = createOrganization(token, tenantId, "ORG_B");
        String unitInA = createUnit(token, tenantId, orgA, null, "A1", "Unit A");

        mockMvc.perform(post("/v1/organization-units")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tenantId": "%s",
                                  "organizationId": "%s",
                                  "parentUnitId": "%s",
                                  "unitCode": "B1",
                                  "name": "Unit B",
                                  "type": "TEAM"
                                }
                                """.formatted(tenantId, orgB, unitInA)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void typeOutsideTenantAllowedTypesRejected() throws Exception {
        String token = OrganizationTestJwtSupport.adminToken();
        String tenantId = createTenant(token, "UNIT_T3");
        String orgId = createOrganization(token, tenantId, "UNIT_ORG3");

        mockMvc.perform(post("/v1/organization-units")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tenantId":"%s","organizationId":"%s","unitCode":"S1","name":"Dairy","type":"SECTION"}
                                """.formatted(tenantId, orgId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unitLinksToLocationOfSameOrganizationOnly() throws Exception {
        String token = OrganizationTestJwtSupport.adminToken();
        String tenantId = createTenant(token, "UNIT_T4");
        String orgA = createOrganization(token, tenantId, "LOC_ORG_A");
        String orgB = createOrganization(token, tenantId, "LOC_ORG_B");
        String locationInA = createLocation(token, tenantId, orgA, "SHOP_A");

        mockMvc.perform(post("/v1/organization-units")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tenantId":"%s","organizationId":"%s","unitCode":"T1","name":"Floor","type":"TEAM",
                                 "locationId":"%s"}
                                """.formatted(tenantId, orgA, locationInA)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.locationId").value(locationInA));

        mockMvc.perform(post("/v1/organization-units")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tenantId":"%s","organizationId":"%s","unitCode":"T2","name":"Floor","type":"TEAM",
                                 "locationId":"%s"}
                                """.formatted(tenantId, orgB, locationInA)))
                .andExpect(status().isBadRequest());
    }

    private String createLocation(String token, String tenantId, String orgId, String code) throws Exception {
        MvcResult result = mockMvc.perform(post("/v1/locations")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tenantId":"%s","organizationId":"%s","locationCode":"%s","name":"%s","type":"STORE"}
                                """.formatted(tenantId, orgId, code, code)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).path("data").path("id").asText();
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

    private String createUnit(String token, String tenantId, String orgId, String parentId, String code, String name)
            throws Exception {
        String parentJson = parentId == null ? "null" : "\"" + parentId + "\"";
        MvcResult result = mockMvc.perform(post("/v1/organization-units")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tenantId": "%s",
                                  "organizationId": "%s",
                                  "parentUnitId": %s,
                                  "unitCode": "%s",
                                  "name": "%s",
                                  "type": "DEPARTMENT"
                                }
                                """.formatted(tenantId, orgId, parentJson, code, name)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode data = objectMapper.readTree(result.getResponse().getContentAsString()).path("data");
        return data.path("id").asText();
    }
}
