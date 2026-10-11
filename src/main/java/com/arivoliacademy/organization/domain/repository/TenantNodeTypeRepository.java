package com.arivoliacademy.organization.domain.repository;

import com.arivoliacademy.organization.domain.entity.TenantNodeTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TenantNodeTypeRepository extends JpaRepository<TenantNodeTypeEntity, String> {

    List<TenantNodeTypeEntity> findByTenantId(String tenantId);

    boolean existsByTenantIdAndTypeCode(String tenantId, String typeCode);
}
