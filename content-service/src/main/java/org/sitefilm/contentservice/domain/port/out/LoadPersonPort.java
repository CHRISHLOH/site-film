package org.sitefilm.contentservice.domain.port.out;

import org.sitefilm.contentservice.domain.person.Person;

import java.util.Optional;

public interface LoadPersonPort {

    Optional<Person> findById(Long id);
}