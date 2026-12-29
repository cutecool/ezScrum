package com.ezscrum.pat.adapter.in.web.bean;

import com.ezscrum.pat.application.dto.CreatedPatDto;
import com.fasterxml.jackson.annotation.JsonProperty;

public record CreatedPatRestBean(
        @JsonProperty("Token") PatRestBean token,
        @JsonProperty("RawToken") String rawToken
) {
    public static CreatedPatRestBean from(CreatedPatDto dto) {
        return new CreatedPatRestBean(PatRestBean.from(dto.token()), dto.rawToken());
    }
}