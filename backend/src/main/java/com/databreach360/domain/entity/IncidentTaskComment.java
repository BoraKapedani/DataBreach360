package com.databreach360.domain.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="Incident_Task_Comments", indexes=@Index(name="ix_task_comments_task",columnList="task_id, created_at"))
public class IncidentTaskComment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="task_id",nullable=false) private Long taskId;
    @Column(name="author_user_id",nullable=false) private Long authorUserId;
    @Column(nullable=false,length=2000) private String body;
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
    protected IncidentTaskComment(){}
    public IncidentTaskComment(Long taskId,Long authorUserId,String body){this.taskId=taskId;this.authorUserId=authorUserId;this.body=body;}
    @PrePersist void onCreate(){createdAt=Instant.now();}
    public Long getId(){return id;} public Long getTaskId(){return taskId;}
    public Long getAuthorUserId(){return authorUserId;} public String getBody(){return body;}
    public Instant getCreatedAt(){return createdAt;}
}
