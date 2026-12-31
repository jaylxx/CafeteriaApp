package com.example.cafeteriaapp.model;

import java.util.ArrayList;
import java.util.Locale;

public class SchoolBreak {

    public static final int KITCHEN_LEAD = 30;
    public static final int WORKERS = 2;

    private int number;
    private int start;
    private int end;
    private int load;

    public SchoolBreak(int number, int start, int end) {
        this.number = number;
        this.start = start;
        this.end = end;
    }

    public static ArrayList<SchoolBreak> getAll() {
        ArrayList<SchoolBreak> breaks = new ArrayList<>();
        breaks.add(new SchoolBreak(1, 9 * 60 + 50, 10 * 60 + 25));
        breaks.add(new SchoolBreak(2, 11 * 60 + 45, 12 * 60 + 5));
        breaks.add(new SchoolBreak(3, 13 * 60 + 25, 13 * 60 + 35));
        breaks.add(new SchoolBreak(4, 14 * 60 + 15, 14 * 60 + 45));
        return breaks;
    }

    public int getNumber() {
        return number;
    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }

    public int getLoad() {
        return load;
    }

    public void setLoad(int load) {
        this.load = load;
    }

    public int getReadyTime(int orderPrep, int now) {
        int kitchenStart = Math.max(now, start - KITCHEN_LEAD + divideUp(load));
        return Math.max(start, kitchenStart + divideUp(orderPrep));
    }

    public int getMinutesToEat(int orderPrep, int now) {
        return Math.max(0, end - getReadyTime(orderPrep, now));
    }

    public boolean isOver(int now) {
        return now >= end;
    }

    public String getTimeText() {
        return formatTime(start) + "–" + formatTime(end);
    }

    public static String formatTime(int minutes) {
        return String.format(Locale.US, "%02d:%02d", minutes / 60, minutes % 60);
    }

    private static int divideUp(int prep) {
        return (prep + WORKERS - 1) / WORKERS;
    }
}
