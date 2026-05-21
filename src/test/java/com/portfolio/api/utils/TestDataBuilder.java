package com.portfolio.api.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Builder pattern utility for creating test data objects.
 * Provides fluent API for constructing User and Order objects
 * with sensible defaults and random data generation.
 */
public class TestDataBuilder {

    private static final Random RANDOM = new Random();
    private static final String[] FIRST_NAMES = {"Alice", "Bob", "Charlie", "Diana", "Eve", "Frank", "Grace", "Henry"};
    private static final String[] LAST_NAMES = {"Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis"};
    private static final String[] JOBS = {"QA Engineer", "Developer", "Designer", "Product Manager", "DevOps Engineer", "Data Analyst"};
    private static final String[] ITEMS = {"Laptop", "Keyboard", "Mouse", "Monitor", "Headphones", "Webcam", "USB Hub", "Desk Lamp"};

    // ==================== User Builder ====================

    public static UserBuilder aUser() {
        return new UserBuilder();
    }

    public static class UserBuilder {
        private Integer id;
        private String name;
        private String email;
        private String job;

        public UserBuilder withId(int id) {
            this.id = id;
            return this;
        }

        public UserBuilder withName(String name) {
            this.name = name;
            return this;
        }

        public UserBuilder withEmail(String email) {
            this.email = email;
            return this;
        }

        public UserBuilder withJob(String job) {
            this.job = job;
            return this;
        }

        public UserBuilder withRandomData() {
            this.id = randomId();
            this.name = randomName();
            this.email = randomEmail();
            this.job = randomJob();
            return this;
        }

        public User build() {
            return new User(
                id != null ? id : randomId(),
                name != null ? name : randomName(),
                email != null ? email : randomEmail(),
                job != null ? job : randomJob()
            );
        }
    }

    public record User(int id, String name, String email, String job) {
    }

    // ==================== Order Builder ====================

    public static OrderBuilder anOrder() {
        return new OrderBuilder();
    }

    public static class OrderBuilder {
        private Integer id;
        private Integer userId;
        private List<String> items;
        private Double total;

        public OrderBuilder withId(int id) {
            this.id = id;
            return this;
        }

        public OrderBuilder withUserId(int userId) {
            this.userId = userId;
            return this;
        }

        public OrderBuilder withItems(List<String> items) {
            this.items = items;
            return this;
        }

        public OrderBuilder withItem(String item) {
            if (this.items == null) {
                this.items = new ArrayList<>();
            }
            this.items.add(item);
            return this;
        }

        public OrderBuilder withTotal(double total) {
            this.total = total;
            return this;
        }

        public OrderBuilder withRandomData() {
            this.id = randomId();
            this.userId = randomId();
            this.items = randomItems();
            this.total = randomTotal();
            return this;
        }

        public Order build() {
            return new Order(
                id != null ? id : randomId(),
                userId != null ? userId : randomId(),
                items != null ? items : randomItems(),
                total != null ? total : randomTotal()
            );
        }
    }

    public record Order(int id, int userId, List<String> items, double total) {
    }

    // ==================== Random Data Helpers ====================

    public static int randomId() {
        return RANDOM.nextInt(1, 10000);
    }

    public static String randomName() {
        String firstName = FIRST_NAMES[RANDOM.nextInt(FIRST_NAMES.length)];
        String lastName = LAST_NAMES[RANDOM.nextInt(LAST_NAMES.length)];
        return firstName + " " + lastName;
    }

    public static String randomEmail() {
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        return "user." + uuid + "@example.com";
    }

    public static String randomJob() {
        return JOBS[RANDOM.nextInt(JOBS.length)];
    }

    public static List<String> randomItems() {
        int count = RANDOM.nextInt(1, 5);
        List<String> selectedItems = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            selectedItems.add(ITEMS[RANDOM.nextInt(ITEMS.length)]);
        }
        return selectedItems;
    }

    public static double randomTotal() {
        return Math.round(RANDOM.nextDouble(10.0, 500.0) * 100.0) / 100.0;
    }
}
