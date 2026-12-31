package com.example.cafeteriaapp.model;

import java.util.ArrayList;

public class Order {

    private String key;
    private String date;
    private int breakNumber;
    private String breakTime;
    private ArrayList<FoodItem> items;
    private double total;
    private int prepTime;
    private String status;

    public Order() {
    }

    public Order(String key, String date, int breakNumber, String breakTime, ArrayList<FoodItem> items, double total, int prepTime) {
        this.key = key;
        this.date = date;
        this.breakNumber = breakNumber;
        this.breakTime = breakTime;
        this.items = items;
        this.total = total;
        this.prepTime = prepTime;
        this.status = "התקבלה";
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getBreakNumber() {
        return breakNumber;
    }

    public void setBreakNumber(int breakNumber) {
        this.breakNumber = breakNumber;
    }

    public String getBreakTime() {
        return breakTime;
    }

    public void setBreakTime(String breakTime) {
        this.breakTime = breakTime;
    }

    public ArrayList<FoodItem> getItems() {
        return items;
    }

    public void setItems(ArrayList<FoodItem> items) {
        this.items = items;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public int getPrepTime() {
        return prepTime;
    }

    public void setPrepTime(int prepTime) {
        this.prepTime = prepTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
