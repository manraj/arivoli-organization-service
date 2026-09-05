package com.arivoliacademy.organization.domain.repository;

import com.arivoliacademy.organization.domain.entity.OrganizationMemberEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface OrganizationMemberRepository extends JpaRepository<OrganizationMemberEntity, String>, JpaSpecificationExecutor<OrganizationMemberEntity> {

    Optional<OrganizationMemberEntity> findByOrganizationIdAndUserId(String organizationId, String userId);

    List<OrganizationMemberEntity> findByUserId(String userId);

    List<OrganizationMemberEntity> findByOrganizationId(String organizationId);

    boolean existsByOrganizationIdAndUserId(String organizationId, String userId);
}
