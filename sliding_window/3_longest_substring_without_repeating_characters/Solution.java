/*
3. Longest Substring Without Repeating Characters
https://leetcode.com/problems/longest-substring-without-repeating-characters/

Return the length of the longest contiguous substring containing no repeated
characters.
*/

class Solution {
    /**
     * O(N) time, O(1) space for the fixed ASCII character set.
     */
    public int lengthOfLongestSubstring(String s) {
        if (s == null || s.equals("")) return 0;
        if (s.length() == 1) return 1;

        int[] map = new int[128]; // ASCII symbols
        int notUnique = 0;

        int res = 0;
        int begin = 0;
        for (int end = 0; end < s.length(); end++) {
            char endChar = s.charAt(end);
            map[endChar]++;
            if (map[endChar] > 1) notUnique++;

            while (begin < s.length() && notUnique > 0) {
                char beginChar = s.charAt(begin);
                map[beginChar]--;
                if (map[beginChar] >= 1) notUnique--;
                begin++;
            }

            res = Math.max(res, end - begin + 1);
        }

        return res;
    }
}
