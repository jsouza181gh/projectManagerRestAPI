package com.jsouza.pmanager.domain.applicationservice;

import com.jsouza.pmanager.domain.entity.Member;
import com.jsouza.pmanager.domain.entity.Project;
import com.jsouza.pmanager.domain.entity.Task;
import com.jsouza.pmanager.domain.exceptions.InvalidTaskStatusException;
import com.jsouza.pmanager.domain.exceptions.TaskNotFoundException;
import com.jsouza.pmanager.domain.model.TaskStatus;
import com.jsouza.pmanager.domain.repository.TaskRepository;
import com.jsouza.pmanager.infrastructure.config.AppConfigProperties;
import com.jsouza.pmanager.infrastructure.dto.SaveTaskDataDTO;
import com.jsouza.pmanager.infrastructure.util.PaginationHelper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.jsouza.pmanager.domain.model.TaskStatus.*;
import static com.jsouza.pmanager.infrastructure.util.PaginationHelper.createPageable;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final ProjectService projectService;
    private final MemberService memberService;
    private final TaskRepository taskRepository;
    private final AppConfigProperties props;

    @Transactional
    public Task createTask (SaveTaskDataDTO saveTaskData) {
        Project project = getProjectIfPossible(saveTaskData.getProjectId());
        Member assignedMember = getMemberIfPossible(saveTaskData.getMemberId());

        Task task = Task
                .builder()
                .title(saveTaskData.getTitle())
                .description(saveTaskData.getDescription())
                .numberOfDays(saveTaskData.getNumberOfDays())
                .status(PENDING)
                .project(project)
                .assignedMember(assignedMember)
                .build();

        taskRepository.save(task);
        return task;
    }

    public Task loadTask(String taskId) {
        return taskRepository
                .findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));
    }

    @Transactional
    public void deleteTask(String taskId) {
        Task task = loadTask(taskId);
        taskRepository.delete(task);
    }

    @Transactional
    public Task updateTask (String taskId, SaveTaskDataDTO saveTaskData) {
        Project project = getProjectIfPossible(saveTaskData.getProjectId());
        Member member = getMemberIfPossible(saveTaskData.getMemberId());

        Task task = loadTask(taskId);

        task.setTitle(saveTaskData.getTitle());
        task.setDescription(saveTaskData.getDescription());
        task.setNumberOfDays(saveTaskData.getNumberOfDays());
        task.setStatus(convertToTaskStatus(saveTaskData.getStatus()));
        task.setProject(project);
        task.setAssignedMember(member);

        return task;
    }

    public Page<Task> findTasks (
            String projectId,
            String memberId,
            String statusStr,
            String partialTitle,
            Integer page,
            String directionStr,
            List<String> properties
    ) {
        return taskRepository.find(
                projectId,
                memberId,
                Optional.ofNullable(statusStr).map(this::convertToTaskStatus).orElse(null),
                partialTitle,
                createPageable(page, props.getGeneral().getPageSize(), directionStr, properties)
        );
    }

    private TaskStatus convertToTaskStatus (String statusStr) {
        try {
            return TaskStatus.valueOf(statusStr);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new InvalidTaskStatusException(statusStr);
        }
    }

    private @Nullable Project getProjectIfPossible(String projectId) {
        Project project = null;
        if (!Objects.isNull(projectId)) {
            project = projectService.loadProject(projectId);
        }
        return project;
    }

    private @Nullable Member getMemberIfPossible(String memberId) {
        Member assignedMember = null;
        if (!Objects.isNull(memberId)) {
            assignedMember = memberService.loadMemberById(memberId);
        }
        return assignedMember;
    }
}
