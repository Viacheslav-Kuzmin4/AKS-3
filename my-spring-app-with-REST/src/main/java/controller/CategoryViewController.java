package controller;

import app.config.XsltView;
import model.Category;
import model.Product;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import repository.CategoryRepository;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import java.util.List;

@Controller
public class CategoryViewController {

    private final CategoryRepository categoryRepository;

    public CategoryViewController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/view/categories")
    public String list(Model model) throws Exception {
        List<Category> categories = categoryRepository.findAll();
        Document doc = buildCategoriesDocument(categories);
        model.addAttribute(XsltView.SOURCE_KEY, doc);
        return "categories"; // → templates/xsl/categories.xsl
    }

    @GetMapping("/view/categories/{id}")
    public String one(@PathVariable Long id, Model model) throws Exception {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + id));
        Document doc = buildCategoryDocument(category);
        model.addAttribute(XsltView.SOURCE_KEY, doc);
        return "categories"; // тот же шаблон, внутри есть match="category"
    }

    private Document buildCategoriesDocument(List<Category> categories) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder().newDocument();
        Element root = doc.createElement("categories");
        doc.appendChild(root);
        for (Category c : categories) {
            root.appendChild(categoryElement(doc, c));
        }
        return doc;
    }

    private Document buildCategoryDocument(Category category) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder().newDocument();
        doc.appendChild(categoryElement(doc, category));
        return doc;
    }

    private Element categoryElement(Document doc, Category c) {
        Element el = doc.createElement("category");
        addChild(doc, el, "id", String.valueOf(c.getId()));
        addChild(doc, el, "name", c.getName());
        addChild(doc, el, "description", c.getDescription());

        if (c.getProducts() != null) {
            Element products = doc.createElement("products");
            for (Product p : c.getProducts()) {
                Element pe = doc.createElement("product");
                addChild(doc, pe, "id", String.valueOf(p.getId()));
                addChild(doc, pe, "name", p.getName());
                addChild(doc, pe, "description", p.getDescription());
                addChild(doc, pe, "price", p.getPrice() != null ? p.getPrice().toPlainString() : null);
                addChild(doc, pe, "weightGrams", p.getWeightGrams() != null
                        ? String.valueOf(p.getWeightGrams()) : null);
                products.appendChild(pe);
            }
            el.appendChild(products);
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