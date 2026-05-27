-- Ghi chú cấu trúc đọc từ StoreManageMent.bacpac cho trang Khách hàng.
-- Không cần chạy nếu database của bạn được import trực tiếp từ file .bacpac.

-- customers.Customer
-- CustomerId CHAR(10) NOT NULL PRIMARY KEY
-- UserName NVARCHAR(50) NOT NULL UNIQUE
-- Password NVARCHAR(100) NOT NULL
-- Status NVARCHAR(50) NOT NULL DEFAULT N'Hoạt động'
-- CHECK Status IN (N'Hoạt động', N'Ngưng hoạt động')

-- customers.CustomerDetail
-- CustomerId CHAR(10) NOT NULL PRIMARY KEY, FK -> customers.Customer(CustomerId)
-- FullName NVARCHAR(50) NULL
-- IdNumber CHAR(11) NULL
-- Gender NVARCHAR(5) NULL
-- PhoneNum CHAR(10) NULL UNIQUE
-- Email NVARCHAR(50) NULL UNIQUE
-- Avatar NVARCHAR(500) NOT NULL DEFAULT N'/img/avatar-fb.jpg'
-- Addr NVARCHAR(100) NULL

-- Nếu trước đó đã chạy script đổi IdNumber lên NVARCHAR(12), muốn quay về đúng .bacpac thì chạy:
-- ALTER TABLE customers.CustomerDetail ALTER COLUMN IdNumber CHAR(11) NULL;
-- GO
