
package com.br.tcc.traceability.businessrule.service;

import com.br.tcc.traceability.businessrule.dto.BusinessRuleResponse;
import com.br.tcc.traceability.businessrule.entity.BusinessRule;
import com.br.tcc.traceability.businessrule.repository.BusinessRuleRepository;
import com.br.tcc.traceability.importation.dto.ParsedBusinessRule;
import com.br.tcc.traceability.importation.parser.BusinessRuleMarkdownParser;
import com.br.tcc.traceability.snapshot.entity.ArtifactSnapshot;
import com.br.tcc.traceability.snapshot.repository.ArtifactSnapshotRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class BusinessRuleImportService {

    private final BusinessRuleMarkdownParser parser;
    private final BusinessRuleRepository ruleRepository;
    private final ArtifactSnapshotRepository snapshotRepository;

    public BusinessRuleImportService(
            BusinessRuleMarkdownParser parser,
            BusinessRuleRepository ruleRepository,
            ArtifactSnapshotRepository snapshotRepository) {

        this.parser = parser;
        this.ruleRepository = ruleRepository;
        this.snapshotRepository = snapshotRepository;
    }

    @Transactional
    public List<BusinessRuleResponse> importMarkdown(
            UUID projectId,
            UUID snapshotId,
            String markdown) {

        ArtifactSnapshot snapshot = findSnapshot(
                projectId, snapshotId);

        if (ruleRepository.existsBySnapshot_Id(snapshotId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Business rules already imported for this snapshot");
        }

        List<ParsedBusinessRule> parsedRules;

        try {
            parsedRules = parser.parse(markdown);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    exception.getMessage(),
                    exception);
        }

        List<BusinessRule> rules = parsedRules.stream()
                .map(parsed -> new BusinessRule(snapshot, parsed))
                .toList();

        return ruleRepository.saveAll(rules)
                .stream()
                .map(BusinessRuleResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BusinessRuleResponse> findAll(
            UUID projectId,
            UUID snapshotId) {

        findSnapshot(projectId, snapshotId);

        return ruleRepository
                .findBySnapshot_IdOrderByCodeAsc(snapshotId)
                .stream()
                .map(BusinessRuleResponse::from)
                .toList();
    }

    private ArtifactSnapshot findSnapshot(
            UUID projectId,
            UUID snapshotId) {

        ArtifactSnapshot snapshot = snapshotRepository
                .findById(snapshotId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Snapshot not found"));

        if (!snapshot.getProject().getId().equals(projectId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Snapshot does not belong to the project");
        }

        return snapshot;
    }
}
