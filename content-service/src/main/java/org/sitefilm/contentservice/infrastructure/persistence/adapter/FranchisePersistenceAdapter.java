package org.sitefilm.contentservice.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.domain.franchise.Franchise;
import org.sitefilm.contentservice.domain.franchise.FranchiseTranslation;
import org.sitefilm.contentservice.domain.franchise.WatchOrder;
import org.sitefilm.contentservice.domain.franchise.WatchOrderItem;
import org.sitefilm.contentservice.domain.port.out.DeleteFranchisePort;
import org.sitefilm.contentservice.domain.port.out.LoadFranchisePort;
import org.sitefilm.contentservice.domain.port.out.SaveFranchisePort;
import org.sitefilm.contentservice.infrastructure.persistence.entity.FranchiseEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.FranchiseTranslationEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.FranchiseWatchOrderEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.FranchiseWatchOrderItemEntity;
import org.sitefilm.contentservice.infrastructure.persistence.mapper.FranchiseEntityMapper;
import org.sitefilm.contentservice.infrastructure.persistence.repository.FranchiseJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.FranchiseTranslationJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.FranchiseWatchOrderItemJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.FranchiseWatchOrderJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional
public class FranchisePersistenceAdapter
        implements LoadFranchisePort, SaveFranchisePort, DeleteFranchisePort {

    private final FranchiseJpaRepository franchiseJpaRepository;
    private final FranchiseTranslationJpaRepository translationJpaRepository;
    private final FranchiseWatchOrderJpaRepository watchOrderJpaRepository;
    private final FranchiseWatchOrderItemJpaRepository watchOrderItemJpaRepository;
    private final FranchiseEntityMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<Franchise> findById(Long id) {
        return franchiseJpaRepository.findById(id).map(this::loadAggregate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Franchise> findAll() {
        return franchiseJpaRepository.findAll().stream().map(this::loadAggregate).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Franchise> findByParentFranchiseId(Long parentFranchiseId) {
        return franchiseJpaRepository.findAll().stream()
                .filter(e -> Objects.equals(e.getParentFranchiseId(), parentFranchiseId))
                .map(this::loadAggregate)
                .toList();
    }

    @Override
    public Franchise save(Franchise franchise) {
        FranchiseEntity existing = franchise.getId() == null
                ? null
                : franchiseJpaRepository.findById(franchise.getId()).orElse(null);
        FranchiseEntity saved = franchiseJpaRepository.save(mapper.toEntity(franchise, existing));
        Long franchiseId = saved.getId();

        saveTranslations(franchiseId, franchise.getTranslations());
        saveWatchOrders(franchiseId, franchise.getWatchOrders());

        return loadAggregate(saved);
    }

    @Override
    public void deleteById(Long id) {
        if (id == null || !franchiseJpaRepository.existsById(id)) {
            return;
        }
        List<FranchiseWatchOrderEntity> orders = watchOrderJpaRepository.findByFranchiseId(id);
        orders.forEach(o -> watchOrderItemJpaRepository.deleteByIdWatchOrderId(o.getId()));
        watchOrderJpaRepository.deleteByFranchiseId(id);
        translationJpaRepository.deleteByIdFranchiseId(id);
        franchiseJpaRepository.deleteById(id);
    }

    private Franchise loadAggregate(FranchiseEntity entity) {
        List<FranchiseTranslationEntity> translations =
                translationJpaRepository.findByIdFranchiseId(entity.getId());
        List<FranchiseWatchOrderEntity> watchOrders =
                watchOrderJpaRepository.findByFranchiseId(entity.getId());
        List<Long> watchOrderIds = watchOrders.stream().map(FranchiseWatchOrderEntity::getId).toList();
        Map<Long, List<FranchiseWatchOrderItemEntity>> itemsByOrder =
                watchOrderItemJpaRepository.findByIdWatchOrderIdIn(watchOrderIds).stream()
                        .collect(Collectors.groupingBy(i -> i.getId().getWatchOrderId()));
        return mapper.toDomain(entity, translations, watchOrders, itemsByOrder);
    }

    private void saveTranslations(Long franchiseId, Set<FranchiseTranslation> translations) {
        translationJpaRepository.deleteByIdFranchiseId(franchiseId);
        if (translations == null || translations.isEmpty()) {
            return;
        }
        List<FranchiseTranslationEntity> entities = translations.stream()
                .map(t -> mapper.toTranslationEntity(franchiseId, t))
                .toList();
        translationJpaRepository.saveAll(entities);
    }

    private void saveWatchOrders(Long franchiseId, Set<WatchOrder> watchOrders) {
        List<FranchiseWatchOrderEntity> existing = watchOrderJpaRepository.findByFranchiseId(franchiseId);
        existing.forEach(o -> watchOrderItemJpaRepository.deleteByIdWatchOrderId(o.getId()));
        watchOrderJpaRepository.deleteByFranchiseId(franchiseId);

        if (watchOrders == null || watchOrders.isEmpty()) {
            return;
        }
        for (WatchOrder order : watchOrders) {
            FranchiseWatchOrderEntity savedOrder = watchOrderJpaRepository.save(
                    mapper.toWatchOrderEntity(franchiseId, order, null));
            Long watchOrderId = savedOrder.getId();
            Set<WatchOrderItem> items = order.getItems();
            if (items == null || items.isEmpty()) {
                continue;
            }
            List<FranchiseWatchOrderItemEntity> itemEntities = items.stream()
                    .map(i -> mapper.toItemEntity(watchOrderId, i))
                    .toList();
            watchOrderItemJpaRepository.saveAll(itemEntities);
        }
    }
}