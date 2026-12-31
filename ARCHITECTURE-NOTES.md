# Architecture Notes — Tutorial 9

## Layer audit

Checked by reading every controller, service and repository class. After the changes below, `mvn test` ends with BUILD SUCCESS (22 tests).

- **A — Pass.** No controller references a repository. `ProductController` has one field, `ProductService`.
- **B — Pass.** `ProductService` does not use `ResponseEntity`, `HttpStatus` or anything from `org.springframework.http`.
- **C — Pass.** Every `ProductController` method is one line that calls one service method, and no controller contains an `if`. Note: `CustomerController`, `AddressController` and `HelloController` return fixed sample data from Tutorials 1 and 2, so they have no service layer. They contain no business rules.
- **D — Pass.** `ProductService` throws `ProductNotFoundException`, and only `GlobalExceptionHandler` turns it into a 404.
- **E — Pass.** The field and constructor parameter in `ProductService` are both of type `ProductRepository`, the interface.
- **F — Pass.** There is no `new ProductService`, no `new InMemoryProductRepository` and no `@Autowired` field in `src/main/java`.
- **G — Pass.** The only fields in the controllers and the service are `final` collaborators. `store` and `nextId` in `InMemoryProductRepository` are the data itself.

**Fixed while documenting the API (not a layer violation):** the three POST endpoints in `ProductController` returned 200 OK. They now return 201 Created through `@ResponseStatus(HttpStatus.CREATED)`.

## Figures

- **Figure 1:** Swagger UI with a summary on every endpoint — `docs/images/swagger-summaries.png`
- **Figure 2:** GET by id expanded, showing the 404 description — `docs/images/swagger-get-by-id.png`
- **Figure 3:** Sequence diagram for POST /products (`ProductRepository` is implemented by `InMemoryProductRepository`) — `docs/diagrams/post-sequence.png`, source `post-sequence.puml`
- **Figure 4:** Class diagram of all layers — `docs/diagrams/class-diagram.png`, source `class-diagram.puml`. This replaces the earlier diagrams in `docs/uml`.

### Trace table for POST /products

| # | Arrow | From | To | Label |
|---|---|---|---|---|
| 1 | Call | Client | ProductController | POST /products {name, price, downloadUrl, fileSizeMB} |
| 2 | Call | ProductController | ProductService | addProduct(product) |
| 3 | Call | ProductService | ProductRepository | save(product) |
| 4 | Return | ProductRepository | ProductService | savedProduct (id assigned) |
| 5 | Return | ProductService | ProductController | savedProduct |
| 6 | Return | ProductController | Client | 201 Created {id, name, price, downloadUrl, ...} |

## Architecture rationale

### 1. Name the architecture

The product API uses a three-layer architecture. `ProductController` handles HTTP only, `ProductService` finds, adds and deletes products and decides when one is missing, and `InMemoryProductRepository` stores the data behind the `ProductRepository` interface. Figure 4 shows all three layers.

### 2. Justify it with a quality

Coupling between the service and storage is low because the `ProductService` constructor takes the `ProductRepository` interface, and Spring supplies the implementation by dependency injection. Cohesion is high because each class has one job: `ProductService` throws `ProductNotFoundException`, and only `GlobalExceptionHandler` knows that this means a 404.

### 3. Show the evidence

Figure 3 traces POST /products through each layer without skipping one. `ProductServiceTest` replaces the repository with a Mockito mock, so its eight tests run without any storage. All seven checks in the layer audit above pass, and Figure 1 shows every documented endpoint.

### 4. State the trade-off

Storage is in memory to keep the scope on object-oriented design. The cost is that `InMemoryProductRepository` loses every added product on restart, and two running copies of the application would not share data. Moving to a database would need a new class implementing `ProductRepository`, plus a database dependency and mapping for the `Product` hierarchy, but `ProductService` would not change.

## Self-audit, LO1–LO5

| LO | Evidence | Status |
|---|---|---|
| LO1 | `Product` (abstract), `DigitalProduct`, `PhysicalProduct`, `Discountable`; `getSummary()` called through a `List<Product>` in `ProductService.getAllSummaries` | Not sure: negative prices get past validation on POST (see Still to do) |
| LO2 | 200, 201 and 404 checked against the running app; `GlobalExceptionHandler`; constructor injection | Not sure: DELETE returns 200, not 204 |
| LO3 | Layer audit above; `ProductRepository`; 22 passing tests including Mockito and the `@WebMvcTest` in `ProductControllerTest` | Done |
| LO4 | Architecture rationale above; `TESTING-NOTES.md` | Missing: sustainability and ethics points (Lecture 10) |
| LO5 | Figures 1–4; Git history; AI use below | Done |

## Still to do

1. **By 22 December 2026:** reject negative prices on POST. `Product.setPrice` checks the price but the `Product` constructor does not, and JSON requests go through the constructor, so `{"price": -1}` is accepted with 201.
2. **By 24 December 2026:** add `ProductControllerTest` tests for POST (201) and DELETE, which are still untested. Question for my tutor: should DELETE return 204 No Content instead of 200?
3. **By 28 December 2026:** write the sustainability and ethics points after Lecture 10.

## AI use

Claude (Anthropic) was used for this tutorial. It was asked to complete the Tutorial 9 lab guide on this project. It wrote the `@Operation` text, changed the POST status code to 201, drew both PlantUML diagrams, took the Swagger screenshots, carried out the layer audit and drafted these notes, including the rationale.
