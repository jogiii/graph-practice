package com.practice.streams;

import java.util.List;

public class Demo {
    static void main() {
        List<Integer> numbers = List.of(1,2,3,4,5);
    int sum = numbers.stream()
            .mapToInt(Integer:: intValue)
            .sum();

    IO.print(sum);

    }
}
