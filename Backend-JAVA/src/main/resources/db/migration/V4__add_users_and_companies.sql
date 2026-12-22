CREATE TABLE companies (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(120) NOT NULL,
    slug NVARCHAR(80) NOT NULL UNIQUE,
    logo_url NVARCHAR(500) NULL,
    primary_color NVARCHAR(7) NOT NULL DEFAULT '#3B4856',
    secondary_color NVARCHAR(7) NOT NULL DEFAULT '#C68B4B',
    active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME()
);

CREATE TABLE users (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    company_id BIGINT NOT NULL,
    full_name NVARCHAR(150) NOT NULL,
    username NVARCHAR(60) NOT NULL UNIQUE,
    password_hash NVARCHAR(255) NOT NULL,
    role NVARCHAR(30) NOT NULL CONSTRAINT CK_users_role CHECK (role IN ('SUPER_ADMIN', 'ADMIN', 'STAFF')),
    active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),

    CONSTRAINT fk_users_company FOREIGN KEY (company_id) REFERENCES companies(id)
);

CREATE INDEX idx_users_company_id ON users(company_id);

ALTER TABLE owners
ADD company_id BIGINT NOT NULL;

ALTER TABLE owners
ADD CONSTRAINT fk_owners_company FOREIGN KEY (company_id) REFERENCES companies(id);

-- Delete the UNIQUE CONSTRAINTS added in V1 for phone number
DECLARE @constraintName NVARCHAR(200);
DECLARE @sql NVARCHAR(MAX);

SELECT @constraintName = kc.name
FROM sys.key_constraints kc
JOIN sys.index_columns ic ON kc.parent_object_id = ic.object_id AND kc.unique_index_id = ic.index_id
JOIN sys.columns c ON ic.object_id = c.object_id AND ic.column_id = c.column_id
WHERE kc.parent_object_id = OBJECT_ID('owners')
  AND kc.type = 'UQ'
  AND c.name = 'phone_number';

IF @constraintName IS NOT NULL
BEGIN
    SET @sql = N'ALTER TABLE owners DROP CONSTRAINT ' + QUOTENAME(@constraintName);
    EXEC sp_executesql @sql;
END;

ALTER TABLE owners
ADD CONSTRAINT unique_owners_phone_number_per_company UNIQUE (company_id, phone_number);