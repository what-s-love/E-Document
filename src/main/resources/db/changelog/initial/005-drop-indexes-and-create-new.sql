DELETE FROM public.databasechangelog
WHERE filename = 'db/changelog/initial/004-create-column-indexes.sql';

DROP INDEX IF EXISTS idx_sessions_created_at;
DROP INDEX IF EXISTS idx_personal_data_iin;
DROP INDEX IF EXISTS idx_sessions_user_id;

