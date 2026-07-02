package org.sitefilm.contentservice.application.service;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.award.CreateNominationCommand;
import org.sitefilm.contentservice.application.dto.award.UpdateNominationCommand;
import org.sitefilm.contentservice.domain.award.AwardNomination;
import org.sitefilm.contentservice.domain.award.AwardNominationPerson;
import org.sitefilm.contentservice.domain.award.AwardNominationTranslation;
import org.sitefilm.contentservice.domain.port.out.DeleteAwardNominationPort;
import org.sitefilm.contentservice.domain.port.out.LoadAwardNominationPort;
import org.sitefilm.contentservice.domain.port.out.SaveAwardNominationPort;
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
public class AwardNominationCommandService {

    private final LoadAwardNominationPort loadAwardNominationPort;
    private final SaveAwardNominationPort saveAwardNominationPort;
    private final DeleteAwardNominationPort deleteAwardNominationPort;

    public AwardNomination create(CreateNominationCommand cmd) {
        AwardNomination nomination = AwardNomination.builder()
                .categoryId(cmd.categoryId())
                .contentId(cmd.contentId())
                .workTitle(cmd.workTitle())
                .year(cmd.year())
                .editionNumber(cmd.editionNumber())
                .isWinner(cmd.isWinner())
                .ceremonyDate(cmd.ceremonyDate())
                .notes(cmd.notes())
                .translations(toTranslations(cmd.translations()))
                .persons(toPersons(cmd.persons()))
                .build();
        return saveAwardNominationPort.saveNomination(nomination);
    }

    public AwardNomination update(Long id, UpdateNominationCommand cmd) {
        AwardNomination existing = loadAwardNominationPort.findNominationById(id)
                .orElseThrow(() -> new EntityNotFoundException("AwardNomination", id));
        existing.setCategoryId(cmd.categoryId());
        existing.setContentId(cmd.contentId());
        existing.setWorkTitle(cmd.workTitle());
        existing.setYear(cmd.year());
        existing.setEditionNumber(cmd.editionNumber());
        existing.setIsWinner(cmd.isWinner());
        existing.setCeremonyDate(cmd.ceremonyDate());
        existing.setNotes(cmd.notes());
        existing.replaceTranslations(toTranslations(cmd.translations()));
        existing.replacePersons(toPersons(cmd.persons()));
        return saveAwardNominationPort.saveNomination(existing);
    }

    public void delete(Long id) {
        deleteAwardNominationPort.deleteNominationById(id);
    }

    private Set<AwardNominationTranslation> toTranslations(
            List<CreateNominationCommand.TranslationInput> inputs) {
        if (inputs == null) return new LinkedHashSet<>();
        return inputs.stream()
                .map(i -> AwardNominationTranslation.builder()
                        .locale(i.locale())
                        .workTitle(i.workTitle())
                        .notes(i.notes())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<AwardNominationPerson> toPersons(List<CreateNominationCommand.PersonInput> inputs) {
        if (inputs == null) return new LinkedHashSet<>();
        return inputs.stream()
                .map(i -> AwardNominationPerson.builder()
                        .personId(i.personId())
                        .careerId(i.careerId())
                        .displayOrder(i.displayOrder())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}