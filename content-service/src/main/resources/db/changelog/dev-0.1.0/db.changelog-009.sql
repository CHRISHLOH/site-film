--liquibase formatted sql

--changeset site-film:create-content-tags
--comment: Связь контента с каноническими тегами. rank — релевантность AniList (0-100), NULL для ручной разметки; is_spoiler — спойлер на уровне конкретного произведения (AniList isMediaSpoiler), общий спойлер хранится в tag.is_general_spoiler
CREATE TABLE IF NOT EXISTS content_service.content_tags (
    content_id BIGINT   NOT NULL,
    tag_id     SMALLINT NOT NULL,
    rank       SMALLINT,
    is_spoiler BOOLEAN  NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_content_tags_content FOREIGN KEY (content_id)
        REFERENCES content_service.content(id) ON DELETE CASCADE,
    CONSTRAINT fk_content_tags_tag FOREIGN KEY (tag_id)
        REFERENCES content_service.tag(id),
    CONSTRAINT pk_content_tags PRIMARY KEY (content_id, tag_id),
    CONSTRAINT chk_content_tags_rank CHECK (rank IS NULL OR rank BETWEEN 0 AND 100)
);

CREATE INDEX IF NOT EXISTS idx_content_tags_tag ON content_service.content_tags(tag_id);
CREATE INDEX IF NOT EXISTS idx_content_tags_rank ON content_service.content_tags(content_id, rank DESC);
