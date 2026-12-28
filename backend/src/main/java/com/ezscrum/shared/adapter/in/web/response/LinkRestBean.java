package com.ezscrum.shared.adapter.in.web.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record LinkRestBean(
        @JsonProperty("Rel") String rel,
        @JsonProperty("Href") String href
) {
    public static LinkRestBean self(String href) {
        return new LinkRestBean("self", href);
    }
}