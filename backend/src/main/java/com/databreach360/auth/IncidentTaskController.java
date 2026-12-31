package com.databreach360.auth;

import com.databreach360.auth.dto.*;
import com.databreach360.auth.service.IncidentTaskService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class IncidentTaskController {
    private final IncidentTaskService service;
    public IncidentTaskController(IncidentTaskService service){this.service=service;}
    @GetMapping("/incidents/{incidentId}/tasks")
    public List<IncidentTaskSummary> list(@PathVariable Long incidentId,Authentication auth){
        return service.list(incidentId,auth);
    }
    @PostMapping("/incidents/{incidentId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public IncidentTaskSummary create(@PathVariable Long incidentId,@Valid @RequestBody CreateIncidentTaskRequest req,
        Authentication auth,HttpServletRequest http){return service.create(incidentId,req,auth,http.getRemoteAddr());}
    @PatchMapping("/tasks/{taskId}")
    public IncidentTaskSummary update(@PathVariable Long taskId,@Valid @RequestBody UpdateIncidentTaskRequest req,
        Authentication auth,HttpServletRequest http){return service.update(taskId,req,auth,http.getRemoteAddr());}
    @GetMapping("/tasks/{taskId}/comments")
    public List<TaskCommentSummary> comments(@PathVariable Long taskId,Authentication auth){
        return service.comments(taskId,auth);
    }
    @PostMapping("/tasks/{taskId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskCommentSummary comment(@PathVariable Long taskId,@Valid @RequestBody CreateTaskCommentRequest req,
        Authentication auth,HttpServletRequest http){return service.comment(taskId,req,auth,http.getRemoteAddr());}
}
