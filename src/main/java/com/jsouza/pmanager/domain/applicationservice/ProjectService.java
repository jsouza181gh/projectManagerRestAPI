package com.jsouza.pmanager.domain.applicationservice;

import com.jsouza.pmanager.domain.entity.Member;
import com.jsouza.pmanager.domain.entity.Project;
import com.jsouza.pmanager.domain.exceptions.DuplicateProjectException;
import com.jsouza.pmanager.domain.exceptions.InvalidProjectStatusException;
import com.jsouza.pmanager.domain.exceptions.ProjectNotFoundException;
import com.jsouza.pmanager.domain.model.ProjectStatus;
import com.jsouza.pmanager.domain.repository.ProjectRepository;
import com.jsouza.pmanager.infrastructure.dto.SaveProjectDataDTO;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import static com.jsouza.pmanager.domain.model.ProjectStatus.*;
import static java.util.stream.Collectors.toList;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final MemberService memberService;

    @Transactional
    public Project createProject (SaveProjectDataDTO saveProjectData) {
        if (existsProjectWithName(saveProjectData.getName(), null)) {
            throw new DuplicateProjectException(saveProjectData.getName());
        }

        Project project = Project
                .builder()
                .name(saveProjectData.getName())
                .description(saveProjectData.getDescription())
                .initialDate(saveProjectData.getInitialDate())
                .finalDate(saveProjectData.getFinalDate())
                .status(PENDING)
                .build();

        projectRepository.save(project);

        addMembersToProject(saveProjectData.getMemberIds(), project);

        log.info("Project created: {}",project);
        return project;
    }

    public Project loadProject (String projectId) {
        return projectRepository
                .findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));
    }

    @Transactional
    public void deleteProject(String projectID) {
        Project project = loadProject(projectID);
        projectRepository.delete(project);
    }

    @Transactional
    public Project updateProject (String projectId, SaveProjectDataDTO saveProjectData) {
        if (existsProjectWithName(saveProjectData.getName(), projectId)) {
            throw new DuplicateProjectException(saveProjectData.getName());
        }

        Project project = loadProject(projectId);

        project.setName(saveProjectData.getName());
        project.setDescription(saveProjectData.getDescription());
        project.setInitialDate(saveProjectData.getInitialDate());
        project.setFinalDate(saveProjectData.getFinalDate());
        project.setStatus(convetToProjectStatus(saveProjectData.getStatus()));

        addMembersToProject(saveProjectData.getMemberIds(), project);

        return project;
    }

    private ProjectStatus convetToProjectStatus (String statusStr) {
        try {
            return  valueOf(statusStr);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new InvalidProjectStatusException(statusStr);
        }

    }

    private boolean existsProjectWithName (String name, String idToExclude) {
        return projectRepository.findByName(name)
                .filter(p -> !Objects.equals(p.getId(), idToExclude))
                .isPresent();
    }

    private void addMembersToProject (Set<String> memberIds, Project project) {
        List<Member> members = Optional
                .ofNullable(memberIds)
                .orElse(Set.of())
                .stream()
                .map(memberService::loadMemberById)
                .collect(toList());

        project.setMembers(members);
    }
}