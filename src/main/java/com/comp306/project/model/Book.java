package com.comp306.project.model;

public class Book {
    private String title;
    private String isbn;
    private String category;
    private int year;

    public Book() {
    }

    public Book(String title, String isbn, String category, int year) {
        this.title = title;
        this.isbn = isbn;
        this.category = category;
        this.year = year;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
}
