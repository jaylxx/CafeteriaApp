package com.example.cafeteriaapp.model;

import java.util.ArrayList;

public class Cart {

    private static ArrayList<FoodItem> items = new ArrayList<>();

    public static void add(FoodItem item) {
        items.add(item);
    }

    public static void remove(int position) {
        items.remove(position);
    }

    public static ArrayList<FoodItem> getItems() {
        return items;
    }

    public static int getCount() {
        return items.size();
    }

    public static double getTotal() {
        double total = 0;
        for (FoodItem item : items) {
            total += item.getPrice();
        }
        return total;
    }

    public static int getPrepTime() {
        int prepTime = 0;
        for (FoodItem item : items) {
            prepTime += item.getPrepTime();
        }
        return prepTime;
    }

    public static void clear() {
        items.clear();
    }
}
