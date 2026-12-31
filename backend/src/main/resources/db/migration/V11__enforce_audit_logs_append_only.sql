CREATE TRIGGER trg_Audit_Logs_AppendOnly
ON Audit_Logs
INSTEAD OF UPDATE, DELETE
AS
BEGIN
    SET NOCOUNT ON;
    THROW 51002, 'Audit logs are append-only and cannot be updated or deleted.', 1;
END;
