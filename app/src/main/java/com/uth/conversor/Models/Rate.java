package com.uth.conversor.Models;

public class Rate {
    private int id;
    private String fromCode;
    private String toCode;
    private double rate;

    public Rate(int id, String fromCode, String toCode, double rate) {
        this.id = id;
        this.fromCode = fromCode;
        this.toCode = toCode;
        this.rate = rate;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFromCode() { return fromCode; }
    public void setFromCode(String fromCode) { this.fromCode = fromCode; }

    public String getToCode() { return toCode; }
    public void setToCode(String toCode) { this.toCode = toCode; }

    public double getRate() { return rate; }
    public void setRate(double rate) { this.rate = rate; }
}