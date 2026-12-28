package com.ezscrum.shared.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SystemVersionRestBean(
        @JsonProperty("Name") String name,
        @JsonProperty("Version") String version,
        @JsonProperty("CopyrightYear") String copyrightYear
) {
}