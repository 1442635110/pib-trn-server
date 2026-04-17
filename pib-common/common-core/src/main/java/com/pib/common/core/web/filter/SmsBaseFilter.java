package com.pib.common.core.web.filter;

import io.micrometer.common.util.StringUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.http.server.RequestPath;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.PathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ServletRequestPathUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public abstract class SmsBaseFilter extends OncePerRequestFilter {

    private PathMatcher pathMatcher = new AntPathMatcher();

    private volatile List<String> skipPathList = new ArrayList<>();

    protected SmsBaseFilter() {
    }

    protected SmsBaseFilter(String... sikpPaths) {
        setSkipPath(sikpPaths);
    }

    public void setSkipPath(String... skipPaths) {
        if (skipPaths != null && skipPaths.length > 0) {
            List<String> newSkipPathList = Arrays.stream(skipPaths)
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.toList());
            this.skipPathList = Collections.unmodifiableList(newSkipPathList);
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        if (CollectionUtils.isNotEmpty(skipPathList)) {
            RequestPath requestPath = ServletRequestPathUtils.getParsedRequestPath(request);
            return skipPathList.stream()
                    .filter(skipPath -> pathMatcher.match(skipPath, requestPath.pathWithinApplication().value()))
                    .findAny().isPresent();
        }
        return false;
    }
}
