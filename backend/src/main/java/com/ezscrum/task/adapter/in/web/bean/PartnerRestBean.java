package com.ezscrum.task.adapter.in.web.bean;

import com.ezscrum.task.application.service.TaskService.PartnerDto;

public record PartnerRestBean(long accountId, String username, String displayName) {
    public static PartnerRestBean from(PartnerDto dto) {
        return new PartnerRestBean(dto.accountId(), dto.username(), dto.displayName());
    }
}