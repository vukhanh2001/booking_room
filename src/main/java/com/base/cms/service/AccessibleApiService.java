package com.base.cms.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class AccessibleApiService {

    private static final Pattern AUTHORITY_PATTERN = Pattern.compile("'([^']+)'");

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping handlerMapping;

    /**
     * Returns a map of "HTTP_METHOD /path" → [permission codes] for all endpoints
     * that have @PreAuthorize annotations. Used by dev tools to verify seeder data
     * matches actual endpoint security constraints.
     */
    public Map<String, List<String>> getEndpointPermissionsMap() {
        Map<String, List<String>> result = new LinkedHashMap<>();
        handlerMapping.getHandlerMethods().forEach((info, method) -> {
            PreAuthorize pa = method.getMethodAnnotation(PreAuthorize.class);
            if (pa == null) return;

            List<String> codes = parsePermissionCodes(pa.value());
            java.util.Set<RequestMethod> methods = info.getMethodsCondition().getMethods();
            String httpMethod = methods.isEmpty() ? "ANY" : methods.iterator().next().name();

            info.getPatternValues().forEach(p -> result.put(httpMethod + " " + p, codes));
        });
        return result;
    }

    private List<String> parsePermissionCodes(String spel) {
        List<String> codes = new ArrayList<>();
        Matcher m = AUTHORITY_PATTERN.matcher(spel);
        while (m.find()) codes.add(m.group(1));
        return codes;
    }
}
