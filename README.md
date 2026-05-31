# Hệ Thống Quản Lý Sách Thư Viện
**Java + JDBC + MySQL**

---

## Cấu trúc project

```
library-project/
├── sql/
│   └── setup.sql                  ← Tạo DB, bảng, dữ liệu mẫu
└── src/com/library/
    ├── Book.java                  ← Entity class
    ├── BookManager.java           ← Logic JDBC (CRUD + tìm kiếm)
    └── Main.java                  ← Menu console
```

---

## Hướng dẫn cài đặt

### Bước 1 – Chạy script SQL
```bash
mysql -u root -p < sql/setup.sql
```
Script tự động tạo `library_db`, bảng `books`, và 5 dòng dữ liệu mẫu.

### Bước 2 – Tải MySQL JDBC Driver
Tải `mysql-connector-j-x.x.x.jar` tại:
https://dev.mysql.com/downloads/connector/j/

### Bước 3 – Chỉnh thông tin kết nối
Mở `BookManager.java`, sửa:
```java
private static final String DB_URL  = "jdbc:mysql://localhost:3306/library_db...";
private static final String DB_USER = "root";
private static final String DB_PASS = "your_password";   // ← đổi password
```

### Bước 4 – Biên dịch và chạy
```bash
# Windows
javac -cp ".;mysql-connector-j-x.x.x.jar" -encoding UTF-8 src/com/library/*.java -d out/
java  -cp ".;mysql-connector-j-x.x.x.jar;out" com.library.Main

# Linux / macOS (dấu ; → :)
javac -cp ".:mysql-connector-j-x.x.x.jar" -encoding UTF-8 src/com/library/*.java -d out/
java  -cp ".:mysql-connector-j-x.x.x.jar:out" com.library.Main
```

---

## Thiết kế các lớp

### Book (entity)
| Trường         | Kiểu     | Ghi chú                      |
|----------------|----------|------------------------------|
| id             | int      | Tự sinh bởi DB               |
| title          | String   | Tên sách                     |
| author         | String   | Tác giả                      |
| publishedYear  | int      | Năm xuất bản (1000–nay)      |
| price          | double   | Giá (≥ 0)                    |

### BookManager (JDBC logic)
| Phương thức                              | Mô tả                                    |
|------------------------------------------|------------------------------------------|
| `addBook(Book book)`                     | Kiểm tra trùng → INSERT                  |
| `updateBook(int id, Book book)`          | Kiểm tra tồn tại + trùng → UPDATE        |
| `deleteBook(int id)`                     | Kiểm tra tồn tại → DELETE                |
| `findBooksByAuthor(String author)`       | SELECT LIKE (không phân biệt hoa thường) |
| `listAllBooks()`                         | SELECT * ORDER BY id                     |

### Main (console)
- Vòng lặp `while` + `switch` cho menu
- `readString()` – kiểm tra chuỗi rỗng
- `readInt()` – bắt `NumberFormatException`
- `readDouble()` – bắt `NumberFormatException`, kiểm tra số âm

---

## Xử lý lỗi

| Tình huống                        | Cách xử lý                                      |
|-----------------------------------|-------------------------------------------------|
| Nhập tên / tác giả trống          | Thông báo + yêu cầu nhập lại (vòng lặp)        |
| Nhập năm / giá sai kiểu           | `NumberFormatException` → thông báo rõ          |
| Nhập giá âm                       | Kiểm tra `value < 0` → thông báo + nhập lại    |
| Thêm sách bị trùng tên + tác giả  | Kiểm tra DB trước INSERT → thông báo lỗi       |
| Cập nhật / xóa ID không tồn tại   | Kiểm tra `existsById()` → thông báo lỗi        |
| Lỗi kết nối hoặc câu SQL sai      | `SQLException` → in `e.getMessage()`           |
