package org.sitefilm.contentservice.domain.port.out;

import org.sitefilm.contentservice.domain.person.Person;

public interface SavePersonPort {

    Person save(Person person);
}