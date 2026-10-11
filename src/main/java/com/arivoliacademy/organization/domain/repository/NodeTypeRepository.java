package com.arivoliacademy.organization.domain.repository;

import com.arivoliacademy.organization.domain.entity.NodeTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NodeTypeRepository extends JpaRepository<NodeTypeEntity, String> {

    List<NodeTypeEntity> findAllByOrderByLevelAscSortOrderAsc();
}
