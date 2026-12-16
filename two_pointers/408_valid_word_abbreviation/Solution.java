/*
408. Valid Word Abbreviation
https://leetcode.com/problems/valid-word-abbreviation/

Check whether abbr represents word. Letters must match exactly, and each
number skips that many characters. Numbers cannot have leading zeros.
*/

class Solution {
    public boolean validWordAbbreviation(String word, String abbr) {
        if (word.length() < abbr.length()) return false;

        int n = word.length();
        int m = abbr.length();
        int j = 0, i = 0;

        while (i < n && j < m) {
            char c = abbr.charAt(j);

            if (Character.isDigit(c)) {
                int count = 0;
                if (c == '0') return false;

                while (j < m && abbr.charAt(j) >= '0' && abbr.charAt(j) <= '9') {
                    count = count * 10 + (abbr.charAt(j) - '0');
                    j++;
                }

                i += count;
            } else {
                if (word.charAt(i) != abbr.charAt(j)) return false;
                i++;
                j++;
            }
        }

        return i == n && j == m;
    }

    /*
     Solution 2 handles a number and a letter in the same iteration, so it
     must recheck both pointer bounds before comparing letters.

     The if/else approach above returns to the outer loop after processing
     a number. The loop condition checks both bounds again, eliminating
     several explicit checks and special cases.
    */
    public boolean validWordAbbreviation2222(String word, String abbr) {
        if (word.length() < abbr.length()) return false;

        int n = word.length();
        int m = abbr.length();
        int j = 0, i = 0;
        while (i < n) {
            int count = 0;
            while (j < m && abbr.charAt(j) >= '0' && abbr.charAt(j) <= '9') {
                if (count == 0 && abbr.charAt(j) == '0') return false;
                count = count * 10 + (abbr.charAt(j) - '0');
                j++;
            }

            if (count > 0) {
                i += count;
            }

            if (i == n && j == m) return true;
            if (i >= n || j >= m) return false;
            if (word.charAt(i) != abbr.charAt(j)) return false;

            i++;
            j++;
        }

        return i == n && j == m ? true : false;
    }
}
