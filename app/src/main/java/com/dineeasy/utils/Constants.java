package com.dineeasy.utils;

public class Constants {
    public static final String USERS = "users";
    public static final String MENU = "menu";
    public static final String ORDERS = "orders";
    public static final String TABLES = "tables";
    public static final String BOOKINGS = "bookings";
    public static final String RESTAURANT = "restaurant";

    public static final String ROLE_CUSTOMER = "customer";
    public static final String ROLE_WAITER = "waiter";
    public static final String ROLE_ADMIN = "admin";

    /** Fixed demo accounts (Email/Password). Firebase requires password length ≥ 6 — UI still uses admin/admin, app maps to these. */
    public static final String DEMO_ADMIN_EMAIL = "admin@alkher.restaurant";
    public static final String DEMO_ADMIN_PASSWORD = "admin1";
    public static final String DEMO_WAITER_EMAIL = "waiter@alkher.restaurant";
    public static final String DEMO_WAITER_PASSWORD = "waiter1";

    public static final String ORDER_RECEIVED = "received";
    public static final String ORDER_PREPARING = "preparing";
    public static final String ORDER_READY = "ready";
    public static final String ORDER_SERVED = "served";
    public static final String ORDER_PICKED_UP = "picked-up";

    public static final String CHANNEL_ORDERS = "orders_channel";
    public static final String EXTRA_TARGET = "target_screen";
}
