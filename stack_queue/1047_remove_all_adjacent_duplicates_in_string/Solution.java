/*
1047. Remove All Adjacent Duplicates In String
https://leetcode.com/problems/remove-all-adjacent-duplicates-in-string/

Repeatedly remove pairs of equal adjacent characters until no such pair remains.
Return the unique resulting string.
*/

import java.util.ArrayDeque;
import java.util.Deque;

class Solution {
    /*
     Optimal canonical solution

     acbbcaca -> accaca -> aaca -> ca
     acbbcaac -> accc -> ac
     aaaa -> ""
     aaaaa -> a
    */
    public String removeDuplicates555(String s) {
        int n = s.length();
        StringBuilder sb = new StringBuilder(); // use as a stack
        for (int i = 0; i < n; i++) {
            int last = sb.length() - 1;
            if (last >= 0 && sb.charAt(last) == s.charAt(i)) {
                sb.deleteCharAt(last); // pop last item
            } else {
                sb.append(s.charAt(i));
            }
        }

        return sb.toString();
    }

    /**
     * Two pointers solution: simulate a stack inside a character array.
     */
    public String removeDuplicates(String s) {
        int n = s.length();
        char[] chars = s.toCharArray();
        int size = 0; // like a stack pointer

        for (int i = 0; i < n; i++) {
            if (size > 0 && chars[size - 1] == chars[i]) {
                size--; // similar to pop last item
            } else {
                chars[size++] = s.charAt(i);
            }
        }

        return new String(chars, 0, size);
    }

    public String removeDuplicates444(String s) {
        int n = s.length();
        Deque<Character> stack = new ArrayDeque<>(); // use as a stack
        for (int i = 0; i < n; i++) {
            if (!stack.isEmpty() && stack.peek() == s.charAt(i)) {
                stack.pop();
            } else {
                stack.push(s.charAt(i));
            }
        }

        StringBuilder sb = new StringBuilder();
        while (!stack.isEmpty()) {
            sb.append(stack.removeLast());
        }

        return sb.toString();
    }

    // Brute force
    public String removeDuplicates333(String s) {
        return remove(new StringBuilder(s));
    }

    private String remove(StringBuilder s) {
        boolean removed = false;

        StringBuilder next = new StringBuilder();
        int n = s.length();
        for (int i = 0; i < n; i++) {
            if (i + 1 < n && s.charAt(i) == s.charAt(i + 1)) {
                i++; // skip
                removed = true;
                continue;
            }
            next.append(s.charAt(i));
        }

        if (removed) return remove(next);
        return next.toString();
    }

    // Incorrect because it can mark overlapping pairs for removal.
    public String removeDuplicates2222(String s) {
        int n = s.length();
        boolean[] avoid = new boolean[n];

        for (int i = 0; i < n; i++) {
            int lo = i;
            int hi = i + 1;

            while (lo >= 0 && hi < n && s.charAt(lo) == s.charAt(hi)) {
                avoid[lo] = true;
                avoid[hi] = true;
                lo--;
                hi++;
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            if (!avoid[i]) sb.append(s.charAt(i));
        }

        return sb.toString();
    }
}
