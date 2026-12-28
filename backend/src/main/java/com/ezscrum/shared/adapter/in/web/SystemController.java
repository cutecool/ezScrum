package com.ezscrum.shared.adapter.in.web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ezscrum.infrastructure.config.SystemProperties;
import com.ezscrum.shared.adapter.in.web.bean.SystemVersionRestBean;
import com.ezscrum.shared.adapter.in.web.response.ApiResponseRestBean;

import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/system")
@Tag(name = "System", description = "Public system version and metadata endpoints")
public class SystemController {

    @Autowired
    private SystemProperties systemProperties;

    @GetMapping("/version")
    @SecurityRequirements
    public ApiResponseRestBean<SystemVersionRestBean> version() {
        SystemVersionRestBean bean = new SystemVersionRestBean(
                systemProperties.getName(),
                systemProperties.getVersion(),
                systemProperties.getCopyrightYear()
        );
        return ApiResponseRestBean.ok(bean);
    }
}