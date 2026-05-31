package com.library;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp BookManager – xử lý toàn bộ logic JDBC cho bảng books.
 * Mỗi phương thức tự mở/đóng Connection (try-with-resources).
 */
public class BookManager {

    // ----------------------------------------------------------------
    // Thông tin kết nối – chỉnh lại cho đúng môi trường của bạn
    // ----------------------------------------------------------------
    private static final String DB_URL  = "jdbc:mysql://localhost:3306/library_db"
                                        + "?useUnicode=true&characterEncoding=UTF-8"
                                        + "&serverTimezone=Asia/Ho_Chi_Minh";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "your_password";   // ← đổi password

    static {
        // Nạp JDBC driver một lần khi class được load
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("[LỖI] Không tìm thấy MySQL JDBC Driver: " + e.getMessage());
        }
    }

    // ----------------------------------------------------------------
    // Lấy kết nối
    // ----------------------------------------------------------------
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    // ================================================================
    // 1. THÊM SÁCH
    // ================================================================
    /**
     * Thêm sách mới. Kiểm tra trùng (title + author) trước khi INSERT.
     *
     * @param book đối tượng Book cần thêm (id sẽ được DB tự sinh)
     * @return true nếu thêm thành công, false nếu trùng hoặc lỗi
     */
    public boolean addBook(Book book) {
        // -- Validate đầu vào --
        if (!validateBook(book)) return false;

        // -- Kiểm tra trùng --
        if (isDuplicate(book.getTitle(), book.getAuthor(), -1)) {
            System.out.println("[LỖI] Sách \"" + book.getTitle()
                    + "\" của \"" + book.getAuthor() + "\" đã tồn tại trong thư viện.");
            return false;
        }

        String sql = "INSERT INTO books (title, author, published_year, price) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setInt   (3, book.getPublishedYear());
            ps.setDouble(4, book.getPrice());
            ps.executeUpdate();

            // Lấy ID vừa được sinh tự động
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                book.setId(keys.getInt(1));
            }

            System.out.println("[OK] Đã thêm sách ID " + book.getId() + ": \"" + book.getTitle() + "\"");
            return true;

        } catch (SQLException e) {
            System.out.println("[LỖI DB] " + e.getMessage());
            return false;
        }
    }

    // ================================================================
    // 2. CẬP NHẬT THÔNG TIN SÁCH
    // ================================================================
    /**
     * Cập nhật thông tin sách theo ID. Chỉ cập nhật nếu sách tồn tại.
     *
     * @param id   ID sách cần cập nhật
     * @param book thông tin mới
     * @return true nếu cập nhật thành công
     */
    public boolean updateBook(int id, Book book) {
        // -- Validate --
        if (!validateBook(book)) return false;

        // -- Kiểm tra sách tồn tại --
        if (!existsById(id)) {
            System.out.println("[LỖI] Không tìm thấy sách với ID = " + id);
            return false;
        }

        // -- Kiểm tra trùng (loại trừ chính nó) --
        if (isDuplicate(book.getTitle(), book.getAuthor(), id)) {
            System.out.println("[LỖI] Sách \"" + book.getTitle()
                    + "\" của \"" + book.getAuthor() + "\" đã tồn tại (ID khác).");
            return false;
        }

        String sql = "UPDATE books SET title=?, author=?, published_year=?, price=? WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setInt   (3, book.getPublishedYear());
            ps.setDouble(4, book.getPrice());
            ps.setInt   (5, id);
            ps.executeUpdate();

            System.out.println("[OK] Đã cập nhật thông tin sách ID " + id);
            return true;

        } catch (SQLException e) {
            System.out.println("[LỖI DB] " + e.getMessage());
            return false;
        }
    }

    // ================================================================
    // 3. XÓA SÁCH
    // ================================================================
    /**
     * Xóa sách theo ID. Kiểm tra tồn tại trước khi xóa.
     *
     * @param id ID sách cần xóa
     * @return true nếu xóa thành công
     */
    public boolean deleteBook(int id) {
        if (!existsById(id)) {
            System.out.println("[LỖI] Không tìm thấy sách với ID = " + id);
            return false;
        }

        String sql = "DELETE FROM books WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
            System.out.println("[OK] Đã xóa sách ID " + id);
            return true;

        } catch (SQLException e) {
            System.out.println("[LỖI DB] " + e.getMessage());
            return false;
        }
    }

    // ================================================================
    // 4. TÌM KIẾM THEO TÁC GIẢ
    // ================================================================
    /**
     * Tìm tất cả sách của một tác giả (không phân biệt hoa/thường).
     *
     * @param author tên tác giả cần tìm
     * @return danh sách Book khớp (rỗng nếu không tìm thấy)
     */
    public List<Book> findBooksByAuthor(String author) {
        List<Book> result = new ArrayList<>();

        String sql = "SELECT * FROM books WHERE author LIKE ? ORDER BY published_year";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + author.trim() + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                result.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.out.println("[LỖI DB] " + e.getMessage());
        }

        return result;
    }

    // ================================================================
    // 5. LIỆT KÊ TẤT CẢ SÁCH
    // ================================================================
    /**
     * Trả về toàn bộ danh sách sách, sắp xếp theo ID.
     *
     * @return List<Book> (rỗng nếu thư viện chưa có sách)
     */
    public List<Book> listAllBooks() {
        List<Book> result = new ArrayList<>();

        String sql = "SELECT * FROM books ORDER BY id";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.out.println("[LỖI DB] " + e.getMessage());
        }

        return result;
    }

    // ================================================================
    // PHƯƠNG THỨC HỖ TRỢ (private)
    // ================================================================

    /** Ánh xạ một dòng ResultSet → đối tượng Book. */
    private Book mapRow(ResultSet rs) throws SQLException {
        return new Book(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getInt("published_year"),
                rs.getDouble("price")
        );
    }

    /** Kiểm tra sách có tồn tại theo ID không. */
    private boolean existsById(int id) {
        String sql = "SELECT COUNT(*) FROM books WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;

        } catch (SQLException e) {
            System.out.println("[LỖI DB] " + e.getMessage());
            return false;
        }
    }

    /**
     * Kiểm tra trùng lặp (title + author).
     *
     * @param excludeId ID cần loại trừ (dùng khi update). Truyền -1 khi thêm mới.
     */
    private boolean isDuplicate(String title, String author, int excludeId) {
        String sql = "SELECT COUNT(*) FROM books WHERE title = ? AND author = ? AND id <> ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, title.trim());
            ps.setString(2, author.trim());
            ps.setInt   (3, excludeId);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;

        } catch (SQLException e) {
            System.out.println("[LỖI DB] " + e.getMessage());
            return false;
        }
    }

    /**
     * Validate thông tin Book trước khi gửi xuống DB.
     *
     * @return true nếu hợp lệ
     */
    private boolean validateBook(Book book) {
        if (book.getTitle() == null || book.getTitle().isBlank()) {
            System.out.println("[LỖI] Tên sách không được để trống.");
            return false;
        }
        if (book.getAuthor() == null || book.getAuthor().isBlank()) {
            System.out.println("[LỖI] Tên tác giả không được để trống.");
            return false;
        }
        int currentYear = java.time.Year.now().getValue();
        if (book.getPublishedYear() < 1000 || book.getPublishedYear() > currentYear) {
            System.out.println("[LỖI] Năm xuất bản không hợp lệ (1000 – " + currentYear + ").");
            return false;
        }
        if (book.getPrice() < 0) {
            System.out.println("[LỖI] Giá sách không được âm.");
            return false;
        }
        return true;
    }
}
