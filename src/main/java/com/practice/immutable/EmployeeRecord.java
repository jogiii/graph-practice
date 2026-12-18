package com.practice.immutable;

import java.time.LocalDate;
import java.util.List;

// ✅ Modern tareeka: record automatically final class + private final fields + no setters.
// Bas mutable collection ki defensive copy khud karni padti hai.
// LocalDate already immutable hai, isliye uski copy ki zarurat nahi.
public record EmployeeRecord(String name, List<String> skills, LocalDate joiningDate) {

    public EmployeeRecord {
        skills = List.copyOf(skills);
    }
}
