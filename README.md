# Ban Caffee - Spring Boot MVC

Bản chuyển đổi từ đồ án ASP.NET Core MVC `nguyenho205/Ban_Caffee` sang Java Spring Boot theo cấu trúc chuẩn Spring Initializr.

## Stack

- Java 17
- Spring Boot 3.3.6
- Spring MVC + Thymeleaf
- Spring Data JPA
- SQL Server JDBC
- BCrypt password encoder
- Session-based cart/login giống bản ASP.NET MVC

## Cấu trúc

```text
src/main/java/com/bancaffee
├── config          # Security/session config
├── controller      # Home, Cart, User, Order, ChatBot
├── dto             # Form DTO/ViewModel thay cho ASP.NET ViewModel
├── model           # Entity JPA + Cart/CartItem session model
├── repository      # Spring Data JPA repositories
├── service         # User/Cart/Order business services
└── util            # VietnameseHelper bỏ dấu tiếng Việt

src/main/resources
├── templates       # Thymeleaf views
├── static          # css/js/img/json
└── application.properties
```

## Chức năng đã chuyển

- Trang chủ danh sách sản phẩm, lọc theo danh mục, tìm kiếm không dấu, lọc giá, sắp xếp.
- Chi tiết sản phẩm và sản phẩm liên quan.
- Giỏ hàng lưu trong session: thêm, sửa số lượng, xóa.
- Đăng nhập/đăng ký khách hàng với BCrypt.
- Hồ sơ, sửa hồ sơ, đổi mật khẩu.
- Checkout, tạo đơn hàng và order detail.
- Lịch sử đơn hàng và chi tiết đơn hàng.
- Hủy đơn hàng khi đơn còn ở trạng thái `Chờ xác nhận`.
- Lọc đa điều kiện, sắp xếp mới nhất/giá tăng/giá giảm/phổ biến và Quick View modal ở trang chủ.
- Chọn phương thức thanh toán COD/Ví điện tử/Thẻ.
- Chặn truy cập trực tiếp `/admin` bằng filter: chưa đăng nhập về login, không đúng quyền trả 403.
- Liên hệ cửa hàng.
- ChatBot proxy sang Python API `/ask-ai`.
- Các entity chính và entity quản lý kho/nhân viên được giữ tên bảng/schema theo database cũ.

## Cấu hình database

Mặc định file `application.properties` dùng:

```properties
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=StoreManageMent;encrypt=true;trustServerCertificate=true
spring.datasource.username=sa
spring.datasource.password=123456789
spring.jpa.hibernate.ddl-auto=none
```

Nên chạy bằng biến môi trường:

```bash
set DB_URL=jdbc:sqlserver://localhost:1433;databaseName=StoreManageMent;encrypt=true;trustServerCertificate=true
set DB_USER=sa
set DB_PASSWORD=your_password
mvn spring-boot:run
```

Linux/macOS:

```bash
export DB_URL='jdbc:sqlserver://localhost:1433;databaseName=StoreManageMent;encrypt=true;trustServerCertificate=true'
export DB_USER='sa'
export DB_PASSWORD='your_password'
mvn spring-boot:run
```

## Lưu ý khi chạy

1. Project này không tự tạo bảng (`ddl-auto=none`) vì giữ database SQL Server hiện có của đồ án ASP.NET.
2. Phần Khách hàng đã được chỉnh theo file `StoreManageMent.bacpac`: `CustomerId CHAR(10)`, `UserName NVARCHAR(50)`, `IdNumber CHAR(11)`, `Gender NVARCHAR(5)`, `PhoneNum CHAR(10)`, `Email NVARCHAR(50)`.
3. Email và số điện thoại trong `customers.CustomerDetail` là unique, nên code đã kiểm tra trùng khi đăng ký/sửa hồ sơ.
4. Bản ASP.NET gọi stored procedure `customers.usp_CreateNewCustomer`; bản Spring hiện tạo trực tiếp `Customer` và `CustomerDetail` qua JPA.
5. Bản ASP.NET gọi service tạo đơn riêng; bản Spring tạo `Order` + `OrderDetail` qua JPA trong `OrderService.createOrder()`.
6. Copy toàn bộ ảnh/css/js/json từ `wwwroot` của repo cũ sang `src/main/resources/static` để giao diện giống hoàn toàn.

## Ghi chú database

Source này không yêu cầu thêm cột hoặc thêm bảng mới vào database. Các chức năng ở trang khách hàng được chỉnh theo cấu trúc database hiện tại. Vì database không có cột tồn kho theo từng sản phẩm trong `dbo.products`, phần kiểm tra/trừ tồn kho đã được bỏ khỏi code để tránh lỗi khi chạy.

## Chạy project

```bash
mvn clean package
mvn spring-boot:run
```

Truy cập: `http://localhost:8080`


## Ghi chú sửa lỗi trạng thái đơn hàng
Database gốc chỉ cho phép `orders.Status` nhận các giá trị: `Tiếp nhận`, `Hoàn thành`, `Đã hủy`. Vì vậy code lưu trạng thái mới là `Tiếp nhận`, còn giao diện khách hàng hiển thị là `Chờ xác nhận` để đúng yêu cầu đồ án mà không cần sửa database.
