package app.config;

import javax.xml.transform.Source;
import javax.xml.transform.dom.DOMSource;
import java.util.Map;

/**
 * Кастомный XsltView: берёт DOM-документ из модели по ключу SOURCE_KEY.
 * Наследуемся от Spring-класса по полному имени, чтобы не было конфликта
 * простых имён (наш класс тоже называется XsltView).
 */
public class XsltView extends org.springframework.web.servlet.view.xslt.XsltView {

    public static final String SOURCE_KEY = "xmlSource";

    @Override
    protected Source locateSource(Map<String, Object> model) throws Exception {
        Object source = model.get(SOURCE_KEY);
        if (source instanceof org.w3c.dom.Document) {
            return new DOMSource((org.w3c.dom.Document) source);
        }
        if (source instanceof Source) {
            return (Source) source;
        }
        return super.locateSource(model);
    }
}
