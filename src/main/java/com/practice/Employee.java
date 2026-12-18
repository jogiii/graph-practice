package com.practice;

import java.math.BigDecimal;
import java.util.Objects;

public final class Employee {

    private final String id;
    private final String name;
    private final BigDecimal salary;

    public Employee(String id, String name, double salary) {
        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.name = name;
        this.salary = BigDecimal.valueOf(salary);
    }

    @Override
    public boolean equals(Object o){
        if(this ==o) return true;
        if(!(o instanceof Employee other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode(){
        return id.hashCode();
    }

    // getters only - fields are final, so the class stays immutable
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    // "withers" return a new copy instead of mutating this object
    public Employee withName(String name) {
        return new Employee(id, name, salary.doubleValue());
    }

    public Employee withSalary(double salary) {
        return new Employee(id, name, salary);
    }

    @Override
    public String toString() {
        return "Employee{id='" + id + "', name='" + name + "', salary=" + salary + "}";
    }
}
