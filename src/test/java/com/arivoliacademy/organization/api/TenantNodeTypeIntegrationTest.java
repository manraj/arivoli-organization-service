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

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TenantNodeTypeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void catalogListsSeededDomainsAndTypes() throws Exception {
        String token = OrganizationTestJwtSupport.adminToken();

        mockMvc.perform(get("/v1/business-domains").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].code").value("GROCERY_RETAIL"))
                .andExpect(jsonPath("$.data[0].typeCodes", hasItem("STORE")))
                .andExpect(jsonPath("$.data[1].code").value("GENERAL"));

        mockMvc.perform(get("/v1/node-types").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].code").value("STORE"))
                .andExpect(jsonPath("$.data[0].level").value("ORGANIZATION"))
                .andExpect(jsonPath("$.data[0].capabilities[0]").value("ONLINE_STORE"));
    }

    @Test
    void newTenantGetsDomainTemplateReadableByItsAdmin() throws Exception {
        String tenantId = createTenant("NT_T1", "GROCERY_RETAIL");

        mockMvc.perform(get("/v1/tenants/" + tenantId + "/node-types")
                        .header("Authorization", "Bearer " + OrganizationTestJwtSupport.tenantAdminToken(tenantId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.businessDomainCode").value("GROCERY_RETAIL"))
                .andExpect(jsonPath("$.data.types.length()").value(4))
                .andExpect(jsonPath("$.data.types[0].typeCode").value("STORE"))
                .andExpect(jsonPath("$.data.types[0].name").value("Store"))
                .andExpect(jsonPath("$.data.types[0].pluralName").value("Stores"))
                .andExpect(jsonPath("$.data.types[0].capabilities[0]").value("ONLINE_STORE"))
                .andExpect(jsonPath("$.data.types[1].typeCode").value("SECTION"));
    }

    @Test
    void tenantWithoutDomainDefaultsToGeneral() throws Exception {
        String tenantId = createTenant("NT_T2", null);

        mockMvc.perform(get("/v1/tenants/" + tenantId + "/node-types")
                        .header("Authorization", "Bearer " + OrganizationTestJwtSupport.adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.businessDomainCode").value("GENERAL"))
                .andExpect(jsonPath("$.data.types.length()").value(3))
                .andExpect(jsonPath("$.data.types[0].typeCode").value("COMPANY"));
    }

    @Test
    void otherTenantCannotRead() throws Exception {
        String tenantId = createTenant("NT_T3", "GROCERY_RETAIL");
        String otherTenantId = createTenant("NT_T3_OTHER", "GENERAL");

        mockMvc.perform(get("/v1/tenants/" + tenantId + "/node-types")
                        .header("Authorization", "Bearer " + OrganizationTestJwtSupport.tenantAdminToken(otherTenantId)))
                .andExpect(status().isForbidden());
    }

    @Test
    void superAdminRenamesAndNarrowsAllowedTypes() throws Exception {
        String token = OrganizationTestJwtSupport.adminToken();
        String tenantId = createTenant("NT_T4", "GROCERY_RETAIL");

        mockMvc.perform(put("/v1/tenants/" + tenantId + "/node-types")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"businessDomainCode":"GROCERY_RETAIL","types":[
                                  {"typeCode":"STORE","label":"Pharmacy","pluralLabel":"Pharmacies"},
                                  {"typeCode":"section"}
                                ]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.types.length()").value(2))
                .andExpect(jsonPath("$.data.types[0].name").value("Pharmacy"))
                .andExpect(jsonPath("$.data.types[0].pluralName").value("Pharmacies"))
                .andExpect(jsonPath("$.data.types[1].typeCode").value("SECTION"))
                .andExpect(jsonPath("$.data.types[1].name").value("Section"));

        String orgId = createOrganization(token, tenantId, "STORE");
        mockMvc.perform(post("/v1/organization-units")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tenantId":"%s","organizationId":"%s","unitCode":"C1","name":"Billing","type":"COUNTER"}
                                """.formatted(tenantId, orgId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void tenantAdminCannotChangeTypes() throws Exception {
        String tenantId = createTenant("NT_T5", "GROCERY_RETAIL");

        mockMvc.perform(put("/v1/tenants/" + tenantId + "/node-types")
                        .header("Authorization", "Bearer " + OrganizationTestJwtSupport.tenantAdminToken(tenantId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"businessDomainCode":"GENERAL"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void removingTypeInUseConflicts() throws Exception {
        String token = OrganizationTestJwtSupport.adminToken();
        String tenantId = createTenant("NT_T6", "GROCERY_RETAIL");
        createOrganization(token, tenantId, "STORE");

        mockMvc.perform(put("/v1/tenants/" + tenantId + "/node-types")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"businessDomainCode":"GROCERY_RETAIL","types":[{"typeCode":"SECTION"}]}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void unknownTypeOrDomainRejected() throws Exception {
        String token = OrganizationTestJwtSupport.adminToken();
        String tenantId = createTenant("NT_T7", "GENERAL");

        mockMvc.perform(put("/v1/tenants/" + tenantId + "/node-types")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"businessDomainCode":"GENERAL","types":[{"typeCode":"NOPE"}]}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/v1/tenants/" + tenantId + "/node-types")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"businessDomainCode":"NOPE"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void changingDomainWithoutTypesAppliesItsTemplate() throws Exception {
        String token = OrganizationTestJwtSupport.adminToken();
        String tenantId = createTenant("NT_T8", "GENERAL");

        mockMvc.perform(put("/v1/tenants/" + tenantId + "/node-types")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"businessDomainCode":"GROCERY_RETAIL"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.businessDomainCode").value("GROCERY_RETAIL"))
                .andExpect(jsonPath("$.data.types.length()").value(4))
                .andExpect(jsonPath("$.data.types[0].typeCode").value("STORE"));
    }

    private String createTenant(String code, String businessDomainCode) throws Exception {
        String domainJson = businessDomainCode == null ? "" : ",\"businessDomainCode\":\"" + businessDomainCode + "\"";
        MvcResult result = mockMvc.perform(post("/v1/tenants")
                        .header("Authorization", "Bearer " + OrganizationTestJwtSupport.adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tenantCode":"%s","name":"%s"%s}
                                """.formatted(code, code, domainJson)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).path("data").path("id").asText();
    }

    private String createOrganization(String token, String tenantId, String type) throws Exception {
        MvcResult result = mockMvc.perform(post("/v1/organizations")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tenantId":"%s","organizationCode":"SHOP","name":"Shop","type":"%s"}
                                """.formatted(tenantId, type)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).path("data").path("id").asText();
    }
}
