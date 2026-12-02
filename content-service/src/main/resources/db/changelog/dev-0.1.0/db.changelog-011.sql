--liquibase formatted sql

--changeset site-film:movie-details-pk
--comment: PK на movie_details.content_id (1:1 с content, как у series_details); нужен для ON CONFLICT (content_id) в ETL
ALTER TABLE content_service.movie_details
    ADD CONSTRAINT pk_movie_details PRIMARY KEY (content_id);

DROP INDEX IF EXISTS content_service.idx_movie_details_content_id;
