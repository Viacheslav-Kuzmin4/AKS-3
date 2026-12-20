package controller;

import model.Order;
import model.OrderStatus;
import model.Product;
import service.OrderService;
import service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final ProductService productService;

    public OrderController(OrderService orderService, ProductService productService) {
        this.orderService = orderService;
        this.productService = productService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("orders", orderService.findAll());
        return "orders/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("order", new Order());
        model.addAttribute("products", productService.findAll());
        model.addAttribute("statuses", OrderStatus.values());
        return "orders/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.findById(id));
        model.addAttribute("products", productService.findAll());
        model.addAttribute("statuses", OrderStatus.values());
        return "orders/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Order order,
                       @RequestParam(value = "productId", required = false) Long productId) {
        if (productId != null) {
            Product stub = new Product();
            stub.setId(productId);
            order.setProduct(stub);
        }
        orderService.save(order);
        return "redirect:/orders";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        orderService.delete(id);
        return "redirect:/orders";
    }
}