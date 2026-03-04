CREATE TABLE users (
  id UUID PRIMARY KEY,
  email VARCHAR(255) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  first_name VARCHAR(255),
  last_name VARCHAR(255),
  role VARCHAR(50),
  enabled BOOLEAN,
  created_at TIMESTAMP
);

CREATE TABLE verification_token (
  id UUID PRIMARY KEY,
  token VARCHAR(255) NOT NULL UNIQUE,
  user_id UUID,
  expires_at TIMESTAMP,
  CONSTRAINT fk_verification_user FOREIGN KEY (user_id) REFERENCES users(id)
);
