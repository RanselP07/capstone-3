# Public Static Void Games

Full-stack video game web application built with a **Spring Boot** REST API backend (Spring Data JPA, Spring Security, MySQL) and an **HTML, CSS, and JavaScript** frontend.

## Tech Stack

### Backend
* **Language:** Java
* **Framework:** Spring Boot (Spring Web, Spring Security, Spring Data JPA)
* **Database:** MySQL (inspected with MySQL Workbench)
* **Testing:** Insomnia

### Frontend
* **Core:** HTML5, CSS3, JavaScript (ES6+)
* **Integration:** Fetch API / REST calls to `http://localhost:8080`

## Project Structure

```text
easyshop/
├── backend/ (or root Spring Boot project)
│   └── src/main/java/org/yearup/
│       ├── controllers/       # Categories, Products, Cart, Profile, Orders, Authentication
│       ├── models/            # JPA entities (Category, Product, ShoppingCart, Profile, Order, OrderLineItem)
│       ├── repository/        # Spring Data JPA repositories
│       └── service/           # Business logic (CategoryService, ProductService, ShoppingCartService, ProfileService, OrderService)
└── frontend/
    ├── index.html
    ├── css/
    └── js/