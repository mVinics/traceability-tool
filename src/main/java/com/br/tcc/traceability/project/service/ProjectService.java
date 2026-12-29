
package com.br.tcc.traceability.project.service;

import com.br.tcc.traceability.project.dto.CreateProjectRequest;
import com.br.tcc.traceability.project.dto.ProjectResponse;
import com.br.tcc.traceability.project.entity.Project;
import com.br.tcc.traceability.project.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Transactional
    public ProjectResponse create(CreateProjectRequest request) {
        String name = request.name().trim();

        String description = request.description() == null
                ? null
                : request.description().trim();

        Project project = new Project(name, description);
        Project saved = projectRepository.save(project);

        return ProjectResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> findAll() {
        return projectRepository.findAll()
                .stream()
                .map(ProjectResponse::from)
                .toList();
    }
}
