package com.yxldev.apidev.web.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;

@Slf4j
@Component
public class ClientCertificateFilter extends OncePerRequestFilter {

    private static final String CLIENT_CERTIFICATE_HEADER="x-forward-client-cert";
    private static final String JAKARTA_SERVLET_REQUEST_X_509_CERTIFICATE="jakarta.servlet.request.X509Certificate";
    private static final String BEGIN_CERT="----- BEGIN CERTIFICATE -----\n";
    private static final String END_CERT="\n----- END CERTIFICATE -----";
    @Override
    protected void doFilterInternal(HttpServletRequest httpRequest, HttpServletResponse httpResponse, FilterChain filterChain)
        throws ServletException, IOException {
        X509Certificate x509Certificate = extractClientCertificate(httpRequest);
        if(x509Certificate == null && StringUtils.isNoneBlank(httpRequest.getHeader(CLIENT_CERTIFICATE_HEADER))){
            log.debug("X-Forwarded-Client-Cert :: exists");
            String x509CertHeader = BEGIN_CERT + httpRequest.getHeader(CLIENT_CERTIFICATE_HEADER) + END_CERT;
            try(ByteArrayInputStream certificateStream = new ByteArrayInputStream(x509CertHeader.getBytes())){
                X509Certificate certificate = (X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(certificateStream);
                httpRequest.setAttribute(JAKARTA_SERVLET_REQUEST_X_509_CERTIFICATE, new X509Certificate[]{certificate});
            }catch (CertificateException ex){
                log.error("X.509 certificate could not be created out of the header file {}. Exception {}",
                        CLIENT_CERTIFICATE_HEADER, ex.getMessage());
            }
        }
        
        filterChain.doFilter(httpRequest, httpResponse);   // ← add this line

    }

    private X509Certificate extractClientCertificate(HttpServletRequest httpRequest){
        X509Certificate[] certs = (X509Certificate[]) httpRequest.getAttribute(JAKARTA_SERVLET_REQUEST_X_509_CERTIFICATE);
        if(certs!=null && certs.length > 0){
            log.debug("X.509 client authentication certificate:" + certs[0]);
            return certs[0];
        }
        return null;
    }
}
