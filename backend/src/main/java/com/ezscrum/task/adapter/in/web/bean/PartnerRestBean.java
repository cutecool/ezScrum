package com.ezscrum.task.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import com.ezscrum.task.application.service.TaskService.PartnerDto;

public record PartnerRestBean(
        @JsonProperty("AccountId") long accountId,
        @JsonProperty("Username") String username,
        @JsonProperty("DisplayName") String displayName
) {
    public static PartnerRestBean from(PartnerDto dto) {
        return new PartnerRestBean(dto.accountId(), dto.username(), dto.displayName());
    }
}