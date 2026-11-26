package com.saucedemo.data;

/** Test users and the messages the application is expected to show. */
public final class TestData {

    public static final String PASSWORD = "secret_sauce";
    public static final String STANDARD_USER = "standard_user";
    public static final String LOCKED_OUT_USER = "locked_out_user";
    public static final String INVALID_USER = "invalid_user";
    public static final String INVALID_PASSWORD = "wrong_password";

    public static final String LOCKED_OUT_ERROR = "Epic sadface: Sorry, this user has been locked out.";
    public static final String INVALID_CREDENTIALS_ERROR =
            "Epic sadface: Username and password do not match any user in this service";
    public static final String USERNAME_REQUIRED_ERROR = "Epic sadface: Username is required";
    public static final String PASSWORD_REQUIRED_ERROR = "Epic sadface: Password is required";
    public static final String INVENTORY_ACCESS_ERROR =
            "Epic sadface: You can only access '/inventory.html' when you are logged in.";

    public static final int PRODUCT_COUNT = 6;
    public static final String BACKPACK = "Sauce Labs Backpack";
    public static final String BIKE_LIGHT = "Sauce Labs Bike Light";

    private TestData() {
    }
}
