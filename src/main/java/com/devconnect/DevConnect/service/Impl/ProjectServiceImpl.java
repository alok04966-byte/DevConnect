package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolutionHelper skillResolutionHelper;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillResolutionHelper skillResolutionHelper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolutionHelper = skillResolutionHelper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        Project project = findProjectOrThrow(id);
        return ProjectResponseDTO.from(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Skill query parameter must not be blank");
        }
        return projectRepository.findByTechStackSkillNameIgnoreCase(skill.trim())
                .stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        return projectRepository.findByDeveloperId(developerId)
                .stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO dto) {
        Developer owner = findDeveloperOrThrow(dto.getOwnerId());
        String title = dto.getProjectTitle().trim();

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperId(title, owner.getDeveloperId())) {
            throw new DuplicateResourceException(
                    "Developer " + owner.getDeveloperId() + " already owns a project titled '" + title + "'"
            );
        }

        Project project = new Project();
        project.setProjectTitle(title);
        project.setDescription(dto.getDescription().trim());
        project.setGithubUrl(trimToNull(dto.getGithubUrl()));
        project.setOwner(owner);
        project.setTechStack(skillResolutionHelper.resolveSkills(dto.getTechStackSkillIds()));

        List<ProjectMember> members = buildInitialMembers(project, owner, dto.getMembers());
        project.addMembers(members);

        Project saved = projectRepository.saveAndFlush(project);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO dto) {
        Project existing = findProjectOrThrow(id);
        Developer newOwner = findDeveloperOrThrow(dto.getOwnerId());
        String title = dto.getProjectTitle().trim();

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                title, newOwner.getDeveloperId(), id)) {
            throw new DuplicateResourceException(
                    "Developer " + newOwner.getDeveloperId() + " already owns another project titled '" + title + "'"
            );
        }

        Developer previousOwner = existing.getOwner();
        existing.setProjectTitle(title);
        existing.setDescription(dto.getDescription().trim());
        existing.setGithubUrl(trimToNull(dto.getGithubUrl()));
        existing.setOwner(newOwner);
        existing.setTechStack(skillResolutionHelper.resolveSkills(dto.getTechStackSkillIds()));
        syncOwnerMembership(existing, previousOwner, newOwner);

        Project saved = projectRepository.saveAndFlush(existing);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO dto) {
        Project existing = findProjectOrThrow(id);

        Developer targetOwner = existing.getOwner();
        Developer previousOwner = existing.getOwner();
        if (dto.isOwnerIdPresent()) {
            if (dto.getOwnerId() == null) {
                throw new BadRequestException("ownerId must not be null");
            }
            targetOwner = findDeveloperOrThrow(dto.getOwnerId());
        }

        String targetTitle = existing.getProjectTitle();
        if (dto.isProjectTitlePresent()) {
            targetTitle = requireNonBlank(dto.getProjectTitle(), "projectTitle");
        }

        if (dto.isProjectTitlePresent() || dto.isOwnerIdPresent()) {
            if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                    targetTitle, targetOwner.getDeveloperId(), id)) {
                throw new DuplicateResourceException(
                        "Developer " + targetOwner.getDeveloperId() + " already owns another project titled '" + targetTitle + "'"
                );
            }
        }

        existing.setProjectTitle(targetTitle);
        if (dto.isOwnerIdPresent()) {
            existing.setOwner(targetOwner);
            syncOwnerMembership(existing, previousOwner, targetOwner);
        }
        if (dto.isDescriptionPresent()) {
            existing.setDescription(requireNonBlank(dto.getDescription(), "description"));
        }
        if (dto.isGithubUrlPresent()) {
            existing.setGithubUrl(trimToNull(dto.getGithubUrl()));
        }
        if (dto.isTechStackSkillIdsPresent()) {
            existing.setTechStack(skillResolutionHelper.resolveSkills(dto.getTechStackSkillIds()));
        }

        Project saved = projectRepository.saveAndFlush(existing);
        return ProjectResponseDTO.from(saved);
    }

    private List<ProjectMember> buildInitialMembers(
            Project project,
            Developer owner,
            List<ProjectMemberRequestDTO> memberRequests) {
        List<ProjectMember> result = new ArrayList<>();
        Set<Long> seenDeveloperIds = new HashSet<>();

        if (memberRequests != null) {
            for (ProjectMemberRequestDTO req : memberRequests) {
                if (!seenDeveloperIds.add(req.getDeveloperId())) {
                    throw new DuplicateResourceException(
                            "Duplicate developerId " + req.getDeveloperId() + " in project members"
                    );
                }
                Developer memberDev = req.getDeveloperId().equals(owner.getDeveloperId())
                        ? owner
                        : findDeveloperOrThrow(req.getDeveloperId());
                ProjectMemberRole role = req.getDeveloperId().equals(owner.getDeveloperId())
                        ? ProjectMemberRole.OWNER
                        : req.getRole();
                result.add(new ProjectMember(memberDev, project, role));
            }
        }

        if (!seenDeveloperIds.contains(owner.getDeveloperId())) {
            result.add(new ProjectMember(owner, project, ProjectMemberRole.OWNER));
        }

        return result;
    }

    private void syncOwnerMembership(Project project, Developer previousOwner, Developer newOwner) {
        if (previousOwner != null && previousOwner.getDeveloperId().equals(newOwner.getDeveloperId())) {
            return;
        }
        List<ProjectMember> members = project.getMembers();
        if (members == null) {
            project.addMembers(List.of(new ProjectMember(newOwner, project, ProjectMemberRole.OWNER)));
            return;
        }

        boolean newOwnerPresent = false;
        for (ProjectMember member : members) {
            Long devId = member.getDeveloper().getDeveloperId();
            if (previousOwner != null && devId.equals(previousOwner.getDeveloperId())
                    && member.getRole() == ProjectMemberRole.OWNER) {
                member.setRole(ProjectMemberRole.ADMIN);
            }
            if (devId.equals(newOwner.getDeveloperId())) {
                member.setRole(ProjectMemberRole.OWNER);
                newOwnerPresent = true;
            }
        }
        if (!newOwnerPresent) {
            project.addMembers(List.of(new ProjectMember(newOwner, project, ProjectMemberRole.OWNER)));
        }
    }

    private Project findProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException(fieldName + " must not be null or blank");
        }
        return value.trim();
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
