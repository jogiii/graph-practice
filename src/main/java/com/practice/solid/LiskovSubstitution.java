package com.practice.solid;

import java.util.List;

// L: Liskov Substitution Principle
// Jahan parent type use hota hai, wahan koi bhi subtype bina surprise ke chalna chahiye.
public class LiskovSubstitution {

    // ❌ Bad: Penguin ek Bird hai, par "har bird fly karta hai" wala promise tod deta hai.
    static class BadBird {
        void fly() { System.out.println("flying"); }
    }

    static class BadPenguin extends BadBird {
        @Override
        void fly() { throw new UnsupportedOperationException("Penguin can't fly"); }
    }

    static void badMigrate(List<BadBird> birds) {
        birds.forEach(BadBird::fly); // Penguin pe crash
    }

    // ✅ Good: jo sach hai wahi model karo. Sirf udne wale birds fly() ka promise dete hain.
    interface Bird {
        String name();
    }

    interface FlyingBird extends Bird {
        String fly();
    }

    record Sparrow() implements FlyingBird {
        public String name() { return "Sparrow"; }

        public String fly() { return name() + " is flying"; }
    }

    record Penguin() implements Bird {
        public String name() { return "Penguin"; }
    }

    // Sirf FlyingBird accept karta hai, isliye Penguin yahan aa hi nahi sakta (compile error).
    static void migrate(List<FlyingBird> birds) {
        birds.forEach(b -> System.out.println(b.fly()));
    }

    public static void main(String[] args) {
        migrate(List.of(new Sparrow()));                  // Sparrow is flying
        System.out.println(new Penguin().name() + " walks");

        try {
            badMigrate(List.of(new BadBird(), new BadPenguin()));
        } catch (UnsupportedOperationException e) {
            System.out.println("Bad version crashed: " + e.getMessage());
        }
    }
}
