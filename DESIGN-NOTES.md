# Design Notes — Tutorial 7

**(a) Modularity:** I applied the Dependency Inversion Principle by making `ProductService` depend only on the `ProductRepository` interface (`repository/ProductRepository.java`), so the service holds the business rules while all storage lives behind that interface in `repository/InMemoryProductRepository.java`.

**(b) Testability:** Because `ProductController` and `ProductService` now receive their dependencies through constructors into `final` fields instead of `@Autowired` fields, a test can create `new ProductService(fakeRepository)` with a hand-written or mocked `ProductRepository`, which was impossible in Lecture 6 when the product list was built inside the service and the controller's field was set by reflection.

**(c) The swap test:** Moving to a database would mean adding one new class such as `JdbcProductRepository implements ProductRepository` and removing or demoting `InMemoryProductRepository`, while `ProductService.java` and `ProductController.java` would not change a single line because they only know the four methods of the interface.
