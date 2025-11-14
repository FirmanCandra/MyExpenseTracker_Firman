package com.informatika.myexpensetracker;

public class Expense {
    private String id;           // bisa pakai timestamp string
    private String name;
    private long amount;
    private String category;
    private String date;         // simpan sebagai teks: dd/MM/yyyy

    public Expense(String id, String name, long amount, String category, String date) {
        this.id = id;
        this.name = name;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public long getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public String getDate() {
        return date;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAmount(long amount) {
        this.amount = amount;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
