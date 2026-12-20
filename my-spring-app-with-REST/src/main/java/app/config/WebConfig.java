package app.config;

import org.springframework.boot.web.server.MimeMappings;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.servlet.server.ConfigurableServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.xml.Jaxb2RootElementHttpMessageConverter;
import org.springframework.http.converter.xml.MappingJackson2XmlHttpMessageConverter;
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.view.xslt.XsltViewResolver;

import java.util.List;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
        configurer
                .favorParameter(true)
                .parameterName("format")
                .mediaType("json", MediaType.APPLICATION_JSON)
                .mediaType("xml",  MediaType.APPLICATION_XML)
                .defaultContentType(MediaType.APPLICATION_JSON)
                .ignoreAcceptHeader(false);
    }

    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        converters.removeIf(c -> c instanceof Jaxb2RootElementHttpMessageConverter);

        boolean replaced = false;
        for (int i = 0; i < converters.size(); i++) {
            if (converters.get(i) instanceof MappingJackson2XmlHttpMessageConverter) {
                converters.set(i, new StylesheetXmlConverter());
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            converters.add(new StylesheetXmlConverter());
        }
    }

    @Bean
    public WebServerFactoryCustomizer<ConfigurableServletWebServerFactory> mimeMappingsCustomizer() {
        return factory -> {
            MimeMappings mappings = new MimeMappings(MimeMappings.DEFAULT);
            mappings.add("xsl", "text/xsl");
            factory.setMimeMappings(mappings);
        };
    }

    /**
     * Резолвер XSLT-представлений.
     * XSLT-шаблоны лежат в classpath:/templates/xsl/ и имеют расширение .xsl.
     * order = 0 — чтобы этот резолвер проверялся раньше ContentNegotiatingViewResolver.
     */
    @Bean
    public XsltViewResolver xsltViewResolver() {
        XsltViewResolver resolver = new XsltViewResolver();
        resolver.setPrefix("classpath:/templates/xsl/");
        resolver.setSuffix(".xsl");
        resolver.setOrder(0);
        resolver.setViewClass(XsltView.class); // см. п. 2
        return resolver;
    }
}
