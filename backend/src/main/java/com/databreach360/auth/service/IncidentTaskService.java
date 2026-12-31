package com.databreach360.auth.service;

import com.databreach360.auth.dto.*;
import com.databreach360.domain.entity.*;
import com.databreach360.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Set;

@Service
public class IncidentTaskService {
    private static final Set<String> STATUSES=Set.of("OPEN","IN_PROGRESS","BLOCKED","COMPLETED","CANCELLED");
    private static final java.util.Map<String,Set<String>> TRANSITIONS=java.util.Map.of(
        "OPEN",Set.of("IN_PROGRESS","CANCELLED"),
        "IN_PROGRESS",Set.of("OPEN","BLOCKED","COMPLETED","CANCELLED"),
        "BLOCKED",Set.of("IN_PROGRESS","CANCELLED"),
        "COMPLETED",Set.of(),
        "CANCELLED",Set.of()
    );
    private static final Set<String> ASSIGNEE_ROLES=Set.of("INCIDENT_MANAGER","SECURITY_ANALYST","FORENSIC_INVESTIGATOR");
    private final IncidentRepository incidents;
    private final IncidentTaskRepository tasks;
    private final IncidentTaskCommentRepository comments;
    private final UserRepository users;
    private final IncidentHistoryRepository incidentHistory;
    private final AuditLogRepository audit;
    public IncidentTaskService(IncidentRepository incidents,IncidentTaskRepository tasks,
        IncidentTaskCommentRepository comments,UserRepository users,IncidentHistoryRepository incidentHistory,
        AuditLogRepository audit){this.incidents=incidents;this.tasks=tasks;this.comments=comments;
        this.users=users;this.incidentHistory=incidentHistory;this.audit=audit;}

    private User actor(Authentication auth){return users.findByEmailIgnoreCase(auth.getName())
        .orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));}
    private boolean allowed(Authentication auth,String permission){return auth.getAuthorities().stream()
        .anyMatch(a->a.getAuthority().equals(permission));}
    private Incident incident(Long id,User user){
        if(user.getRoles().stream().anyMatch(r->r.getCode().equals("CLIENT_REPRESENTATIVE"))){
            if(user.getClient()==null)throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            return incidents.findByIdAndClientId(id,user.getClient().getId())
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        }
        return incidents.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    private IncidentTask task(Long taskId,User user){
        IncidentTask t=tasks.findById(taskId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        incident(t.getIncidentId(),user);return t;
    }
    private void validateAssignee(Long id){
        if(id==null)return;
        User target=users.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Assignee not found."));
        if(!target.isEnabled() || target.getRoles().stream().noneMatch(r->ASSIGNEE_ROLES.contains(r.getCode())))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Assignee must be an active Incident Manager, Security Analyst, or Forensic Investigator.");
    }
    @Transactional(readOnly=true)
    public List<IncidentTaskSummary> list(Long incidentId,Authentication auth){
        if(!allowed(auth,"TASKS_READ"))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        User user=actor(auth);incident(incidentId,user);
        return tasks.findAllByIncidentIdOrderByCreatedAtDesc(incidentId).stream().map(IncidentTaskSummary::from).toList();
    }
    @Transactional
    public IncidentTaskSummary create(Long incidentId,CreateIncidentTaskRequest req,Authentication auth,String ip){
        if(!allowed(auth,"TASKS_MANAGE"))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        User user=actor(auth);Incident inc=incident(incidentId,user);validateAssignee(req.assignedToUserId());
        IncidentTask saved=tasks.save(new IncidentTask(incidentId,req.title().trim(),
            req.description()==null?null:req.description().trim(),req.assignedToUserId(),user.getId(),req.dueAt()));
        incidentHistory.save(new IncidentHistory(incidentId,user.getId(),"TASK_CREATED",
            inc.getStatus().name(),inc.getStatus().name(),"Task created: "+saved.getTitle()));
        audit.save(new AuditLog(user.getId(),"INCIDENT_TASK_CREATED","INCIDENT_TASK",
            saved.getId().toString(),"Created task for "+inc.getReferenceCode(),ip));
        return IncidentTaskSummary.from(saved);
    }
    @Transactional
    public IncidentTaskSummary update(Long taskId,UpdateIncidentTaskRequest req,Authentication auth,String ip){
        if(!allowed(auth,"TASKS_UPDATE"))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        User user=actor(auth);IncidentTask t=task(taskId,user);
        if(!STATUSES.contains(req.status()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Unsupported task status.");
        if(!TRANSITIONS.getOrDefault(t.getStatus(),Set.of()).contains(req.status()) && !t.getStatus().equals(req.status()))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Invalid task status transition: "+t.getStatus()+" -> "+req.status()+".");
        if(!allowed(auth,"TASKS_MANAGE") && !java.util.Objects.equals(t.getAssignedToUserId(),user.getId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only task managers or the assigned user may update this task.");
        if(!allowed(auth,"TASKS_MANAGE") && (req.assignedToUserId()!=null && !req.assignedToUserId().equals(t.getAssignedToUserId())))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only task managers may reassign tasks.");
        validateAssignee(req.assignedToUserId());
        t.update(req.title().trim(),req.description()==null?null:req.description().trim(),req.dueAt());
        if(allowed(auth,"TASKS_MANAGE"))t.assign(req.assignedToUserId());
        String previous=t.getStatus();t.changeStatus(req.status());
        incidentHistory.save(new IncidentHistory(t.getIncidentId(),user.getId(),"TASK_UPDATED",
            previous,req.status(),"Task updated: "+t.getTitle()));
        audit.save(new AuditLog(user.getId(),"INCIDENT_TASK_UPDATED","INCIDENT_TASK",
            t.getId().toString(),"Task status "+previous+" -> "+req.status(),ip));
        return IncidentTaskSummary.from(t);
    }
    @Transactional
    public TaskCommentSummary comment(Long taskId,CreateTaskCommentRequest req,Authentication auth,String ip){
        if(!allowed(auth,"TASKS_UPDATE") && !allowed(auth,"TASKS_MANAGE"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        User user=actor(auth);IncidentTask t=task(taskId,user);
        IncidentTaskComment saved=comments.save(new IncidentTaskComment(taskId,user.getId(),req.body().trim()));
        audit.save(new AuditLog(user.getId(),"INCIDENT_TASK_COMMENTED","INCIDENT_TASK",
            taskId.toString(),"Added task comment.",ip));
        return TaskCommentSummary.from(saved);
    }
    @Transactional(readOnly=true)
    public List<TaskCommentSummary> comments(Long taskId,Authentication auth){
        if(!allowed(auth,"TASKS_READ"))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        User user=actor(auth);task(taskId,user);
        return comments.findAllByTaskIdOrderByCreatedAtAsc(taskId).stream().map(TaskCommentSummary::from).toList();
    }
}
