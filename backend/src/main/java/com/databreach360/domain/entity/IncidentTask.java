package com.databreach360.domain.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="Incident_Tasks", indexes={
    @Index(name="ix_incident_tasks_incident", columnList="incident_id, created_at"),
    @Index(name="ix_incident_tasks_assignee", columnList="assigned_to_user_id, status")
})
public class IncidentTask {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="incident_id",nullable=false) private Long incidentId;
    @Column(nullable=false,length=180) private String title;
    @Column(length=3000) private String description;
    @Column(nullable=false,length=20) private String status="OPEN";
    @Column(name="assigned_to_user_id") private Long assignedToUserId;
    @Column(name="created_by_user_id",nullable=false) private Long createdByUserId;
    @Column(name="due_at") private Instant dueAt;
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    @Version private Long version;
    protected IncidentTask() {}
    public IncidentTask(Long incidentId,String title,String description,Long assignedToUserId,Long createdByUserId,Instant dueAt) {
        this.incidentId=incidentId; this.title=title; this.description=description;
        this.assignedToUserId=assignedToUserId; this.createdByUserId=createdByUserId; this.dueAt=dueAt;
    }
    @PrePersist void onCreate(){Instant now=Instant.now();createdAt=now;updatedAt=now;}
    @PreUpdate void onUpdate(){updatedAt=Instant.now();}
    public Long getId(){return id;} public Long getIncidentId(){return incidentId;}
    public String getTitle(){return title;} public String getDescription(){return description;}
    public String getStatus(){return status;} public Long getAssignedToUserId(){return assignedToUserId;}
    public Long getCreatedByUserId(){return createdByUserId;} public Instant getDueAt(){return dueAt;}
    public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
    public void update(String title,String description,Instant dueAt){this.title=title;this.description=description;this.dueAt=dueAt;}
    public void assign(Long userId){this.assignedToUserId=userId;}
    public void changeStatus(String status){this.status=status;}
}
