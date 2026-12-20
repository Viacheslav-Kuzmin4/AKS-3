package controller;

import app.config.XsltView;
import model.Product;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import repository.ProductRepository;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import java.util.List;

@Controller
public class ProductViewController {

    private final ProductRepository productRepository;

    public ProductViewController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping("/view/products")
    public String list(Model model) throws Exception {
        List<Product> products = productRepository.findAll();
        Document doc = buildProductsDocument(products);
        model.addAttribute(XsltView.SOURCE_KEY, doc);
        return "products";   // → templates/xsl/products.xsl
    }

    @GetMapping("/view/products/{id}")
    public String one(@PathVariable Long id, Model model) throws Exception {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
        Document doc = buildProductDocument(product);
        model.addAttribute(XsltView.SOURCE_KEY, doc);
        return "products";   // тот же шаблон, в нём есть match="product"
    }

    private Document buildProductsDocument(List<Product> products) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder().newDocument();
        Element root = doc.createElement("products");
        doc.appendChild(root);

        for (Product p : products) {
            Element el = doc.createElement("product");
            addChild(doc, el, "id", String.valueOf(p.getId()));
            addChild(doc, el, "name", p.getName());
            addChild(doc, el, "price", p.getPrice().toPlainString());

            Element cat = doc.createElement("category");
            addChild(doc, cat, "id", String.valueOf(p.getCategory().getId()));
            addChild(doc, cat, "name", p.getCategory().getName());
            el.appendChild(cat);

            root.appendChild(el);
        }
        return doc;
    }

    private Document buildProductDocument(Product p) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder().newDocument();
        Element root = doc.createElement("product");
        doc.appendChild(root);

        addChild(doc, root, "id", String.valueOf(p.getId()));
        addChild(doc, root, "name", p.getName());
        addChild(doc, root, "description", p.getDescription());
        addChild(doc, root, "price", p.getPrice().toPlainString());
        addChild(doc, root, "weightGrams", String.valueOf(p.getWeightGrams()));

        Element cat = doc.createElement("category");
        addChild(doc, cat, "id", String.valueOf(p.getCategory().getId()));
        addChild(doc, cat, "name", p.getCategory().getName());
        root.appendChild(cat);

        return doc;
    }

    private void addChild(Document doc, Element parent, String name, String value) {
        Element el = doc.createElement(name);
        if (value != null) el.setTextContent(value);
        parent.appendChild(el);
    }
}