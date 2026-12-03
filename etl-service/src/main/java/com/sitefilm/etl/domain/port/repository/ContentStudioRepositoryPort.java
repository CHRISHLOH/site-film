package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.ref.ContentStudio;

import java.util.List;

public interface ContentStudioRepositoryPort {
    void saveContentStudios(List<ContentStudio> contentStudios);
    void saveOneContentStudio(ContentStudio contentStudio);
}
