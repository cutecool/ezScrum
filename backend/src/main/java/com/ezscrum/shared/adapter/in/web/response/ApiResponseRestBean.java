package com.ezscrum.shared.adapter.in.web.response;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ApiResponseRestBean<T>(
        @JsonProperty("Code") int code,
        @JsonProperty("Status") String status,
        @JsonProperty("Data") T data,
        @JsonProperty("Links") List<LinkRestBean> links
) {
    public static final String STATUS_SUCCESS = "success";

    public static <T> ApiResponseRestBean<T> ok(T data, LinkRestBean... extraLinks) {
        return of(HttpStatus.OK.value(), STATUS_SUCCESS, data, currentRequestSelfHref(), extraLinks);
    }

    public static <T> ApiResponseRestBean<T> created(T data, Object createdId, LinkRestBean... extraLinks) {
        String selfHref = createdId != null
                ? ServletUriComponentsBuilder.fromCurrentRequestUri()
                        .path("/{id}")
                        .buildAndExpand(createdId)
                        .toUriString()
                : currentRequestSelfHref();
        return of(HttpStatus.CREATED.value(), STATUS_SUCCESS, data, selfHref, extraLinks);
    }

    public static <T> ApiResponseRestBean<T> of(int code, String status, T data, String selfHref, LinkRestBean... extraLinks) {
        List<LinkRestBean> linkList = new ArrayList<>();
        if (selfHref != null && !selfHref.isBlank()) {
            linkList.add(LinkRestBean.self(selfHref));
        }
        if (extraLinks != null && extraLinks.length > 0) {
            linkList.addAll(Arrays.asList(extraLinks));
        }
        return new ApiResponseRestBean<>(code, status, data, List.copyOf(linkList));
    }

    public static String currentRequestSelfHref() {
        return ServletUriComponentsBuilder.fromCurrentRequestUri().build().toUriString();
    }
}