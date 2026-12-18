class Solution {
    public boolean isValidSudoku(char[][] board) {
        Set<Character> validSudokuSet;

        for(int i=0;i<board.length;i++) {
            validSudokuSet = new HashSet<>();
            for(int j=0;j<board[0].length;j++) {
                if(board[i][j] != '.') {
                    if(validSudokuSet.contains(board[i][j])) {
                        return false;
                    }
                    validSudokuSet.add(board[i][j]);
                }
            }
        }

        System.out.println("test");
        for(int i=0;i<board.length;i++) {
            validSudokuSet = new HashSet<>();
            for(int j=0;j<board[0].length;j++) {
                if(board[j][i] != '.') {
                    if(validSudokuSet.contains(board[j][i])) {
                        System.out.println(i + " " + j);
                        return false;
                    }
                    validSudokuSet.add(board[j][i]);
                }
            }
        }

        for (int square = 0; square < 9; square++) {
            validSudokuSet = new HashSet<>();
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    int row = (square / 3) * 3 + i;
                    int col = (square % 3) * 3 + j;
                    if (board[row][col] == '.') continue;
                    if (validSudokuSet.contains(board[row][col])) return false;
                    validSudokuSet.add(board[row][col]);
                }
            }
        }

        return true;
    }
}
