package com.practice.immutable;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

// Har "attack" ko teeno classes pe chala ke dekho: BrokenEmployee toot-ta hai, baaki nahi.
public class ImmutabilityDemo {

    // Attack 1 (subclass): BrokenEmployee final nahi hai, to ye "employee" apna naam badal sakta hai.
    static class SneakyEmployee extends BrokenEmployee {
        private String sneakyName;

        SneakyEmployee(String name, List<String> skills, Date joiningDate) {
            super(name, skills, joiningDate);
            this.sneakyName = name;
        }

        @Override
        public String getName() { return sneakyName; }

        void rename(String newName) { this.sneakyName = newName; }
    }

    // Attack 5 (reflection): private final field ko zabardasti badalna.
    static String breakWithReflection(Object target, String fieldName, Object newValue) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, newValue);
            return "BROKEN";
        } catch (ReflectiveOperationException | RuntimeException e) {
            return "SAFE (" + e.getClass().getSimpleName() + ")";
        }
    }

    public static void main(String[] args) {
        System.out.println("===== ❌ BrokenEmployee =====");

        // Attack 1: subclass
        SneakyEmployee sneaky = new SneakyEmployee("Amit", List.of("Java"), new Date(0));
        BrokenEmployee asParent = sneaky;
        sneaky.rename("Hacker");
        System.out.println("1. Subclass        → name = " + asParent.getName());

        // Attack 2: constructor mein diya hua object baad mein badlo
        List<String> skills = new ArrayList<>(List.of("Java"));
        Date date = new Date(0);
        BrokenEmployee broken = new BrokenEmployee("Amit", skills, date);
        skills.add("Hacked");
        date.setTime(999);
        System.out.println("2. Input change    → " + broken);

        // Attack 3: getter se mila object badlo
        broken.getSkills().add("Hacked-again");
        broken.getJoiningDate().setTime(12345);
        System.out.println("3. Getter change   → " + broken);

        // Attack 5: reflection
        System.out.println("5. Reflection      → " + breakWithReflection(broken, "name", "Reflected"));
        System.out.println("                     " + broken);

        System.out.println();
        System.out.println("===== ✅ ImmutableEmployee =====");

        List<String> skills2 = new ArrayList<>(List.of("Java"));
        Date date2 = new Date(0);
        ImmutableEmployee good = new ImmutableEmployee("Amit", skills2, date2);

        // Attack 1: `class X extends ImmutableEmployee` likhoge to compile error (final class).
        System.out.println("1. Subclass        → compile error: cannot inherit from final ImmutableEmployee");

        skills2.add("Hacked");
        date2.setTime(999);
        System.out.println("2. Input change    → " + good);

        try {
            good.getSkills().add("Hacked-again");
        } catch (UnsupportedOperationException e) {
            System.out.println("3. Getter list     → UnsupportedOperationException");
        }
        good.getJoiningDate().setTime(12345);
        System.out.println("3. Getter Date     → " + good);

        ImmutableEmployee updated = good.withSkill("Spring");
        System.out.println("4. withSkill       → old: " + good.getSkills() + ", new: " + updated.getSkills());

        System.out.println("5. Reflection      → " + breakWithReflection(good, "name", "Reflected"));
        System.out.println("                     " + good + "   ← reflection se final class bhi toot jaati hai");

        System.out.println();
        System.out.println("===== ✅ EmployeeRecord =====");

        EmployeeRecord rec = new EmployeeRecord("Amit", new ArrayList<>(List.of("Java")), LocalDate.of(2024, 1, 1));
        System.out.println("5. Reflection      → " + breakWithReflection(rec, "name", "Reflected"));
        System.out.println("                     " + rec + "   ← record ke final fields reflection se nahi badalte");
    }
}
