package org.sitefilm.contentservice.domain.port.out;

import org.sitefilm.contentservice.domain.relation.ContentPerson;

public interface SaveContentPersonPort {

    ContentPerson save(ContentPerson contentPerson);
}