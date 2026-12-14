CREATE TABLE owners (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    full_name NVARCHAR(150) NOT NULL,
    phone_number NVARCHAR(30) NOT NULL UNIQUE,
    email NVARCHAR(150) NULL,
    notes NVARCHAR(500) NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME()
);

CREATE TABLE pets (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    name NVARCHAR(100) NOT NULL,
    species NVARCHAR(50) NOT NULL,
    breed NVARCHAR(100) NULL,
    birth_date DATE NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
    CONSTRAINT fk_pets_owner FOREIGN KEY (owner_id) REFERENCES owners(id)
);

CREATE INDEX idx_pets_owner_id ON pets(owner_id);