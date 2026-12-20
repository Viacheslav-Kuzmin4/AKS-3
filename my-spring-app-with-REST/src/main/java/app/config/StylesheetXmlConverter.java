package app.config;

import dto.CategoryListDto;
import dto.OrderListDto;
import dto.ProductListDto;
import model.Category;
import model.Order;
import model.Product;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.http.converter.xml.MappingJackson2XmlHttpMessageConverter;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;

/**
 * Расширяет стандартный XML-конвертер: после сериализации добавляет
 * processing instruction <?xml-stylesheet?> в начало документа.
 *
 * XSL выбирается по типу объекта. Один XSL обслуживает и список, и одиночную
 * сущность — внутри XSL это разные <xsl:template match="...">.
 */
public class StylesheetXmlConverter extends MappingJackson2XmlHttpMessageConverter {

    private static final String XML_DECL =
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n";
    private static final String XSL_PI_TEMPLATE =
            "<?xml-stylesheet type=\"text/xsl\" href=\"%s\"?>\n";

    public StylesheetXmlConverter() {
        super();
        // JavaTimeModule — чтобы LocalDateTime/LocalDate сериализовались строкой,
        // а не как POJO с полями year/month/day/...
        getObjectMapper().registerModule(new JavaTimeModule());
        getObjectMapper().disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        getObjectMapper().disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
    }

    @Override
    protected void writeInternal(Object object, Type type, HttpOutputMessage outputMessage)
            throws IOException, HttpMessageNotWritableException {

        String stylesheet = determineStylesheet(object);
        if (stylesheet == null) {
            super.writeInternal(object, type, outputMessage);
            return;
        }

        // 1. Сериализуем во временный буфер
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        HttpHeaders headers = outputMessage.getHeaders();
        HttpOutputMessage buffered = new HttpOutputMessage() {
            @Override public OutputStream getBody() { return buffer; }
            @Override public HttpHeaders getHeaders() { return headers; }
        };
        super.writeInternal(object, type, buffered);

        // 2. Снимаем возможный Content-Length — длина изменится после вставки PI
        outputMessage.getHeaders().remove(HttpHeaders.CONTENT_LENGTH);

        // 3. Вставляем PI после XML-декларации (если она есть)
        String xml = buffer.toString(StandardCharsets.UTF_8);
        String pi = String.format(XSL_PI_TEMPLATE, stylesheet);

        String result;
        if (xml.startsWith("<?xml")) {
            int end = xml.indexOf("?>") + 2;
            result = xml.substring(0, end) + "\n" + pi + xml.substring(end).stripLeading();
        } else {
            result = XML_DECL + pi + xml;
        }

        // 4. Пишем финальный результат
        outputMessage.getBody().write(result.getBytes(StandardCharsets.UTF_8));
    }

    private String determineStylesheet(Object object) {
        if (object instanceof Product || object instanceof ProductListDto) {
            return "/xsl/products.xsl";
        }
        if (object instanceof Category || object instanceof CategoryListDto) {
            return "/xsl/categories.xsl";
        }
        if (object instanceof Order || object instanceof OrderListDto) {
            return "/xsl/orders.xsl";
        }
        return null;
    }
}