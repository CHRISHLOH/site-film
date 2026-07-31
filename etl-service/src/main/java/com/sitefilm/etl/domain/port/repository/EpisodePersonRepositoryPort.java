package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.ref.EpisodePerson;

import java.util.List;

public interface EpisodePersonRepositoryPort {
    void saveEpisodePersons(List<EpisodePerson> persons);
    void saveOneEpisodePerson(EpisodePerson person);
}