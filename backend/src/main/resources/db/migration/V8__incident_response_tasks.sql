CREATE TABLE Incident_Tasks (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    incident_id BIGINT NOT NULL,
    title NVARCHAR(180) NOT NULL,
    description NVARCHAR(3000) NULL,
    status NVARCHAR(20) NOT NULL CONSTRAINT df_incident_tasks_status DEFAULT 'OPEN',
    assigned_to_user_id BIGINT NULL,
    created_by_user_id BIGINT NOT NULL,
    due_at DATETIME2 NULL,
    created_at DATETIME2 NOT NULL,
    updated_at DATETIME2 NOT NULL,
    version BIGINT NULL,
    CONSTRAINT fk_incident_tasks_incident FOREIGN KEY (incident_id) REFERENCES Incidents(id),
    CONSTRAINT fk_incident_tasks_assignee FOREIGN KEY (assigned_to_user_id) REFERENCES Users(id),
    CONSTRAINT fk_incident_tasks_creator FOREIGN KEY (created_by_user_id) REFERENCES Users(id),
    CONSTRAINT ck_incident_tasks_status CHECK (status IN ('OPEN','IN_PROGRESS','BLOCKED','COMPLETED','CANCELLED'))
);
CREATE INDEX ix_incident_tasks_incident ON Incident_Tasks(incident_id, created_at);
CREATE INDEX ix_incident_tasks_assignee ON Incident_Tasks(assigned_to_user_id, status);

CREATE TABLE Incident_Task_Comments (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    task_id BIGINT NOT NULL,
    author_user_id BIGINT NOT NULL,
    body NVARCHAR(2000) NOT NULL,
    created_at DATETIME2 NOT NULL,
    CONSTRAINT fk_task_comments_task FOREIGN KEY (task_id) REFERENCES Incident_Tasks(id),
    CONSTRAINT fk_task_comments_author FOREIGN KEY (author_user_id) REFERENCES Users(id)
);
CREATE INDEX ix_task_comments_task ON Incident_Task_Comments(task_id, created_at);
