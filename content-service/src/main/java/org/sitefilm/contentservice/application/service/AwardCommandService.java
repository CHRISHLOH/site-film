package org.sitefilm.contentservice.application.service;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.award.CreateAwardCommand;
import org.sitefilm.contentservice.application.dto.award.UpdateAwardCommand;
import org.sitefilm.contentservice.domain.award.Award;
import org.sitefilm.contentservice.domain.award.AwardCategory;
import org.sitefilm.contentservice.domain.port.out.DeleteAwardPort;
import org.sitefilm.contentservice.domain.port.out.LoadAwardPort;
import org.sitefilm.contentservice.domain.port.out.SaveAwardPort;
import org.sitefilm.contentservice.presentation.advice.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AwardCommandService {

    private final LoadAwardPort loadAwardPort;
    private final SaveAwardPort saveAwardPort;
    private final DeleteAwardPort deleteAwardPort;

    public Award create(CreateAwardCommand cmd) {
        Award award = Award.builder()
                .machineName(cmd.machineName())
                .logoUrl(cmd.logoUrl())
                .countryId(cmd.countryId())
                .foundedYear(cmd.foundedYear())
                .translations(cmd.translations())
                .categories(toCategories(cmd.categories()))
                .build();
        return saveAwardPort.saveAward(award);
    }

    public Award update(Long id, UpdateAwardCommand cmd) {
        Award existing = loadAwardPort.findAwardById(id)
                .orElseThrow(() -> new EntityNotFoundException("Award", id));
        existing.setMachineName(cmd.machineName());
        existing.setLogoUrl(cmd.logoUrl());
        existing.setCountryId(cmd.countryId());
        existing.setFoundedYear(cmd.foundedYear());
        existing.setTranslations(cmd.translations());
        existing.replaceCategories(toCategories(cmd.categories()));
        return saveAwardPort.saveAward(existing);
    }

    public void delete(Long id) {
        deleteAwardPort.deleteAwardById(id);
    }

    private Set<AwardCategory> toCategories(List<CreateAwardCommand.CategoryInput> inputs) {
        if (inputs == null) return new LinkedHashSet<>();
        return inputs.stream()
                .map(i -> AwardCategory.builder()
                        .machineName(i.machineName())
                        .translations(i.translations())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}