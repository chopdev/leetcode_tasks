/*
1762. Buildings With an Ocean View
https://leetcode.com/problems/buildings-with-an-ocean-view/description/

The ocean is to the right. Return the indices of buildings strictly taller
than every building to their right, in increasing index order.
*/

import java.util.ArrayDeque;
import java.util.Deque;

class Solution {
    /*
     [2, 7, 4, 4, 5, 4, 3] -> [1, 4, 5, 6]

     O(N) time, O(N) space
    */
    public int[] findBuildings2222(int[] heights) {
        Deque<Integer> stack = new ArrayDeque<>();

        for (int i = heights.length - 1; i >= 0; i--) {
            if (stack.isEmpty() || heights[stack.peek()] < heights[i]) {
                stack.push(i);
            }
        }

        int[] res = new int[stack.size()];
        for (int i = 0; i < res.length; i++) res[i] = stack.pop();

        return res;
    }

    // Maintain decreasing heights by popping candidates blocked by an equally tall or taller building.
    public int[] findBuildings(int[] heights) {
        Deque<Integer> stack = new ArrayDeque<>();

        for (int i = 0; i < heights.length; i++) {
            while (!stack.isEmpty() && heights[i] >= heights[stack.peek()]) {
                stack.pop();
            }

            stack.push(i);
        }

        int[] res = new int[stack.size()];
        for (int i = 0; i < res.length; i++) res[i] = stack.removeLast();

        return res;
    }
}
