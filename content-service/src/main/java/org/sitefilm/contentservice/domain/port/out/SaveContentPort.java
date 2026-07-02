package org.sitefilm.contentservice.domain.port.out;

import org.sitefilm.contentservice.domain.content.Content;

public interface SaveContentPort {

    Content save(Content content);
}