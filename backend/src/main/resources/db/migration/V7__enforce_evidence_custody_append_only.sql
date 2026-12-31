CREATE TRIGGER trg_Evidence_Custody_Events_AppendOnly
ON Evidence_Custody_Events
INSTEAD OF UPDATE, DELETE
AS
BEGIN
    SET NOCOUNT ON;
    THROW 51001, 'Evidence custody events are append-only and cannot be updated or deleted.', 1;
END;
