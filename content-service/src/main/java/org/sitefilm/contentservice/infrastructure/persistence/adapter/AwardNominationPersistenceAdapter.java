package org.sitefilm.contentservice.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.domain.award.AwardNomination;
import org.sitefilm.contentservice.domain.award.AwardNominationPerson;
import org.sitefilm.contentservice.domain.award.AwardNominationTranslation;
import org.sitefilm.contentservice.domain.port.out.DeleteAwardNominationPort;
import org.sitefilm.contentservice.domain.port.out.LoadAwardNominationPort;
import org.sitefilm.contentservice.domain.port.out.SaveAwardNominationPort;
import org.sitefilm.contentservice.infrastructure.persistence.entity.AwardNominationEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.AwardNominationPersonEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.AwardNominationTranslationEntity;
import org.sitefilm.contentservice.infrastructure.persistence.mapper.AwardEntityMapper;
import org.sitefilm.contentservice.infrastructure.persistence.repository.AwardNominationJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.AwardNominationPersonJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.AwardNominationTranslationJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Transactional
public class AwardNominationPersistenceAdapter
        implements LoadAwardNominationPort, SaveAwardNominationPort, DeleteAwardNominationPort {

    private final AwardNominationJpaRepository nominationJpaRepository;
    private final AwardNominationTranslationJpaRepository translationJpaRepository;
    private final AwardNominationPersonJpaRepository personJpaRepository;
    private final AwardEntityMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<AwardNomination> findNominationById(Long id) {
        return nominationJpaRepository.findById(id).map(this::loadAggregate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AwardNomination> findNominationsByContentId(Long contentId) {
        return nominationJpaRepository.findByContentId(contentId).stream()
                .map(this::loadAggregate).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AwardNomination> findNominationsByCategoryId(Long categoryId) {
        return nominationJpaRepository.findByCategoryId(categoryId).stream()
                .map(this::loadAggregate).toList();
    }

    @Override
    public AwardNomination saveNomination(AwardNomination nomination) {
        AwardNominationEntity existing = nomination.getId() == null
                ? null
                : nominationJpaRepository.findById(nomination.getId()).orElse(null);
        AwardNominationEntity saved = nominationJpaRepository.save(
                mapper.toNominationEntity(nomination, existing));
        Long nominationId = saved.getId();

        saveTranslations(nominationId, nomination.getTranslations());
        savePersons(nominationId, nomination.getPersons());

        return loadAggregate(saved);
    }

    @Override
    public void deleteNominationById(Long id) {
        if (id == null || !nominationJpaRepository.existsById(id)) {
            return;
        }
        translationJpaRepository.deleteByIdNominationId(id);
        personJpaRepository.deleteByIdNominationId(id);
        nominationJpaRepository.deleteById(id);
    }

    private AwardNomination loadAggregate(AwardNominationEntity entity) {
        List<AwardNominationTranslationEntity> translations =
                translationJpaRepository.findByIdNominationIdIn(List.of(entity.getId()));
        List<AwardNominationPersonEntity> persons =
                personJpaRepository.findByIdNominationIdIn(List.of(entity.getId()));
        return mapper.toNominationDomain(entity, translations, persons);
    }

    private void saveTranslations(Long nominationId, Set<AwardNominationTranslation> translations) {
        translationJpaRepository.deleteByIdNominationId(nominationId);
        if (translations == null || translations.isEmpty()) {
            return;
        }
        List<AwardNominationTranslationEntity> entities = translations.stream()
                .map(t -> mapper.toNominationTranslationEntity(nominationId, t))
                .toList();
        translationJpaRepository.saveAll(entities);
    }

    private void savePersons(Long nominationId, Set<AwardNominationPerson> persons) {
        personJpaRepository.deleteByIdNominationId(nominationId);
        if (persons == null || persons.isEmpty()) {
            return;
        }
        List<AwardNominationPersonEntity> entities = persons.stream()
                .map(p -> mapper.toNominationPersonEntity(nominationId, p))
                .toList();
        personJpaRepository.saveAll(entities);
    }
}