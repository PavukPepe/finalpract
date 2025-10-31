-- Create manufacturers table
CREATE TABLE manufacturers (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    country VARCHAR(100),
    description VARCHAR(500)
);

-- Create index
CREATE INDEX idx_manufacturers_name ON manufacturers(name);
