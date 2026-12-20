package app.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.xml.Jaxb2RootElementHttpMessageConverter;
import org.springframework.http.converter.xml.MappingJackson2XmlHttpMessageConverter;
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Content negotiation:
     *  - браузер без ?format и с Accept: application/xml → XML (XSL применится)
     *  - ?format=xml → XML
     *  - ?format=json → JSON
     *  - без Accept и ?format → JSON по умолчанию
     */
    @Override
    public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
        configurer
                .favorParameter(true)
                .parameterName("format")
                .defaultContentType(MediaType.APPLICATION_JSON)
                .mediaType("json", MediaType.APPLICATION_JSON)
                .mediaType("xml", MediaType.APPLICATION_XML);
    }

    /**
     * Заменяем стандартный XML-конвертер на наш кастомный.
     * Jaxb2-конвертер удаляем, чтобы он не перехватывал XML-запросы
     * (мы используем Jackson XML-аннотации, а не JAXB).
     */
    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        // Убираем JAXB-конвертер (если зарегистрирован Spring Boot)
        converters.removeIf(c -> c instanceof Jaxb2RootElementHttpMessageConverter);

        // Заменяем стандартный Jackson XML на наш — сохраняя позицию в списке
        boolean replaced = false;
        for (int i = 0; i < converters.size(); i++) {
            if (converters.get(i) instanceof MappingJackson2XmlHttpMessageConverter) {
                converters.set(i, new StylesheetXmlConverter());
                replaced = true;
                break;
            }
        }
        // На случай, если авто-конфиг не создал Jackson XML (маловероятно,
        // если jackson-dataformat-xml в pom.xml) — добавляем в конец
        if (!replaced) {
            converters.add(new StylesheetXmlConverter());
        }
    }
}