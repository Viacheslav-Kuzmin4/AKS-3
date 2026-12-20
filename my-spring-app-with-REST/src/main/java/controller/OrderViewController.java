package controller;

import app.config.XsltView;
import model.Order;
import model.Product;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import repository.OrderRepository;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import java.util.List;

@Controller
public class OrderViewController {

    private final OrderRepository orderRepository;

    public OrderViewController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @GetMapping("/view/orders")
    public String list(Model model) throws Exception {
        List<Order> orders = orderRepository.findAll();
        Document doc = buildOrdersDocument(orders);
        model.addAttribute(XsltView.SOURCE_KEY, doc);
        return "orders"; // → templates/xsl/orders.xsl
    }

    @GetMapping("/view/orders/{id}")
    public String one(@PathVariable Long id, Model model) throws Exception {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
        Document doc = buildOrderDocument(order);
        model.addAttribute(XsltView.SOURCE_KEY, doc);
        return "orders"; // тот же шаблон, внутри есть match="order"
    }

    private Document buildOrdersDocument(List<Order> orders) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder().newDocument();
        Element root = doc.createElement("orders");
        doc.appendChild(root);
        for (Order o : orders) {
            root.appendChild(orderElement(doc, o));
        }
        return doc;
    }

    private Document buildOrderDocument(Order order) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder().newDocument();
        doc.appendChild(orderElement(doc, order));
        return doc;
    }

    private Element orderElement(Document doc, Order o) {
        Element el = doc.createElement("order");
        addChild(doc, el, "id", String.valueOf(o.getId()));
        addChild(doc, el, "customerName", o.getCustomerName());
        addChild(doc, el, "orderDate", o.getOrderDate() != null
                ? o.getOrderDate().toString() : null);
        addChild(doc, el, "status", o.getStatus() != null
                ? o.getStatus().toString() : null);
        addChild(doc, el, "quantity", o.getQuantity() != null
                ? String.valueOf(o.getQuantity()) : null);
        addChild(doc, el, "totalPrice", o.getTotalPrice() != null
                ? o.getTotalPrice().toPlainString() : null);

        if (o.getProduct() != null) {
            el.appendChild(productElement(doc, o.getProduct()));
        }
        return el;
    }

    private Element productElement(Document doc, Product p) {
        Element el = doc.createElement("product");
        addChild(doc, el, "id", String.valueOf(p.getId()));
        addChild(doc, el, "name", p.getName());
        addChild(doc, el, "description", p.getDescription());
        addChild(doc, el, "price", p.getPrice() != null
                ? p.getPrice().toPlainString() : null);
        addChild(doc, el, "weightGrams", p.getWeightGrams() != null
                ? String.valueOf(p.getWeightGrams()) : null);

        if (p.getCategory() != null) {
            Element cat = doc.createElement("category");
            addChild(doc, cat, "id", String.valueOf(p.getCategory().getId()));
            addChild(doc, cat, "name", p.getCategory().getName());
            addChild(doc, cat, "description", p.getCategory().getDescription());
            el.appendChild(cat);
        }
        return el;
    }

    private void addChild(Document doc, Element parent, String name, String value) {
        Element el = doc.createElement(name);
        if (value != null) {
            el.setTextContent(value);
        }
        parent.appendChild(el);
    }
}