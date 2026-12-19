package uk.ac.westminster.products_api;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @Operation(summary = "Get all products",
            description = "Returns every product in the catalogue, digital and physical.")
    @GetMapping("/products")
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    @Operation(summary = "Get a summary of every product",
            description = "Returns one line of text per product. Digital and physical products "
                    + "word their summaries differently.")
    @GetMapping("/products/summaries")
    public List<String> getSummaries() {
        return productService.getAllSummaries();
    }

    @Operation(summary = "Search products by name",
            description = "Returns the products whose name contains the given text (case-sensitive). "
                    + "Returns an empty list if nothing matches.")
    @GetMapping("/products/search")
    public List<Product> search(@RequestParam String name) {
        return productService.findByName(name);
    }

    @Operation(summary = "Get a product by ID",
            description = "Returns one product. Responds 404 Not Found if no product has this id.")
    @GetMapping("/products/{id}")
    public Product getProductById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    // Product is abstract now so Jackson cant create it, using DigitalProduct for now
    @Operation(summary = "Add a product (digital by default)",
            description = "Creates a digital product and returns it with 201 Created. "
                    + "Leave out the id to have one assigned. "
                    + "Responds 400 Bad Request if the JSON is invalid or a numeric field is missing.")
    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public Product addProduct(@RequestBody DigitalProduct product) {
        return productService.addProduct(product);
    }

    @Operation(summary = "Add a new digital product",
            description = "Creates a digital product and returns it with 201 Created. "
                    + "Leave out the id to have one assigned. "
                    + "Responds 400 Bad Request if the JSON is invalid or a numeric field is missing.")
    @PostMapping("/products/digital")
    @ResponseStatus(HttpStatus.CREATED)
    public Product addDigitalProduct(@RequestBody DigitalProduct product) {
        return productService.addProduct(product);
    }

    @Operation(summary = "Add a new physical product",
            description = "Creates a physical product and returns it with 201 Created. "
                    + "Leave out the id to have one assigned. "
                    + "Responds 400 Bad Request if the JSON is invalid or a numeric field is missing.")
    @PostMapping("/products/physical")
    @ResponseStatus(HttpStatus.CREATED)
    public Product addPhysicalProduct(@RequestBody PhysicalProduct product) {
        return productService.addProduct(product);
    }

    @Operation(summary = "Delete a product by ID",
            description = "Removes the product and returns 200 OK with an empty body. "
                    + "Responds 404 Not Found if no product has this id.")
    @DeleteMapping("/products/{id}")
    public void deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
    }
}
