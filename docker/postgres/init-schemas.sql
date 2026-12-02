-- Схемы сервисов создаются на уровне БД до старта приложений:
-- Liquibase (default-schema) и JPA требуют существующую схему ещё до первого changeset.
-- Скрипт отрабатывает только при первичной инициализации тома pgvector_data.
CREATE SCHEMA IF NOT EXISTS content_service;
CREATE SCHEMA IF NOT EXISTS ai_service;
CREATE SCHEMA IF NOT EXISTS user_service;
