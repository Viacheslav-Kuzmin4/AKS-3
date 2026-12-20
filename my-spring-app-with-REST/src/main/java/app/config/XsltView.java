package app.config;

import org.springframework.web.servlet.view.xslt.XsltView;

import javax.xml.transform.Source;
import javax.xml.transform.dom.DOMSource;
import java.util.Map;

public class XsltView extends XsltView {

    public static final String SOURCE_KEY = "xmlSource";

    @Override
    protected Source locateSource(Map<String, Object> model) {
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