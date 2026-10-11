package com.arivoliacademy.organization.domain.entity;

import com.arivoliacademy.organization.domain.enums.NodeLevel;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "node_types")
@Getter
@NoArgsConstructor
public class NodeTypeEntity {

    @Id
    @Column(length = 40)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NodeLevel level;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "plural_name", nullable = false, length = 100)
    private String pluralName;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "node_type_capabilities", joinColumns = @JoinColumn(name = "type_code"))
    @Column(name = "capability", length = 40)
    private Set<String> capabilities = new HashSet<>();
}
