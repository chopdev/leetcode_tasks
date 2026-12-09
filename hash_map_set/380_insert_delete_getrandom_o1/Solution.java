/*
380. Insert Delete GetRandom O(1)
https://leetcode.com/problems/insert-delete-getrandom-o1/

Implement a set supporting insertion, removal, and uniformly random selection
in average O(1) time. Insert and remove report whether the set changed.
getRandom is called only when the set is nonempty.
*/

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

class RandomizedSet {
    Random random;
    List<Integer> values;
    Map<Integer, Integer> valToIndex;

    public RandomizedSet() {
        values = new ArrayList<>();
        valToIndex = new HashMap<>();
        random = new Random();
    }

    public boolean insert(int val) {
        if (valToIndex.containsKey(val)) return false;

        values.add(val);
        valToIndex.put(val, values.size() - 1);

        return true;
    }

    public boolean remove(int val) {
        boolean contains = valToIndex.containsKey(val);
        if (!contains) return false;

        // O(1) removal from the list: replace with the last value first.
        int index = valToIndex.get(val);
        int lastIndex = values.size() - 1;
        int lastValue = values.get(lastIndex);
        values.set(index, lastValue);
        values.remove(lastIndex);

        valToIndex.remove(val);
        if (index != lastIndex) valToIndex.put(lastValue, index); // update index of switched item

        return true;
    }

    public int getRandom() {
        int rand = random.nextInt(0, values.size());
        return values.get(rand);
    }
}

/**
 * Your RandomizedSet object will be instantiated and called as such:
 * RandomizedSet obj = new RandomizedSet();
 * boolean param_1 = obj.insert(val);
 * boolean param_2 = obj.remove(val);
 * int param_3 = obj.getRandom();
 */
