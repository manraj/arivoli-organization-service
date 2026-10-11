package com.arivoliacademy.organization.api;

import com.arivoliacademy.organization.support.OrganizationTestJwtSupport;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** List endpoints follow the session's active level (D-9), not just its tenant. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ActiveLevelListIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private final String superAdmin = OrganizationTestJwtSupport.adminToken();
    private String tenantId;
    private String orgA;
    private String orgB;
    private String storeA1;

    @BeforeEach
    void seedTwoOrganizations() throws Exception {
        tenantId = create("/v1/tenants", """
                {"tenantCode":"LEVEL_T","name":"Level Tenant"}
                """);
        orgA = createOrganization("LEVEL_ORG_A");
        orgB = createOrganization("LEVEL_ORG_B");
        storeA1 = createUnit(orgA, null, "A1");
        createUnit(orgA, storeA1, "A1_CHILD");
        createUnit(orgA, null, "A2");
        createUnit(orgB, null, "B1");
        createLocation(orgA, "LOC_A");
        createLocation(orgB, "LOC_B");
    }

    @Test
    void orgAdminListsOnlyTheirOrganization() throws Exception {
        String orgAdmin = OrganizationTestJwtSupport.orgAdminToken(tenantId, orgA);

        list(orgAdmin, "/v1/organizations")
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].id").value(orgA));
        list(orgAdmin, "/v1/tenants/" + tenantId + "/organizations")
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(orgA));
    }

    @Test
    void orgAdminSeesOnlyTheirOrganizationsUnitsAndLocations() throws Exception {
        String orgAdmin = OrganizationTestJwtSupport.orgAdminToken(tenantId, orgA);

        list(orgAdmin, "/v1/organization-units")
                .andExpect(jsonPath("$.data.totalElements").value(3))
                .andExpect(jsonPath("$.data.content[*].organizationId", everyItem(is(orgA))));
        list(orgAdmin, "/v1/locations")
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].organizationId").value(orgA));
    }

    @Test
    void orgAdminCannotListAnotherOrganization() throws Exception {
        String orgAdmin = OrganizationTestJwtSupport.orgAdminToken(tenantId, orgA);

        for (String path : new String[]{
                "/v1/organization-units?organizationId=" + orgB,
                "/v1/locations?organizationId=" + orgB,
                "/v1/organization-members?organizationId=" + orgB,
                "/v1/organizations/" + orgB + "/units",
                "/v1/organizations/" + orgB + "/locations"
        }) {
            mockMvc.perform(get(path).header("Authorization", "Bearer " + orgAdmin))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    void storeSessionSeesOnlyItsStoreAndUnitsBeneath() throws Exception {
        String storeAdmin = OrganizationTestJwtSupport.storeAdminToken(tenantId, orgA, storeA1);

        list(storeAdmin, "/v1/organization-units")
                .andExpect(jsonPath("$.data.totalElements").value(2));
        list(storeAdmin, "/v1/organizations/" + orgA + "/units")
                .andExpect(jsonPath("$.data.length()").value(2));
        list(storeAdmin, "/v1/organizations/" + orgA + "/units/tree")
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(storeA1))
                .andExpect(jsonPath("$.data[0].children.length()").value(1));
    }

    @Test
    void platformOwnerStillListsTheWholeTenant() throws Exception {
        list(superAdmin, "/v1/organization-units?tenantId=" + tenantId)
                .andExpect(jsonPath("$.data.totalElements").value(4));
        list(superAdmin, "/v1/locations?organizationId=" + orgB)
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    private ResultActions list(String token, String path) throws Exception {
        return mockMvc.perform(get(path).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    private String createOrganization(String code) throws Exception {
        return create("/v1/organizations", """
                {"tenantId":"%s","organizationCode":"%s","name":"%s","type":"COMPANY"}
                """.formatted(tenantId, code, code));
    }

    private String createUnit(String organizationId, String parentUnitId, String code) throws Exception {
        String parentJson = parentUnitId == null ? "null" : "\"" + parentUnitId + "\"";
        return create("/v1/organization-units", """
                {"tenantId":"%s","organizationId":"%s","parentUnitId":%s,"unitCode":"%s","name":"%s","type":"BRANCH"}
                """.formatted(tenantId, organizationId, parentJson, code, code));
    }

    private void createLocation(String organizationId, String code) throws Exception {
        create("/v1/locations", """
                {"tenantId":"%s","organizationId":"%s","locationCode":"%s","name":"%s","type":"STORE"}
                """.formatted(tenantId, organizationId, code, code));
    }

    private String create(String path, String body) throws Exception {
        MvcResult result = mockMvc.perform(post(path)
                        .header("Authorization", "Bearer " + superAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).path("data").path("id").asText();
    }
}
