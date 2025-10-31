-- Create materials table
CREATE TABLE materials (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500)
);

-- Create index
CREATE INDEX idx_materials_name ON materials(name);
