import java.util.*;
import java.util.function.*;
import java.util.stream.*;

record Employee(String name, String dept, int age, double salary, List<String> skills) {}
record Order(int id, String customer, String category, double amount, int qty) {}

List<Employee> employees = List.of(
        new Employee("Alice",  "Engineering", 34, 120_000, List.of("Java", "SQL", "Kafka")),
        new Employee("Bob",    "Engineering", 28,  95_000, List.of("Java", "Docker")),
        new Employee("Carla",  "Sales",       41,  70_000, List.of("CRM", "Negotiation")),
        new Employee("Dmitri", "Sales",       36,  82_000, List.of("CRM", "SQL")),
        new Employee("Eve",    "HR",          30,  65_000, List.of("Recruiting")),
        new Employee("Farid",  "Engineering", 45, 150_000, List.of("Java", "Kubernetes", "SQL")),
        new Employee("Grace",  "HR",          52,  88_000, List.of("Recruiting", "Law")),
        new Employee("Hiro",   "Sales",       25,  55_000, List.of("CRM")));

List<Order> orders = List.of(
        new Order(1, "Alice",  "Books",       25.0, 2),
        new Order(2, "Bob",    "Electronics", 300.0, 1),
        new Order(3, "Alice",  "Electronics", 150.0, 2),
        new Order(4, "Carla",  "Books",       40.0, 4),
        new Order(5, "Bob",    "Toys",        20.0, 5),
        new Order(6, "Dmitri", "Toys",        35.0, 1),
        new Order(7, "Carla",  "Electronics", 500.0, 1));

void main() {
    // paste an exercise solution here


    List<String> list = employees.stream()
            .filter(e -> e.age() > 35)
            .map(e -> e.name().toUpperCase())
            .sorted()
            .toList();

    List<String> list1 = employees.stream()
            .sorted(Comparator.comparingDouble(Employee::salary).reversed())
            .limit(3)
            .map(Employee::name)
            .toList();

    List<String> list2 = employees.stream()
            .map(Employee::dept)
            .distinct()
            .sorted()
            .toList();

   // IO.print(list2);

    double sum = employees.stream()
            .mapToDouble(Employee::salary)
            .sum();

    //IO.print(sum);

// Terminal Operations: forEach, collect, reduce, count, anyMatch, allMatch, noneMatch, findFirst, findAny

    int totalAge = employees.stream()
            .mapToInt(Employee::age)
            .reduce(0, Integer::sum);

    IO.print(totalAge);

    String oldest = employees.stream()
            .max(Comparator.comparingInt(Employee::age))
            .map(Employee::name)
            .orElse("No employees");

    String youngest = employees.stream()
            .min(Comparator.comparingInt(Employee::age))
            .map(Employee::name)
            .orElse("No employees");

    IntSummaryStatistics stats = employees.stream()
            .mapToInt(Employee::age)
            .summaryStatistics();

    //IO.print(stats);

    String s = employees.stream()
            .filter(e -> e.dept()
                    .equals("Sales") && e.salary > 80_000)
            .findFirst()
            .map(Employee::name)
            .orElse("No employee found");

    //IO.print(s);
    TreeMap<String, List<String>> collect = employees.stream()
            .collect(Collectors.groupingBy(Employee::dept,
                    TreeMap::new,
                    Collectors.mapping(Employee::name, Collectors.toList())
            ));


    TreeMap<String, Long> collect1 = employees.stream()
            .collect(Collectors.groupingBy(Employee::dept,
                    TreeMap::new,
                    Collectors.counting()));

    TreeMap<String, Double> collect2 = employees.stream()
            .collect(Collectors.groupingBy(Employee::dept,
                    TreeMap::new,
                    Collectors.summingDouble(Employee::salary)));

    employees.stream()
            .collect(Collectors.groupingBy(Employee :: dept,
                    TreeMap :: new,
                    Collectors.maxBy(Comparator.comparingDouble(Employee::salary))))
            .forEach((dept, emp) -> IO.println(dept + " -> " +emp.map(Employee::name).orElse("No employee")));



    //ry: For each department, return the name of the highest-paid employee.

    List<Integer> product = List.of(1,2,3,4,5);
    product.stream()
            .collect(Collectors.averagingInt(Integer::intValue));

    product.stream()
            .mapToInt(Integer::intValue)
            .average()
            .orElse(0.0);

    product.stream()
            .sorted(Comparator.reverseOrder())
            .findFirst();

    product.stream()
            .max(Integer::compare)
            .orElse(0);

    product.stream()
            .mapToInt(Integer::intValue)
            .min()
            .orElse(0);
    int i = product.stream()
                    .min(Integer::compareTo)
            .orElse(0);

    IO.print(i);

    product.stream()
            .anyMatch(n ->n ==3);

    product.stream()
            .filter(n ->n%2==0)
            .collect(Collectors.toList());

    List<String> str = List.of("apple", "banana", "cherry", "date", "elderberry");

    List<String> collect3 = str.stream()
            .map(String::toUpperCase)
            .collect(Collectors.toList());


    product.stream()
                    .map(n -> n*n)
                            .collect(Collectors.toList());

   // IO.print(collect3);


    //longest string in list
    List<String> words = List.of("apple", "banana", "cherry", "date", "elderberry");
    String longestWord = words.stream()
            .min(Comparator.comparingInt(String::length))
            .orElse("No words");
    IO.print(longestWord);

    Map<Integer, List<String>> collect4 = words.stream()
            .collect(Collectors.groupingBy(String::length));
    IO.print(
collect4
    );

    employees.stream()
            .collect(Collectors.groupingBy(Employee::dept,
                    Collectors.mapping(Employee::name, Collectors.toList())));

}