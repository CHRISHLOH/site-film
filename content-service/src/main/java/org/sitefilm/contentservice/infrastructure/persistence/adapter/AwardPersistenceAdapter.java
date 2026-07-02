package org.sitefilm.contentservice.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.domain.award.Award;
import org.sitefilm.contentservice.domain.award.AwardCategory;
import org.sitefilm.contentservice.domain.port.out.DeleteAwardPort;
import org.sitefilm.contentservice.domain.port.out.LoadAwardPort;
import org.sitefilm.contentservice.domain.port.out.SaveAwardPort;
import org.sitefilm.contentservice.infrastructure.persistence.entity.AwardCategoryEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.AwardEntity;
import org.sitefilm.contentservice.infrastructure.persistence.mapper.AwardEntityMapper;
import org.sitefilm.contentservice.infrastructure.persistence.repository.AwardCategoryJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.AwardJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.AwardNominationJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Transactional
public class AwardPersistenceAdapter implements LoadAwardPort, SaveAwardPort, DeleteAwardPort {

    private final AwardJpaRepository awardJpaRepository;
    private final AwardCategoryJpaRepository categoryJpaRepository;
    private final AwardNominationJpaRepository nominationJpaRepository;
    private final AwardEntityMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<Award> findAwardById(Long id) {
        return awardJpaRepository.findById(id).map(this::loadAggregate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Award> findAllAwards() {
        return awardJpaRepository.findAll().stream().map(this::loadAggregate).toList();
    }

    @Override
    public Award saveAward(Award award) {
        AwardEntity existing = award.getId() == null
                ? null
                : awardJpaRepository.findById(award.getId()).orElse(null);
        AwardEntity saved = awardJpaRepository.save(mapper.toEntity(award, existing));
        Long awardId = saved.getId();
        saveCategories(awardId, award.getCategories());
        return loadAggregate(saved);
    }

    @Override
    public void deleteAwardById(Long id) {
        if (id == null || !awardJpaRepository.existsById(id)) {
            return;
        }
        List<AwardCategoryEntity> categories = categoryJpaRepository.findByAwardId(id);
        categories.forEach(c -> nominationJpaRepository.deleteByCategoryId(c.getId()));
        categoryJpaRepository.deleteByAwardId(id);
        awardJpaRepository.deleteById(id);
    }

    private Award loadAggregate(AwardEntity entity) {
        List<AwardCategoryEntity> categories = categoryJpaRepository.findByAwardId(entity.getId());
        return mapper.toDomain(entity, categories);
    }

    private void saveCategories(Long awardId, Set<AwardCategory> categories) {
        categoryJpaRepository.deleteByAwardId(awardId);
        if (categories == null || categories.isEmpty()) {
            return;
        }
        List<AwardCategoryEntity> entities = categories.stream()
                .map(c -> mapper.toCategoryEntity(awardId, c, null))
                .toList();
        categoryJpaRepository.saveAll(entities);
    }
}