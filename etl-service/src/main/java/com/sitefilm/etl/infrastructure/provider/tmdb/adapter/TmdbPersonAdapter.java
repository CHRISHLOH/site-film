package com.sitefilm.etl.infrastructure.provider.tmdb.adapter;

import com.sitefilm.etl.application.ex.PersonNotFoundException;
import com.sitefilm.etl.domain.model.failed.EntityType;
import com.sitefilm.etl.domain.model.failed.FailedRecord;
import com.sitefilm.etl.domain.port.repository.FailedRecordRepositoryPort;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.RawPersonData;
import com.sitefilm.etl.domain.model.provider.ProviderCast;
import com.sitefilm.etl.domain.model.provider.ProviderCredits;
import com.sitefilm.etl.domain.model.provider.ProviderCrew;
import com.sitefilm.etl.domain.model.provider.ProviderPerson;
import com.sitefilm.etl.domain.port.api.PersonProviderPort;
import com.sitefilm.etl.infrastructure.provider.tmdb.client.RateLimitedTmdbClient;
import com.sitefilm.etl.infrastructure.provider.tmdb.mapper.TmdbPersonMapper;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.person.PersonDetailsResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Semaphore;
import java.util.stream.Stream;

@Slf4j
@Component
public class TmdbPersonAdapter implements PersonProviderPort {
    private final RateLimitedTmdbClient tmdbClient;
    private final ExecutorService executorService;
    private final TmdbPersonMapper mapper;
    private final Semaphore semaphore = new Semaphore(20);
    private final FailedRecordRepositoryPort failedRecordsRepository;

    public TmdbPersonAdapter(RateLimitedTmdbClient tmdbClient, ExecutorService executorService, TmdbPersonMapper mapper, FailedRecordRepositoryPort failedRecordsRepository) {
        this.tmdbClient = tmdbClient;
        this.executorService = executorService;
        this.mapper = mapper;
        this.failedRecordsRepository = failedRecordsRepository;
    }


    @Override
    public List<ProviderPerson> fetchPersons(ProviderCredits credits, Set<Long> existPersonIds) {
        List<Long> personIds = Stream.concat(
                        credits.cast().stream().map(ProviderCast::externalId),
                        credits.crew().stream().map(ProviderCrew::externalId)
                )
                .distinct()
                .filter(personId ->
                        !existPersonIds.contains(personId)
                )
                .toList();
        log.info("Загруз инфо о персонах");
        if (personIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<CompletableFuture<Optional<PersonDetailsResponseDto>>> futures = personIds.stream()
                .map(this::loadPerson)
                .toList();
        List<PersonDetailsResponseDto> personCastDto = futures.stream()
                .map(CompletableFuture::join)
                .flatMap(Optional::stream)
                .toList();
        List<RawPersonData> rawPersons = mapper.castMapping(personCastDto);
        return toProviderPersons(rawPersons);
    }

    private List<ProviderPerson> toProviderPersons(List<RawPersonData> rawPersons) {
        return rawPersons.stream()
                .map(raw -> new ProviderPerson(
                        raw.getName(),
                        raw.getBirthDate(),
                        raw.getDeathDate(),
                        raw.getGender(),
                        raw.getBirthPlace(),
                        raw.getKnownAs(),
                        raw.getExternalId(),
                        raw.getSource(),
                        raw.getPersonTranslations()
                ))
                .toList();
    }

    private CompletableFuture<Optional<PersonDetailsResponseDto>> loadPerson(Long personId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                semaphore.acquire();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
            try {
                return Optional.of(tmdbClient.loadPersonDetails(personId));
            } catch (PersonNotFoundException e) {
                log.error("Человек не найден с id:{}", personId);
                String payload = "{\"reason\":\"Not found\"}";
                try {
                    failedRecordsRepository.saveFailedRecord(
                            FailedRecord.forRequest(EntityType.PERSON, personId, e, payload)
                    );
                } catch (RuntimeException ex) {
                    log.error("Не удалось сохранить failed-record для персоны id={}", personId, ex);
                }
                return Optional.empty();
            } finally {
                semaphore.release();
            }
        }, executorService);
    }
}