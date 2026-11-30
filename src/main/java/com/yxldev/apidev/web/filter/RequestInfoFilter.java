package com.yxldev.apidev.web.filter;

import com.yxldev.apidev.model.RequestInfo;
import io.micrometer.common.util.StringUtils;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import java.io.IOException;
import java.util.UUID;

import static com.yxldev.apidev.util.AppConstants.HttpHeaderVars.*;
import static com.yxldev.apidev.util.AppConstants.REQUEST_INFO;

@Component
@RequiredArgsConstructor
public class RequestInfoFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
        throws ServletException, IOException{
        try{
            RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
            if(requestAttributes!=null){
                RequestInfo requestInfo = getRequestInfo(request);
                requestAttributes.setAttribute(REQUEST_INFO, requestInfo, RequestAttributes.SCOPE_REQUEST);

                MDC.put(TRACE_ID, requestInfo.getRequestId());
                MDC.put(APP_CODE, requestInfo.getAppCode());
            }
            chain.doFilter(request, response);
        }finally{
            MDC.clear();
            RequestContextHolder.resetRequestAttributes();
        }
    }

    private RequestInfo getRequestInfo(ServletRequest request){
        String requestId = ((HttpServletRequest) request).getHeader(TRACE_ID);
        String appCode = ((HttpServletRequest) request).getHeader(APP_CODE);

        return RequestInfo.builder()
                .requestId(!StringUtils.isEmpty(requestId) ? requestId : UUID.randomUUID().toString())
                .appCode(appCode)
                .build();
    }

}
