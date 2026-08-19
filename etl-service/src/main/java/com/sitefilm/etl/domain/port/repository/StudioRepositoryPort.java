package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.studio.Studio;
import com.sitefilm.etl.domain.model.studio.StudioIds;

import java.util.List;

public interface StudioRepositoryPort {
    void saveStudios(List<Studio> studios);
    void saveOneStudio(Studio studio);
    List<StudioIds> getStudiosWithIds(List<Long> externalIds);
}
