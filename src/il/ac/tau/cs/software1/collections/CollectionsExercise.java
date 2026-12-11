package il.ac.tau.cs.software1.collections;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.Collections;

public class CollectionsExercise {

	/*
	 * @pre: mapsList != null && mapsList.size() > 0
	 * @post: the given list and the maps in it are not changed
	 */
	public static Map<Character, Integer> processDicts(
        List<Map<Character, Set<String>>> mapsList) {

    Map<Character, Map<String, Integer>> counts = new HashMap<>();

    for (Map<Character, Set<String>> map : mapsList) {
        for (Map.Entry<Character, Set<String>> entry : map.entrySet()) {
            counts.putIfAbsent(entry.getKey(), new HashMap<>());
            for (String str : entry.getValue()) {
                Map<String, Integer> strCount = counts.get(entry.getKey());
                strCount.put(str, strCount.getOrDefault(str, 0) + 1);
            }
        }
    }

    Map<Character, Integer> result = new HashMap<>();
    for (Character key : counts.keySet()) {
        int maxCount = 0;
        for (int count : counts.get(key).values()) {
            if (count > maxCount) {
                maxCount = count;
            }
        }
        result.put(key, maxCount);
    }

    return result;
	}

	private static class WeirdComp implements Comparator<Integer> {
		private int p;

		public WeirdComp(int p) {
			this.p = p;
		}

		@Override
		public int compare(Integer a, Integer b) {
			return Double.compare(Math.cos(a % p), Math.cos(b % p));
		}
	}

	/*
	 * @pre: p is a prime number
	 * @pre: the numbers in lst are not negative
	 * @post: lst is not changed
	 */
	public static List<Integer> weirdSort(List<Integer> lst, int p) { // Question 15
		List<Integer> sortedList = new ArrayList<>(lst);
		Collections.sort(sortedList, new WeirdComp(p));
		return sortedList;
	}

			
}
