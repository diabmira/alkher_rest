package com.dineeasy.utils;

import com.dineeasy.models.Dish;
import com.dineeasy.models.OrderItem;
import java.util.ArrayList;
import java.util.List;

public class CartManager {
    private static final List<OrderItem> cartItems = new ArrayList<>();

    public static List<OrderItem> getItems() {
        return cartItems;
    }

    public static void addDish(Dish dish) {
        for (OrderItem item : cartItems) {
            if (item.getDishId().equals(dish.getId())) {
                item.setQuantity(item.getQuantity() + 1);
                return;
            }
        }
        cartItems.add(new OrderItem(dish.getId(), dish.getName(), dish.getImageUrl(), 1, dish.getPrice()));
    }

    public static void increase(String dishId) {
        for (OrderItem item : cartItems) {
            if (item.getDishId().equals(dishId)) {
                item.setQuantity(item.getQuantity() + 1);
                return;
            }
        }
    }

    public static void decrease(String dishId) {
        for (int i = 0; i < cartItems.size(); i++) {
            OrderItem item = cartItems.get(i);
            if (item.getDishId().equals(dishId)) {
                if (item.getQuantity() <= 1) cartItems.remove(i);
                else item.setQuantity(item.getQuantity() - 1);
                return;
            }
        }
    }

    public static double total() {
        double sum = 0;
        for (OrderItem item : cartItems) sum += item.getQuantity() * item.getUnitPrice();
        return sum;
    }

    public static void clear() {
        cartItems.clear();
    }
}
