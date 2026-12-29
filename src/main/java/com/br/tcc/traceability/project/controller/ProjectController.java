
package com.br.tcc.traceability.project.controller;

import com.br.tcc.traceability.project.dto.CreateProjectRequest;
import com.br.tcc.traceability.project.dto.ProjectResponse;
import com.br.tcc.traceability.project.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> create(
            @Valid @RequestBody CreateProjectRequest request) {

        ProjectResponse response = projectService.create(request);

        return ResponseEntity
                .created(URI.create("/api/v1/projects/" + response.id()))
                .body(response);
    }

    @GetMapping
    public List<ProjectResponse> findAll() {
        return projectService.findAll();
    }
}
