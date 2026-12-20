package controller.api;

import dto.ProductListDto;
import model.Product;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import service.ProductService;

import java.util.List;

@RestController
@RequestMapping(path = "/api/products", produces = {
        MediaType.APPLICATION_JSON_VALUE,
        MediaType.APPLICATION_XML_VALUE
})
public class ProductRestController {

    private final ProductService productService;

    public ProductRestController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ProductListDto list() {
        List<Product> all = productService.findAll();
        return new ProductListDto(all);
    }

    @GetMapping("/{id}")
    public Product get(@PathVariable Long id) {
        return productService.findById(id);
    }

    @PostMapping(consumes = {
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE
    })
    public Product create(@RequestBody Product product) {
    Long categoryId = product.getCategory() != null ? product.getCategory().getId() : null;
    return productService.save(product, categoryId);
    }

    @PutMapping(path = "/{id}", consumes = {
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE
    })
    public Product update(@PathVariable Long id, @RequestBody Product product) {
    product.setId(id);
    Long categoryId = product.getCategory() != null ? product.getCategory().getId() : null;
    return productService.save(product, categoryId);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        productService.delete(id);
    }
}