/*
443. String Compression
https://leetcode.com/problems/string-compression/

Compress consecutive equal characters into the character followed by its count
when the count exceeds one. Write the compressed result into the input array
and return its length. The problem requires constant extra space.
*/

class Solution {
    /**
     * O(N) time, O(N) extra space for the StringBuilder.
     * This version does not satisfy the constant-extra-space requirement.
     */
    public int compress(char[] chars) {
        StringBuilder sb = new StringBuilder();
        int begin = 0, end = 0;
        int n = chars.length;

        for (; end <= n; end++) {
            if (end == n || chars[end] != chars[begin]) {
                sb.append(chars[begin]);
                if (end - begin != 1) sb.append(end - begin);
                begin = end;
            } else {
                continue; // extend window, because chars[end] == chars[begin]
            }
        }

        for (int i = 0; i < sb.length(); i++) {
            chars[i] = sb.charAt(i);
        }

        return sb.length();
    }
}
