CREATE INDEX idx_sessions_created_at ON session(created_at);
CREATE INDEX idx_personal_data_iin ON personal_data(iin);
CREATE INDEX idx_sessions_user_id ON session(user_id);