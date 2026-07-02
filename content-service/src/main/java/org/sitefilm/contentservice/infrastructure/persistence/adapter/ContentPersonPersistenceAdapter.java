package org.sitefilm.contentservice.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.domain.port.out.DeleteContentPersonPort;
import org.sitefilm.contentservice.domain.port.out.LoadContentPersonPort;
import org.sitefilm.contentservice.domain.port.out.SaveContentPersonPort;
import org.sitefilm.contentservice.domain.relation.ContentPerson;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentPersonEntity;
import org.sitefilm.contentservice.infrastructure.persistence.mapper.ContentPersonEntityMapper;
import org.sitefilm.contentservice.infrastructure.persistence.repository.ContentPersonJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional
public class ContentPersonPersistenceAdapter
        implements LoadContentPersonPort, SaveContentPersonPort, DeleteContentPersonPort {

    private final ContentPersonJpaRepository repository;
    private final ContentPersonEntityMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<ContentPerson> findById(Long contentId, Long personId, Long careerId) {
        return repository.findById(ContentPersonEntity.Id.builder()
                        .contentId(contentId).personId(personId).careerId(careerId).build())
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContentPerson> findByContentId(Long contentId) {
        return mapper.toDomainList(repository.findByIdContentId(contentId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContentPerson> findByPersonId(Long personId) {
        return mapper.toDomainList(repository.findByIdPersonId(personId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContentPerson> findByContentIdAndCareerId(Long contentId, Long careerId) {
        return mapper.toDomainList(repository.findByIdContentIdAndIdCareerId(contentId, careerId));
    }

    @Override
    public ContentPerson save(ContentPerson contentPerson) {
        ContentPersonEntity existing = repository.findById(ContentPersonEntity.Id.builder()
                        .contentId(contentPerson.getContentId())
                        .personId(contentPerson.getPersonId())
                        .careerId(contentPerson.getCareerId())
                        .build())
                .orElse(null);
        return mapper.toDomain(repository.save(mapper.toEntity(contentPerson, existing)));
    }

    @Override
    public void deleteById(Long contentId, Long personId, Long careerId) {
        var id = ContentPersonEntity.Id.builder()
                .contentId(contentId).personId(personId).careerId(careerId).build();
        repository.deleteById(id);
    }

    @Override
    public void deleteAllByContentId(Long contentId) {
        repository.deleteByIdContentId(contentId);
    }
}