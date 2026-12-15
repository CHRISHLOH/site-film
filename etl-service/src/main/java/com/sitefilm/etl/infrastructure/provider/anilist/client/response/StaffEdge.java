package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

public record StaffEdge(
        String role,
        StaffMember node
) {
}
