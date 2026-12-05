package com.practice.array;

import java.util.ArrayList;
import java.util.List;

public class EncodeDecodeStrings {

    // Algo (length prefix):
    // encode: har string ke aage "length#" lagao aur sab jod do
    //         ["lint", "code"] -> "4#lint4#code"
    // decode: i se '#' tak padho -> length mili
    //         '#' ke baad exactly length chars uthao -> ek string
    //         i ko us string ke end pe le jao, repeat
    // String ke andar '#' ya digits ho to bhi safe: content kabhi parse nahi hota,
    // sirf length ke hisaab se kaata jaata hai.
    // Time: O(total chars), Space: O(total chars)
    public String encode(List<String> strs) {
        StringBuilder sb = new StringBuilder();
        for (String s : strs) {
            sb.append(s.length()).append('#').append(s);
        }
        return sb.toString();
    }

    public List<String> decode(String encoded) {
        List<String> result = new ArrayList<>();
        int i = 0;
        while (i < encoded.length()) {
            int hash = encoded.indexOf('#', i);           // length ke baad wala '#'
            int length = Integer.parseInt(encoded.substring(i, hash));
            int start = hash + 1;
            result.add(encoded.substring(start, start + length));
            i = start + length;                           // agli string ki length yahan se shuru
        }
        return result;
    }

    public static void main(String[] args) {
        EncodeDecodeStrings codec = new EncodeDecodeStrings();

        List<List<String>> tests = List.of(
                List.of("lint", "code", "love", "you"),     // normal
                List.of("we", "say", ":", "yes"),           // special char
                List.of("a#b", "12#", "#"),                 // '#' aur digits string ke andar
                List.of("", "", "x"),                       // empty strings
                List.of("hello world, this is long"),       // length 2 digits wali
                List.of()                                   // empty list
        );

        for (List<String> original : tests) {
            String encoded = codec.encode(original);
            List<String> decoded = codec.decode(encoded);
            IO.println(original + " -> \"" + encoded + "\" -> " + decoded
                    + (original.equals(decoded) ? "  ✅" : "  ❌"));
        }
    }
}
