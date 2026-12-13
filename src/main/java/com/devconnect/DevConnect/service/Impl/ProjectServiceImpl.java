package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberSummaryDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional
    public List<ProjectResponseDTO> getAllProjects() {
        List<ProjectResponseDTO> result = new ArrayList<>();
        for (Project project : projectRepository.findAll()) {
            result.add(toResponseDTO(project));
        }
        return result;
    }

    @Override
    @Transactional
    public ProjectResponseDTO getProjectById(Long projectId) {
        Project project = projectRepository.findById(projectId).orElse(null);
        return project == null ? null : toResponseDTO(project);
    }

    @Override
    @Transactional
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        List<ProjectResponseDTO> result = new ArrayList<>();
        for (Project project : projectRepository.findProjectsBySkill(skill)) {
            result.add(toResponseDTO(project));
        }
        return result;
    }

    @Override
    @Transactional
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        List<ProjectResponseDTO> result = new ArrayList<>();
        for (Project project : projectRepository.findByOwner_DeveloperId(developerId)) {
            result.add(toResponseDTO(project));
        }
        return result;
    }

    @Override
    @Transactional
    public ProjectResponseDTO addProject(CreateProjectRequestDTO requestDTO) {
        // Resolve the related id via the repository BEFORE assigning the
        // relationship -- never trust/build a Developer from client-supplied
        // fields other than its id.
        Developer owner = developerRepository.findById(requestDTO.getOwnerId()).orElse(null);
        if (owner == null) {
            return null;
        }

        Project project = new Project();
        project.setTitle(requestDTO.getTitle());
        project.setDescription(requestDTO.getDescription());
        project.setStatus(parseStatus(requestDTO.getStatus(), ProjectStatus.OPEN));
        project.setOwner(owner);

        Project saved = projectRepository.save(project);
        return toResponseDTO(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        Project project = projectRepository.findById(projectId).orElse(null);
        if (project == null) {
            return null;
        }

        Developer owner = developerRepository.findById(requestDTO.getOwnerId()).orElse(null);
        if (owner == null) {
            return null;
        }

        project.setTitle(requestDTO.getTitle());
        project.setDescription(requestDTO.getDescription());
        project.setStatus(parseStatus(requestDTO.getStatus(), project.getStatus()));
        project.setOwner(owner);

        Project saved = projectRepository.save(project);
        return toResponseDTO(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        Project project = projectRepository.findById(projectId).orElse(null);
        if (project == null) {
            return null;
        }

        if (requestDTO.getTitle() != null) {
            project.setTitle(requestDTO.getTitle());
        }
        if (requestDTO.getDescription() != null) {
            project.setDescription(requestDTO.getDescription());
        }
        if (requestDTO.getStatus() != null) {
            project.setStatus(parseStatus(requestDTO.getStatus(), project.getStatus()));
        }
        if (requestDTO.getOwnerId() != null) {
            Developer owner = developerRepository.findById(requestDTO.getOwnerId()).orElse(null);
            if (owner == null) {
                return null;
            }
            project.setOwner(owner);
        }

        Project saved = projectRepository.save(project);
        return toResponseDTO(saved);
    }

    // ─── Mapping helpers ───────────────────────────────────────────

    private ProjectStatus parseStatus(String rawStatus, ProjectStatus fallback) {
        if (rawStatus == null || rawStatus.isBlank()) {
            return fallback;
        }
        return ProjectStatus.valueOf(rawStatus.trim().toUpperCase());
    }

    private ProjectResponseDTO toResponseDTO(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.setProjectId(project.getProjectId());
        dto.setTitle(project.getTitle());
        dto.setDescription(project.getDescription());
        dto.setStatus(project.getStatus() == null ? null : project.getStatus().name());
        dto.setOwner(toDeveloperSummary(project.getOwner()));
        dto.setMembers(toMemberSummaries(project.getMembers()));
        dto.setCreatedAt(project.getCreatedAt());
        dto.setUpdatedAt(project.getUpdatedAt());
        return dto;
    }

    private DeveloperSummaryDTO toDeveloperSummary(Developer developer) {
        if (developer == null) {
            return null;
        }
        return new DeveloperSummaryDTO(developer.getDeveloperId(), developer.getName(), developer.getEmail());
    }

    private List<ProjectMemberSummaryDTO> toMemberSummaries(List<ProjectMember> members) {
        List<ProjectMemberSummaryDTO> result = new ArrayList<>();
        if (members == null) {
            return result;
        }
        for (ProjectMember member : members) {
            result.add(new ProjectMemberSummaryDTO(
                    toDeveloperSummary(member.getDeveloper()),
                    member.getMemberRole() == null ? null : member.getMemberRole().name(),
                    member.getJoinedAt()
            ));
        }
        return result;
    }
}
