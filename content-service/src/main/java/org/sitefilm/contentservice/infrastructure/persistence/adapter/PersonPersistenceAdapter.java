package org.sitefilm.contentservice.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.domain.person.Person;
import org.sitefilm.contentservice.domain.person.PersonTranslation;
import org.sitefilm.contentservice.domain.port.out.DeletePersonPort;
import org.sitefilm.contentservice.domain.port.out.LoadPersonPort;
import org.sitefilm.contentservice.domain.port.out.SavePersonPort;
import org.sitefilm.contentservice.infrastructure.persistence.entity.PersonEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.PersonTranslationEntity;
import org.sitefilm.contentservice.infrastructure.persistence.mapper.PersonEntityMapper;
import org.sitefilm.contentservice.infrastructure.persistence.repository.PersonJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.PersonTranslationJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Transactional
public class PersonPersistenceAdapter implements LoadPersonPort, SavePersonPort, DeletePersonPort {

    private final PersonJpaRepository personJpaRepository;
    private final PersonTranslationJpaRepository personTranslationJpaRepository;
    private final PersonEntityMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<Person> findById(Long id) {
        return personJpaRepository.findById(id).map(this::loadAggregate);
    }

    @Override
    public Person save(Person person) {
        PersonEntity existing = person.getId() == null
                ? null
                : personJpaRepository.findById(person.getId()).orElse(null);
        PersonEntity saved = personJpaRepository.save(mapper.toEntity(person, existing));
        Long personId = saved.getId();
        saveTranslations(personId, person.getTranslations());
        return loadAggregate(saved);
    }

    @Override
    public void deleteById(Long id) {
        if (id == null || !personJpaRepository.existsById(id)) {
            return;
        }
        personTranslationJpaRepository.deleteByIdPersonId(id);
        personJpaRepository.deleteById(id);
    }

    private Person loadAggregate(PersonEntity entity) {
        List<PersonTranslationEntity> translations =
                personTranslationJpaRepository.findByIdPersonId(entity.getId());
        return mapper.toDomain(entity, translations);
    }

    private void saveTranslations(Long personId, Set<PersonTranslation> translations) {
        personTranslationJpaRepository.deleteByIdPersonId(personId);
        if (translations == null || translations.isEmpty()) {
            return;
        }
        List<PersonTranslationEntity> entities = translations.stream()
                .map(t -> mapper.toTranslationEntity(personId, t))
                .toList();
        personTranslationJpaRepository.saveAll(entities);
    }
}