package com.jsouza.pmanager.infrastructure.controller;

import com.jsouza.pmanager.domain.applicationservice.TaskService;
import com.jsouza.pmanager.domain.entity.Task;
import com.jsouza.pmanager.infrastructure.dto.SaveTaskDataDTO;
import com.jsouza.pmanager.infrastructure.dto.TaskDTO;
import com.jsouza.pmanager.infrastructure.util.SortProperties;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import static com.jsouza.pmanager.infrastructure.controller.RestConstants.PATH_TASKS;

@RestController
@RequestMapping(PATH_TASKS)
@RequiredArgsConstructor
public class TaskRestResource {

    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<TaskDTO> createTask(@RequestBody @Valid SaveTaskDataDTO saveTaskData) {
        Task task = taskService.createTask(saveTaskData);

        return ResponseEntity
                .created(URI.create(PATH_TASKS+"/"+ task.getId()))
                .body(TaskDTO.create(task));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskDTO> loadTask (@PathVariable("id") String taskId) {
        Task task= taskService.loadTask(taskId);
        return ResponseEntity.ok(TaskDTO.create(task));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable("id") String taskId) {
        taskService.deleteTask(taskId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskDTO> updateTask(
            @PathVariable("id") String taskId,
            @RequestBody @Valid SaveTaskDataDTO saveTaskData
    ) {
        Task task = taskService.updateTask(taskId,saveTaskData);
        return ResponseEntity.ok(TaskDTO.create(task));
    }

    @GetMapping
    public ResponseEntity<List<TaskDTO>> findTasks (
            @RequestParam(name = "projectId", required = false) String projectId,
            @RequestParam(name = "memberId", required = false) String memberId,
            @RequestParam(name = "status", required = false) String statusStr,
            @RequestParam(name = "partialTitle", required = false) String partialTitle,
            @RequestParam(name = "page", required = false) Integer page,
            @RequestParam(name = "direction", required = false) String direction,
            @RequestParam(name = "sort", required = false) SortProperties properties

    ) {
        Page<Task> tasks = taskService.findTasks(
                projectId,
                memberId,
                statusStr,
                partialTitle,
                page,
                direction,
                Optional
                        .ofNullable(properties)
                        .map(SortProperties::getSortPropertiesList)
                        .orElse(List.of())
        );
        return ResponseEntity.ok(tasks.stream().map(TaskDTO::create).toList());
    }
}
