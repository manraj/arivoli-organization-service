-- Portable DDL for H2 (MODE=PostgreSQL) and PostgreSQL

-- Platform catalog (D-10): business domains and the node types organizations and units are made of.
CREATE TABLE business_domains (
    code         VARCHAR(40)  NOT NULL PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    description  VARCHAR(255) NULL,
    sort_order   INT          NOT NULL DEFAULT 0
);

CREATE TABLE node_types (
    code         VARCHAR(40)  NOT NULL PRIMARY KEY,
    level        VARCHAR(30)  NOT NULL,
    name         VARCHAR(100) NOT NULL,
    plural_name  VARCHAR(100) NOT NULL,
    sort_order   INT          NOT NULL DEFAULT 0
);

CREATE TABLE node_type_capabilities (
    type_code   VARCHAR(40) NOT NULL,
    capability  VARCHAR(40) NOT NULL,
    CONSTRAINT pk_node_type_capabilities PRIMARY KEY (type_code, capability),
    CONSTRAINT fk_node_type_capabilities_type FOREIGN KEY (type_code) REFERENCES node_types (code)
);

-- Types a domain pre-selects when a tenant is created with it.
CREATE TABLE business_domain_node_types (
    domain_code  VARCHAR(40) NOT NULL,
    type_code    VARCHAR(40) NOT NULL,
    CONSTRAINT pk_business_domain_node_types PRIMARY KEY (domain_code, type_code),
    CONSTRAINT fk_business_domain_node_types_domain FOREIGN KEY (domain_code) REFERENCES business_domains (code),
    CONSTRAINT fk_business_domain_node_types_type FOREIGN KEY (type_code) REFERENCES node_types (code)
);

INSERT INTO business_domains (code, name, description, sort_order) VALUES
    ('GROCERY_RETAIL', 'Grocery & Retail', 'Grocery and retail stores selling online', 1),
    ('GENERAL', 'General', 'Any other business', 2);

INSERT INTO node_types (code, level, name, plural_name, sort_order) VALUES
    ('STORE', 'ORGANIZATION', 'Store', 'Stores', 1),
    ('COMPANY', 'ORGANIZATION', 'Company', 'Companies', 2),
    ('SECTION', 'ORGANIZATION_UNIT', 'Section', 'Sections', 1),
    ('COUNTER', 'ORGANIZATION_UNIT', 'Counter', 'Counters', 2),
    ('WAREHOUSE', 'ORGANIZATION_UNIT', 'Warehouse', 'Warehouses', 3),
    ('DEPARTMENT', 'ORGANIZATION_UNIT', 'Department', 'Departments', 4),
    ('TEAM', 'ORGANIZATION_UNIT', 'Team', 'Teams', 5);

INSERT INTO node_type_capabilities (type_code, capability) VALUES
    ('STORE', 'ONLINE_STORE');

INSERT INTO business_domain_node_types (domain_code, type_code) VALUES
    ('GROCERY_RETAIL', 'STORE'),
    ('GROCERY_RETAIL', 'SECTION'),
    ('GROCERY_RETAIL', 'COUNTER'),
    ('GROCERY_RETAIL', 'WAREHOUSE'),
    ('GENERAL', 'COMPANY'),
    ('GENERAL', 'DEPARTMENT'),
    ('GENERAL', 'TEAM');

CREATE TABLE tenants (
    id                    VARCHAR(36)  NOT NULL PRIMARY KEY,
    tenant_code           VARCHAR(50)  NOT NULL,
    name                  VARCHAR(150) NOT NULL,
    display_name          VARCHAR(200) NULL,
    status                VARCHAR(20)  NOT NULL,
    timezone              VARCHAR(64)  NULL,
    default_locale        VARCHAR(20)  NULL,
    business_domain_code  VARCHAR(40)  NOT NULL,
    created_by            VARCHAR(100) NOT NULL,
    created_date          TIMESTAMP(6) NOT NULL,
    updated_by            VARCHAR(100) NULL,
    updated_date          TIMESTAMP(6) NULL,
    version               BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT uk_tenants_tenant_code UNIQUE (tenant_code),
    CONSTRAINT fk_tenants_business_domain FOREIGN KEY (business_domain_code) REFERENCES business_domains (code)
);

CREATE INDEX idx_tenants_status ON tenants (status);

-- Types a tenant may create, with optional label overrides (e.g. "Pharmacy" for STORE).
CREATE TABLE tenant_node_types (
    id            VARCHAR(36)  NOT NULL PRIMARY KEY,
    tenant_id     VARCHAR(36)  NOT NULL,
    type_code     VARCHAR(40)  NOT NULL,
    label         VARCHAR(100) NULL,
    plural_label  VARCHAR(100) NULL,
    created_by    VARCHAR(100) NOT NULL,
    created_date  TIMESTAMP(6) NOT NULL,
    updated_by    VARCHAR(100) NULL,
    updated_date  TIMESTAMP(6) NULL,
    version       BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT uk_tenant_node_types_tenant_type UNIQUE (tenant_id, type_code),
    CONSTRAINT fk_tenant_node_types_tenant FOREIGN KEY (tenant_id) REFERENCES tenants (id),
    CONSTRAINT fk_tenant_node_types_type FOREIGN KEY (type_code) REFERENCES node_types (code)
);

CREATE INDEX idx_tenant_node_types_tenant_id ON tenant_node_types (tenant_id);

CREATE TABLE organizations (
    id                 VARCHAR(36)  NOT NULL PRIMARY KEY,
    tenant_id          VARCHAR(36)  NOT NULL,
    organization_code  VARCHAR(50)  NOT NULL,
    name               VARCHAR(150) NOT NULL,
    display_name       VARCHAR(200) NULL,
    type               VARCHAR(40)  NOT NULL,
    status             VARCHAR(20)  NOT NULL,
    attributes         ${json_type} NULL,
    created_by         VARCHAR(100) NOT NULL,
    created_date       TIMESTAMP(6) NOT NULL,
    updated_by         VARCHAR(100) NULL,
    updated_date       TIMESTAMP(6) NULL,
    version            BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT uk_organizations_tenant_code UNIQUE (tenant_id, organization_code),
    CONSTRAINT fk_organizations_tenant FOREIGN KEY (tenant_id) REFERENCES tenants (id),
    CONSTRAINT fk_organizations_type FOREIGN KEY (type) REFERENCES node_types (code)
);

CREATE INDEX idx_organizations_tenant_id ON organizations (tenant_id);
CREATE INDEX idx_organizations_tenant_status ON organizations (tenant_id, status);
CREATE INDEX idx_organizations_tenant_type ON organizations (tenant_id, type);

CREATE TABLE locations (
    id               VARCHAR(36)  NOT NULL PRIMARY KEY,
    tenant_id        VARCHAR(36)  NOT NULL,
    organization_id  VARCHAR(36)  NOT NULL,
    location_code    VARCHAR(50)  NOT NULL,
    name             VARCHAR(150) NOT NULL,
    type             VARCHAR(30)  NOT NULL,
    address_line1    VARCHAR(255) NULL,
    address_line2    VARCHAR(255) NULL,
    city             VARCHAR(100) NULL,
    state            VARCHAR(100) NULL,
    postal_code      VARCHAR(20)  NULL,
    country_code     VARCHAR(10)  NULL,
    timezone         VARCHAR(64)  NULL,
    status           VARCHAR(20)  NOT NULL,
    created_by       VARCHAR(100) NOT NULL,
    created_date     TIMESTAMP(6) NOT NULL,
    updated_by       VARCHAR(100) NULL,
    updated_date     TIMESTAMP(6) NULL,
    version          BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT uk_locations_org_code UNIQUE (organization_id, location_code),
    CONSTRAINT fk_locations_tenant FOREIGN KEY (tenant_id) REFERENCES tenants (id),
    CONSTRAINT fk_locations_organization FOREIGN KEY (organization_id) REFERENCES organizations (id)
);

CREATE INDEX idx_locations_tenant_id ON locations (tenant_id);
CREATE INDEX idx_locations_organization_id ON locations (organization_id);
CREATE INDEX idx_locations_org_status ON locations (organization_id, status);
CREATE INDEX idx_locations_type ON locations (type);

CREATE TABLE organization_units (
    id               VARCHAR(36)  NOT NULL PRIMARY KEY,
    tenant_id        VARCHAR(36)  NOT NULL,
    organization_id  VARCHAR(36)  NOT NULL,
    parent_unit_id   VARCHAR(36)  NULL,
    unit_code        VARCHAR(50)  NOT NULL,
    name             VARCHAR(150) NOT NULL,
    type             VARCHAR(40)  NOT NULL,
    status           VARCHAR(20)  NOT NULL,
    location_id      VARCHAR(36)  NULL,
    attributes       ${json_type} NULL,
    created_by       VARCHAR(100) NOT NULL,
    created_date     TIMESTAMP(6) NOT NULL,
    updated_by       VARCHAR(100) NULL,
    updated_date     TIMESTAMP(6) NULL,
    version          BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT uk_organization_units_org_code UNIQUE (organization_id, unit_code),
    CONSTRAINT fk_organization_units_tenant FOREIGN KEY (tenant_id) REFERENCES tenants (id),
    CONSTRAINT fk_organization_units_organization FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT fk_organization_units_parent FOREIGN KEY (parent_unit_id) REFERENCES organization_units (id),
    CONSTRAINT fk_organization_units_type FOREIGN KEY (type) REFERENCES node_types (code),
    CONSTRAINT fk_organization_units_location FOREIGN KEY (location_id) REFERENCES locations (id)
);

CREATE INDEX idx_organization_units_tenant_id ON organization_units (tenant_id);
CREATE INDEX idx_organization_units_organization_id ON organization_units (organization_id);
CREATE INDEX idx_organization_units_parent ON organization_units (parent_unit_id);
CREATE INDEX idx_organization_units_org_status ON organization_units (organization_id, status);
CREATE INDEX idx_organization_units_tenant_type ON organization_units (tenant_id, type);

CREATE TABLE organization_members (
    id                    VARCHAR(36)  NOT NULL PRIMARY KEY,
    tenant_id             VARCHAR(36)  NOT NULL,
    organization_id       VARCHAR(36)  NOT NULL,
    organization_unit_id  VARCHAR(36)  NULL,
    user_id               VARCHAR(36)  NOT NULL,
    member_type           VARCHAR(30)  NOT NULL,
    status                VARCHAR(20)  NOT NULL,
    joined_at             TIMESTAMP(6) NULL,
    created_by            VARCHAR(100) NOT NULL,
    created_date          TIMESTAMP(6) NOT NULL,
    updated_by            VARCHAR(100) NULL,
    updated_date          TIMESTAMP(6) NULL,
    version               BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT uk_organization_members_org_user UNIQUE (organization_id, user_id),
    CONSTRAINT fk_organization_members_tenant FOREIGN KEY (tenant_id) REFERENCES tenants (id),
    CONSTRAINT fk_organization_members_organization FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT fk_organization_members_unit FOREIGN KEY (organization_unit_id) REFERENCES organization_units (id)
);

CREATE INDEX idx_organization_members_tenant_id ON organization_members (tenant_id);
CREATE INDEX idx_organization_members_organization_id ON organization_members (organization_id);
CREATE INDEX idx_organization_members_user_id ON organization_members (user_id);
CREATE INDEX idx_organization_members_unit_id ON organization_members (organization_unit_id);

CREATE TABLE tenant_applications (
    id               VARCHAR(36)  NOT NULL PRIMARY KEY,
    tenant_id        VARCHAR(36)  NOT NULL,
    application_code VARCHAR(30)  NOT NULL,
    status           VARCHAR(20)  NOT NULL,
    enabled_at       TIMESTAMP(6) NULL,
    disabled_at      TIMESTAMP(6) NULL,
    created_by       VARCHAR(100) NOT NULL,
    created_date     TIMESTAMP(6) NOT NULL,
    updated_by       VARCHAR(100) NULL,
    updated_date     TIMESTAMP(6) NULL,
    version          BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT uk_tenant_applications_tenant_app UNIQUE (tenant_id, application_code),
    CONSTRAINT fk_tenant_applications_tenant FOREIGN KEY (tenant_id) REFERENCES tenants (id)
);

CREATE INDEX idx_tenant_applications_tenant_id ON tenant_applications (tenant_id);
