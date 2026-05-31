package com.library;

import java.util.List;
import java.util.Scanner;

/**
 * Lớp Main – chương trình chính của hệ thống quản lý thư viện.
 * Chỉ chịu trách nhiệm hiển thị menu và đọc dữ liệu từ console.
 * Toàn bộ logic nghiệp vụ được uỷ quyền cho BookManager.
 */
public class Main {

    private static final BookManager bm      = new BookManager();
    private static final Scanner     scanner = new Scanner(System.in, "UTF-8");

    public static void main(String[] args) {
        printBanner();

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Chọn chức năng: ");

            switch (choice) {
                case 1 -> handleAddBook();
                case 2 -> handleUpdateBook();
                case 3 -> handleDeleteBook();
                case 4 -> handleFindByAuthor();
                case 5 -> handleListAll();
                case 0 -> {
                    System.out.println("\nCảm ơn bạn đã sử dụng hệ thống. Tạm biệt!");
                    running = false;
                }
                default -> System.out.println("[LỖI] Lựa chọn không hợp lệ, vui lòng thử lại.");
            }
        }
        scanner.close();
    }

    // ================================================================
    // XỬ LÝ TỪNG CHỨC NĂNG
    // ================================================================

    /** Chức năng 1: Thêm sách */
    private static void handleAddBook() {
        System.out.println("\n--- THÊM SÁCH MỚI ---");
        String title  = readString("Tên sách        : ");
        String author = readString("Tác giả         : ");
        int    year   = readInt   ("Năm xuất bản    : ");
        double price  = readDouble("Giá (VNĐ)       : ");

        Book book = new Book(title, author, year, price);
        bm.addBook(book);
    }

    /** Chức năng 2: Cập nhật sách */
    private static void handleUpdateBook() {
        System.out.println("\n--- CẬP NHẬT THÔNG TIN SÁCH ---");
        handleListAll();   // Hiển thị danh sách để người dùng chọn ID

        int id = readInt("Nhập ID sách cần cập nhật: ");

        System.out.println("Nhập thông tin mới (để trống sẽ báo lỗi):");
        String title  = readString("Tên sách mới    : ");
        String author = readString("Tác giả mới     : ");
        int    year   = readInt   ("Năm xuất bản    : ");
        double price  = readDouble("Giá mới (VNĐ)   : ");

        Book book = new Book(title, author, year, price);
        bm.updateBook(id, book);
    }

    /** Chức năng 3: Xóa sách */
    private static void handleDeleteBook() {
        System.out.println("\n--- XÓA SÁCH ---");
        handleListAll();

        int id = readInt("Nhập ID sách cần xóa: ");

        // Xác nhận trước khi xóa
        System.out.print("Xác nhận xóa sách ID " + id + "? (y/n): ");
        String confirm = scanner.nextLine().trim();
        if (confirm.equalsIgnoreCase("y")) {
            bm.deleteBook(id);
        } else {
            System.out.println("Đã hủy thao tác xóa.");
        }
    }

    /** Chức năng 4: Tìm kiếm theo tác giả */
    private static void handleFindByAuthor() {
        System.out.println("\n--- TÌM KIẾM THEO TÁC GIẢ ---");
        String author = readString("Nhập tên tác giả: ");

        List<Book> books = bm.findBooksByAuthor(author);
        System.out.println("\nKết quả tìm kiếm cho tác giả: \"" + author + "\"");
        printBookTable(books);
    }

    /** Chức năng 5: Liệt kê tất cả sách */
    private static void handleListAll() {
        List<Book> books = bm.listAllBooks();
        System.out.println("\n--- DANH SÁCH TẤT CẢ SÁCH ---");
        printBookTable(books);
    }

    // ================================================================
    // TIỆN ÍCH IN ẤN
    // ================================================================

    private static void printBanner() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║     HỆ THỐNG QUẢN LÝ SÁCH THƯ VIỆN      ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("┌──────────────────────────────────────────┐");
        System.out.println("│                MENU CHÍNH                │");
        System.out.println("├──────────────────────────────────────────┤");
        System.out.println("│  1. Thêm sách mới                        │");
        System.out.println("│  2. Cập nhật thông tin sách              │");
        System.out.println("│  3. Xóa sách                             │");
        System.out.println("│  4. Tìm kiếm theo tác giả               │");
        System.out.println("│  5. Hiển thị tất cả sách                 │");
        System.out.println("│  0. Thoát                                │");
        System.out.println("└──────────────────────────────────────────┘");
    }

    /** In danh sách sách dưới dạng bảng có căn chỉnh cột. */
    private static void printBookTable(List<Book> books) {
        String separator = "─".repeat(85);
        System.out.println(separator);
        System.out.println(Book.tableHeader());
        System.out.println(separator);

        if (books.isEmpty()) {
            System.out.println("  (Không có dữ liệu)");
        } else {
            books.forEach(System.out::println);
            System.out.println(separator);
            System.out.println("  Tổng: " + books.size() + " cuốn sách");
        }
        System.out.println(separator);
    }

    // ================================================================
    // ĐỌC DỮ LIỆU TỪ CONSOLE – có try/catch xử lý lỗi nhập liệu
    // ================================================================

    /**
     * Đọc chuỗi không rỗng. Lặp lại nếu người dùng bỏ trống.
     */
    private static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String input = scanner.nextLine();
                if (input == null || input.isBlank()) {
                    System.out.println("[LỖI] Không được để trống, vui lòng nhập lại.");
                } else {
                    return input.trim();
                }
            } catch (Exception e) {
                System.out.println("[LỖI] " + e.getMessage());
            }
        }
    }

    /**
     * Đọc số nguyên. Lặp lại nếu người dùng nhập sai kiểu dữ liệu.
     */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    System.out.println("[LỖI] Vui lòng nhập một số nguyên.");
                    continue;
                }
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("[LỖI] Sai kiểu dữ liệu – vui lòng nhập số nguyên.");
            } catch (Exception e) {
                System.out.println("[LỖI] " + e.getMessage());
            }
        }
    }

    /**
     * Đọc số thực (double). Lặp lại nếu người dùng nhập sai kiểu dữ liệu.
     */
    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    System.out.println("[LỖI] Vui lòng nhập một số.");
                    continue;
                }
                double value = Double.parseDouble(line);
                if (value < 0) {
                    System.out.println("[LỖI] Giá trị không được âm.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("[LỖI] Sai kiểu dữ liệu – vui lòng nhập số (ví dụ: 99000.00).");
            } catch (Exception e) {
                System.out.println("[LỖI] " + e.getMessage());
            }
        }
    }
}
