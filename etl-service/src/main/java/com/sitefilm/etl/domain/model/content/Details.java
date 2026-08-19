package com.sitefilm.etl.domain.model.content;

public sealed interface Details permits MovieDetails, SeriesDetails, AnimeDetails {}