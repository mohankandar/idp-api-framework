package com.idp.framework.soap.autoconfigure;

import com.idp.framework.partner.registry.PartnerServiceRegistry;
import com.idp.framework.soap.client.SoapClientFactory;
import com.idp.framework.soap.client.cxf.CxfConduitConfigurer;
import com.idp.framework.soap.client.cxf.CxfSoapClientFactory;
import com.idp.framework.soap.faults.SoapFaultTranslator;
import com.idp.framework.soap.interceptors.CorrelationIdSoapOutInterceptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ResourceLoader;

@AutoConfiguration
public class IdpSoapPartnerAutoConfiguration {

    @Bean
    public SoapFaultTranslator soapFaultTranslator() {
        return new SoapFaultTranslator();
    }

    @Bean
    public CorrelationIdSoapOutInterceptor correlationIdSoapOutInterceptor() {
        return new CorrelationIdSoapOutInterceptor();
    }

    @Bean
    public CxfConduitConfigurer cxfConduitConfigurer(ResourceLoader resourceLoader) {
        return new CxfConduitConfigurer(resourceLoader);
    }

    @Bean
    public SoapClientFactory soapClientFactory(
        PartnerServiceRegistry registry,
        CxfConduitConfigurer conduitConfigurer,
        CorrelationIdSoapOutInterceptor correlationInterceptor
    ) {
        return new CxfSoapClientFactory(registry, conduitConfigurer, correlationInterceptor);
    }
}
