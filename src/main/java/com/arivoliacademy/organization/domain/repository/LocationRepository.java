package com.arivoliacademy.organization.domain.repository;

import com.arivoliacademy.organization.domain.entity.LocationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface LocationRepository extends JpaRepository<LocationEntity, String>, JpaSpecificationExecutor<LocationEntity> {

    Optional<LocationEntity> findByOrganizationIdAndLocationCodeIgnoreCase(String organizationId, String locationCode);

    List<LocationEntity> findByOrganizationId(String organizationId);

    boolean existsByOrganizationIdAndLocationCodeIgnoreCase(String organizationId, String locationCode);

    boolean existsByOrganizationIdAndLocationCodeIgnoreCaseAndIdNot(String organizationId, String locationCode, String id);
}
