package com.example.mybank;

public class users {

    public String uid;
    public String accountNumber;
    public String name;
    public String email;
    public String passwordHash;
    public double balance;


    // Required default constructor for Firebase
    public users() {}

    public users(String uid, String accountNumber, String name, String email,
                String passwordHash, double balance) {

        this.uid = uid;
        this.accountNumber = accountNumber;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.balance = balance;

    }
}
