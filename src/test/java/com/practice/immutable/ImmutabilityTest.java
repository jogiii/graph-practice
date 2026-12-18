package com.practice.immutable;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImmutabilityTest {

    @Test
    void broken_subclassCanChangeName() {
        var sneaky = new ImmutabilityDemo.SneakyEmployee("Amit", List.of("Java"), new Date(0));
        BrokenEmployee asParent = sneaky;
        sneaky.rename("Hacker");
        assertEquals("Hacker", asParent.getName());
    }

    @Test
    void broken_inputAndGetterChangesLeakIn() {
        List<String> skills = new ArrayList<>(List.of("Java"));
        Date date = new Date(0);
        var broken = new BrokenEmployee("Amit", skills, date);

        skills.add("Hacked");
        date.setTime(999);
        assertEquals(List.of("Java", "Hacked"), broken.getSkills());
        assertEquals(999, broken.getJoiningDate().getTime());

        broken.getSkills().add("Again");
        broken.getJoiningDate().setTime(12345);
        assertEquals(List.of("Java", "Hacked", "Again"), broken.getSkills());
        assertEquals(12345, broken.getJoiningDate().getTime());
    }

    @Test
    void immutable_inputChangesDoNotLeakIn() {
        List<String> skills = new ArrayList<>(List.of("Java"));
        Date date = new Date(0);
        var good = new ImmutableEmployee("Amit", skills, date);

        skills.add("Hacked");
        date.setTime(999);
        assertEquals(List.of("Java"), good.getSkills());
        assertEquals(0, good.getJoiningDate().getTime());
    }

    @Test
    void immutable_getterChangesDoNotLeakIn() {
        var good = new ImmutableEmployee("Amit", List.of("Java"), new Date(0));

        assertThrows(UnsupportedOperationException.class, () -> good.getSkills().add("Hacked"));
        good.getJoiningDate().setTime(12345);
        assertEquals(0, good.getJoiningDate().getTime());
    }

    @Test
    void immutable_withSkillReturnsNewObject() {
        var good = new ImmutableEmployee("Amit", List.of("Java"), new Date(0));
        var updated = good.withSkill("Spring");

        assertNotSame(good, updated);
        assertEquals(List.of("Java"), good.getSkills());
        assertEquals(List.of("Java", "Spring"), updated.getSkills());
    }

    @Test
    void reflection_breaksFinalClassButNotRecord() {
        var good = new ImmutableEmployee("Amit", List.of("Java"), new Date(0));
        assertEquals("BROKEN", ImmutabilityDemo.breakWithReflection(good, "name", "Reflected"));
        assertEquals("Reflected", good.getName());

        var rec = new EmployeeRecord("Amit", List.of("Java"), LocalDate.of(2024, 1, 1));
        assertTrue(ImmutabilityDemo.breakWithReflection(rec, "name", "Reflected").startsWith("SAFE"));
        assertEquals("Amit", rec.name());
    }

    @Test
    void record_copiesSkillsDefensively() {
        List<String> skills = new ArrayList<>(List.of("Java"));
        var rec = new EmployeeRecord("Amit", skills, LocalDate.of(2024, 1, 1));

        skills.add("Hacked");
        assertEquals(List.of("Java"), rec.skills());
        assertThrows(UnsupportedOperationException.class, () -> rec.skills().add("Hacked"));
    }
}
