package com.library;

/**
 * Lớp entity đại diện cho một cuốn sách trong thư viện.
 */
public class Book {

    private int    id;
    private String title;
    private String author;
    private int    publishedYear;
    private double price;

    // ----------------------------------------------------------------
    // Constructors
    // ----------------------------------------------------------------

    /** Constructor đầy đủ – dùng khi đọc từ DB (có id). */
    public Book(int id, String title, String author, int publishedYear, double price) {
        this.id            = id;
        this.title         = title;
        this.author        = author;
        this.publishedYear = publishedYear;
        this.price         = price;
    }

    /** Constructor không có id – dùng khi thêm sách mới. */
    public Book(String title, String author, int publishedYear, double price) {
        this(0, title, author, publishedYear, price);
    }

    // ----------------------------------------------------------------
    // Getters & Setters
    // ----------------------------------------------------------------

    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }

    public String getTitle()                { return title; }
    public void setTitle(String title)      { this.title = title; }

    public String getAuthor()               { return author; }
    public void setAuthor(String author)    { this.author = author; }

    public int getPublishedYear()                       { return publishedYear; }
    public void setPublishedYear(int publishedYear)     { this.publishedYear = publishedYear; }

    public double getPrice()                { return price; }
    public void setPrice(double price)      { this.price = price; }

    // ----------------------------------------------------------------
    // toString – dùng để in thông tin sách
    // ----------------------------------------------------------------
    @Override
    public String toString() {
        return String.format("%-5d %-35s %-22s %-6d %,10.0f đ",
                id, title, author, publishedYear, price);
    }

    /** Header bảng – dùng khi in danh sách. */
    public static String tableHeader() {
        return String.format("%-5s %-35s %-22s %-6s %12s",
                "ID", "TÊN SÁCH", "TÁC GIẢ", "NĂM", "GIÁ");
    }
}
