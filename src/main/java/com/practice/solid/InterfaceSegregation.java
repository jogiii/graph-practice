package com.practice.solid;

// I: Interface Segregation Principle
// Class ko woh methods implement karne pe majboor mat karo jo woh use nahi karti.
// Ek mota interface nahi, kai chhote interfaces.
public class InterfaceSegregation {

    // ❌ Bad: Robot ko bhi eat() implement karna pad raha hai.
    interface BadWorker {
        void work();

        void eat();
    }

    static class BadRobot implements BadWorker {
        public void work() { System.out.println("Robot working"); }

        public void eat() { throw new UnsupportedOperationException("Robot doesn't eat"); }
    }

    // ✅ Good: interface tod do, har class sirf wahi choose kare jo uspe lagu hota hai.
    interface Workable {
        String work();
    }

    interface Eatable {
        String eat();
    }

    static class Human implements Workable, Eatable {
        public String work() { return "Human working"; }

        public String eat() { return "Human eating"; }
    }

    static class Robot implements Workable {
        public String work() { return "Robot working"; }
    }

    public static void main(String[] args) {
        Human human = new Human();
        Robot robot = new Robot();
        System.out.println(human.work());
        System.out.println(human.eat());
        System.out.println(robot.work());
    }
}
