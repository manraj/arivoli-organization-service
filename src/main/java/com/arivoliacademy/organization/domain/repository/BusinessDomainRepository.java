package com.arivoliacademy.organization.domain.repository;

import com.arivoliacademy.organization.domain.entity.BusinessDomainEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BusinessDomainRepository extends JpaRepository<BusinessDomainEntity, String> {

    List<BusinessDomainEntity> findAllByOrderBySortOrderAsc();
}
