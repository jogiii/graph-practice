package com.practice.array;

public class ValidSudoku {

    // Algo (ek pass, 3 tracker):
    // 1. rows[r][d], cols[c][d], boxes[b][d] = "digit d is row/col/box mein aa chuka hai?"
    // 2. Har cell (r, c) pe: '.' hai to skip
    //    d = digit - '1' (0..8), b = (r / 3) * 3 + c / 3 (0..8)
    // 3. rows[r][d] / cols[c][d] / boxes[b][d] mein se koi true -> duplicate -> false
    //    warna teeno ko true mark karo
    // 4. Poora board ho gaya -> true
    // Time: O(81) = O(1), Space: O(3 * 81) = O(1)
    public boolean isValidSudoku(char[][] board) {
        boolean[][] rows = new boolean[9][9];
        boolean[][] cols = new boolean[9][9];
        boolean[][] boxes = new boolean[9][9];

        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                char ch = board[r][c];
                if (ch == '.') {
                    continue;
                }
                int d = ch - '1';                 // '1' -> 0, '9' -> 8
                int b = (r / 3) * 3 + c / 3;      // kaunsa 3x3 box

                if (rows[r][d] || cols[c][d] || boxes[b][d]) {
                    return false;
                }
                rows[r][d] = true;
                cols[c][d] = true;
                boxes[b][d] = true;
            }
        }
        return true;
    }

    public static void main(String[] args) {
        ValidSudoku solution = new ValidSudoku();

        char[][] valid = {
                {'5', '3', '.', '.', '7', '.', '.', '.', '.'},
                {'6', '.', '.', '1', '9', '5', '.', '.', '.'},
                {'.', '9', '8', '.', '.', '.', '.', '6', '.'},
                {'8', '.', '.', '.', '6', '.', '.', '.', '3'},
                {'4', '.', '.', '8', '.', '3', '.', '.', '1'},
                {'7', '.', '.', '.', '2', '.', '.', '.', '6'},
                {'.', '6', '.', '.', '.', '.', '2', '8', '.'},
                {'.', '.', '.', '4', '1', '9', '.', '.', '5'},
                {'.', '.', '.', '.', '8', '.', '.', '7', '9'}
        };
        IO.println(solution.isValidSudoku(valid)); // expected: true

        // Same board, sirf top-left '5' -> '8': column 0 mein do '8' (aur box 0 mein bhi)
        char[][] colDuplicate = copy(valid);
        colDuplicate[0][0] = '8';
        IO.println(solution.isValidSudoku(colDuplicate)); // expected: false

        // Row 0 mein do '5' (col 6 aur box 2 mein 5 nahi hai)
        char[][] rowDuplicate = copy(valid);
        rowDuplicate[0][6] = '5';
        IO.println(solution.isValidSudoku(rowDuplicate)); // expected: false

        // Box 0 mein do '9' (row/col alag): (0,2) aur (2,1)
        char[][] boxDuplicate = copy(valid);
        boxDuplicate[0][2] = '9';
        IO.println(solution.isValidSudoku(boxDuplicate)); // expected: false

        // Khaali board valid hai
        char[][] empty = new char[9][9];
        for (char[] row : empty) {
            java.util.Arrays.fill(row, '.');
        }
        IO.println(solution.isValidSudoku(empty)); // expected: true
    }

    private static char[][] copy(char[][] board) {
        char[][] result = new char[9][];
        for (int r = 0; r < 9; r++) {
            result[r] = board[r].clone();
        }
        return result;
    }
}
