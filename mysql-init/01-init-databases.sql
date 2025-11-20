-- Initialize databases for Blog Platform
-- This script runs when MySQL container starts for the first time

-- Create databases if they don't exist
CREATE DATABASE IF NOT EXISTS userdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS paymentdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Grant privileges
GRANT ALL PRIVILEGES ON userdb.* TO 'bloguser'@'%';
GRANT ALL PRIVILEGES ON paymentdb.* TO 'bloguser'@'%';
FLUSH PRIVILEGES;

-- Use userdb for user service tables
USE userdb;

-- Create indexes for better performance
-- (Tables will be auto-created by Hibernate, but we can add indexes here)

-- Use paymentdb for payment service tables
USE paymentdb;

-- Log successful initialization
SELECT 'Database initialization completed' AS status;
