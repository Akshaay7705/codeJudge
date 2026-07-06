-- ============================================
-- Initialize databases for each microservice
-- Runs automatically on first PostgreSQL start
-- ============================================

CREATE DATABASE users_db;
CREATE DATABASE problems_db;
CREATE DATABASE submissions_db;
CREATE DATABASE leaderboard_db;

-- Grant privileges to the codejudge user
GRANT ALL PRIVILEGES ON DATABASE users_db TO codejudge;
GRANT ALL PRIVILEGES ON DATABASE problems_db TO codejudge;
GRANT ALL PRIVILEGES ON DATABASE submissions_db TO codejudge;
GRANT ALL PRIVILEGES ON DATABASE leaderboard_db TO codejudge;
