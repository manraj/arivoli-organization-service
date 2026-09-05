package com.arivoliacademy.organization.domain.repository;

import com.arivoliacademy.organization.domain.entity.TenantApplicationEntity;
import com.arivoliacademy.organization.domain.enums.ApplicationCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface TenantApplicationRepository extends JpaRepository<TenantApplicationEntity, String>, JpaSpecificationExecutor<TenantApplicationEntity> {

    Optional<TenantApplicationEntity> findByTenantIdAndApplicationCode(String tenantId, ApplicationCode applicationCode);

    List<TenantApplicationEntity> findByTenantId(String tenantId);

    boolean existsByTenantIdAndApplicationCode(String tenantId, ApplicationCode applicationCode);
}
