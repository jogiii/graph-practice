package com.practice.immutable;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

// ✅ Sahi immutable class: 5 rules follow karti hai.
public final class ImmutableEmployee {              // ✅ 1. final → koi subclass nahi

    private final String name;                      // ✅ 2. private final fields
    private final List<String> skills;
    private final Date joiningDate;

    public ImmutableEmployee(String name, List<String> skills, Date joiningDate) {
        this.name = Objects.requireNonNull(name);
        this.skills = List.copyOf(skills);                          // ✅ 3. defensive copy IN (aur unmodifiable)
        this.joiningDate = new Date(joiningDate.getTime());         // ✅ 3. defensive copy IN
    }

    public String getName() { return name; }        // ✅ 4. no setters

    public List<String> getSkills() { return skills; }              // List.copyOf already unmodifiable hai

    public Date getJoiningDate() { return new Date(joiningDate.getTime()); }   // ✅ 5. defensive copy OUT

    // "Badalna" ho to naya object lautao, purana same rahe.
    public ImmutableEmployee withSkill(String skill) {
        List<String> newSkills = new ArrayList<>(skills);
        newSkills.add(skill);
        return new ImmutableEmployee(name, newSkills, joiningDate);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof ImmutableEmployee e
                && name.equals(e.name) && skills.equals(e.skills) && joiningDate.equals(e.joiningDate);
    }

    @Override
    public int hashCode() { return Objects.hash(name, skills, joiningDate); }

    @Override
    public String toString() {
        return "ImmutableEmployee{name=" + name + ", skills=" + skills + ", joiningDate=" + joiningDate.getTime() + "}";
    }
}
