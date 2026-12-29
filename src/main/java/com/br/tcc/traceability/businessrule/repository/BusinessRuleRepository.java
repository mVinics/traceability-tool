
package com.br.tcc.traceability.businessrule.repository;

import com.br.tcc.traceability.businessrule.entity.BusinessRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BusinessRuleRepository
        extends JpaRepository<BusinessRule, UUID> {

    boolean existsBySnapshot_Id(UUID snapshotId);

    List<BusinessRule> findBySnapshot_IdOrderByCodeAsc(
            UUID snapshotId);
}
