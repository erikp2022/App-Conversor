package com.uth.conversor.Models;

public class Conversion {
    private int id;
    private String fromCode;
    private String toCode;
    private double amount;
    private double result;
    private String date;
    private int isFavorite; // 0 = Falso, 1 = Verdadero

    public Conversion(int id, String fromCode, String toCode, double amount, double result, String date, int isFavorite) {
        this.id = id;
        this.fromCode = fromCode;
        this.toCode = toCode;
        this.amount = amount;
        this.result = result;
        this.date = date;
        this.isFavorite = isFavorite;
    }

    // Getters y Setters
    public int getId() { return id; }
    public String getFromCode() { return fromCode; }
    public String getToCode() { return toCode; }
    public double getAmount() { return amount; }
    public double getResult() { return result; }
    public String getDate() { return date; }
    public int getIsFavorite() { return isFavorite; }
    public void setIsFavorite(int isFavorite) { this.isFavorite = isFavorite; }
}