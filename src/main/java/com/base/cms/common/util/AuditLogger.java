package com.base.cms.common.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j(topic = "AUDIT")
@Component
public class AuditLogger {

    public void log(String description, String logType, Object userId, String method, String url, String ip, String userAgent, String params, String result, Integer status, Integer executionTime, String errorMessage) {
        log.info("DESC: {} | TYPE: {} | USER: {} | METHOD: {} | URL: {} | IP: {} | UA: {} | PARAMS: {} | RESULT: {} | STATUS: {} | TIME: {}ms | ERROR: {}",
                description, logType, userId, method, url, ip, userAgent, params, result, status, executionTime, errorMessage);
    }
}
