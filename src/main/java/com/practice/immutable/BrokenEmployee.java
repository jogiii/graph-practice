package com.practice.immutable;

import java.util.Date;
import java.util.List;

// ❌ Dekhne mein immutable (private final fields, no setters), par 4 jagah se toot jaata hai.
public class BrokenEmployee {                       // ❌ 1. final nahi → subclass bana sakte ho

    private final String name;
    private final List<String> skills;              // final sirf reference ko lock karta hai, list ko nahi
    private final Date joiningDate;                 // Date khud mutable hai

    public BrokenEmployee(String name, List<String> skills, Date joiningDate) {
        this.name = name;
        this.skills = skills;                       // ❌ 2. caller ki list ka reference store kiya
        this.joiningDate = joiningDate;             // ❌ 2. caller ki Date ka reference store kiya
    }

    public String getName() { return name; }

    public List<String> getSkills() { return skills; }          // ❌ 3. andar ki list bahar de di

    public Date getJoiningDate() { return joiningDate; }        // ❌ 3. andar ki Date bahar de di

    @Override
    public String toString() {
        return "BrokenEmployee{name=" + getName() + ", skills=" + skills + ", joiningDate=" + joiningDate.getTime() + "}";
    }
}
