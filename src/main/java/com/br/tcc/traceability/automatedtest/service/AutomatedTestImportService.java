
package com.br.tcc.traceability.automatedtest.service;

import com.br.tcc.traceability.automatedtest.dto.AutomatedTestResponse;
import com.br.tcc.traceability.automatedtest.entity.AutomatedTest;
import com.br.tcc.traceability.automatedtest.repository.AutomatedTestRepository;
import com.br.tcc.traceability.importation.dto.ParsedAutomatedTest;
import com.br.tcc.traceability.importation.parser.JUnitTestParser;
import com.br.tcc.traceability.snapshot.entity.ArtifactSnapshot;
import com.br.tcc.traceability.snapshot.repository.ArtifactSnapshotRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class AutomatedTestImportService {

    private static final int MAX_JAVA_FILES = 500;
    private static final int MAX_FILE_BYTES = 1_000_000;
    private static final int MAX_TOTAL_BYTES = 10_000_000;

    private final JUnitTestParser parser;
    private final AutomatedTestRepository testRepository;
    private final ArtifactSnapshotRepository snapshotRepository;

    public AutomatedTestImportService(
            JUnitTestParser parser,
            AutomatedTestRepository testRepository,
            ArtifactSnapshotRepository snapshotRepository) {

        this.parser = parser;
        this.testRepository = testRepository;
        this.snapshotRepository = snapshotRepository;
    }

    @Transactional
    public List<AutomatedTestResponse> importZip(
            UUID projectId,
            UUID snapshotId,
            InputStream inputStream) throws IOException {

        ArtifactSnapshot snapshot =
                findSnapshot(projectId, snapshotId);

        if (testRepository.existsBySnapshot_Id(snapshotId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Automated tests already imported");
        }

        List<ParsedAutomatedTest> parsed =
                extractTests(inputStream);

        if (parsed.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No JUnit test methods found");
        }

        Set<String> identifiers = new HashSet<>();

        for (ParsedAutomatedTest test : parsed) {
            if (!identifiers.add(test.identifier())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate test identifier: "
                                + test.identifier());
            }
        }

        List<AutomatedTest> entities = parsed.stream()
                .map(test -> new AutomatedTest(snapshot, test))
                .toList();

        return testRepository.saveAll(entities)
                .stream()
                .map(AutomatedTestResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AutomatedTestResponse> findAll(
            UUID projectId, UUID snapshotId) {

        findSnapshot(projectId, snapshotId);

        return testRepository
                .findBySnapshot_IdOrderByIdentifierAsc(snapshotId)
                .stream()
                .map(AutomatedTestResponse::from)
                .toList();
    }

    private List<ParsedAutomatedTest> extractTests(
            InputStream inputStream) throws IOException {

        List<ParsedAutomatedTest> results = new ArrayList<>();
        Set<String> paths = new HashSet<>();

        int javaFileCount = 0;
        int totalBytes = 0;

        try (ZipInputStream zip = new ZipInputStream(
                inputStream, StandardCharsets.UTF_8)) {

            ZipEntry entry;

            while ((entry = zip.getNextEntry()) != null) {

                String path = entry.getName().replace('\\', '/');

                if (path.startsWith("/")
                        || path.equals("..")
                        || path.startsWith("../")
                        || path.contains("/../")) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid ZIP entry path");
                }

                if (entry.isDirectory()
                        || !path.endsWith(".java")) {
                    zip.closeEntry();
                    continue;
                }

                javaFileCount++;

                if (javaFileCount > MAX_JAVA_FILES) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Too many Java files");
                }

                if (!paths.add(path)) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Duplicate Java file path: " + path);
                }

                byte[] bytes = zip.readNBytes(
                        MAX_FILE_BYTES + 1);

                if (bytes.length > MAX_FILE_BYTES) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Java file too large: " + path);
                }

                totalBytes += bytes.length;

                if (totalBytes > MAX_TOTAL_BYTES) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "ZIP content exceeds limit");
                }

                String source = new String(
                        bytes, StandardCharsets.UTF_8);

                try {
                    results.addAll(parser.parse(source, path));
                } catch (RuntimeException exception) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid Java source: " + path,
                            exception);
                }

                zip.closeEntry();
            }
        } catch (java.util.zip.ZipException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid ZIP archive", exception);
        }

        if (javaFileCount == 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "ZIP contains no Java files");
        }

        return results;
    }

    private ArtifactSnapshot findSnapshot(
            UUID projectId, UUID snapshotId) {

        ArtifactSnapshot snapshot = snapshotRepository
                .findById(snapshotId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Snapshot not found"));

        if (!snapshot.getProject().getId().equals(projectId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Snapshot does not belong to project");
        }

        return snapshot;
    }
}
