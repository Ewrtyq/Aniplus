package anipulse.service;

import anipulse.model.Anime;

import java.util.ArrayList;
import java.util.List;

public class SortService {

    public static void mergeSortByYear(List<Anime> list, boolean ascending) {
        if (list == null || list.size() < 2) return;
        List<Anime> sorted = mergeSort(new ArrayList<>(list), ascending);
        list.clear();
        list.addAll(sorted);
    }

    private static List<Anime> mergeSort(List<Anime> arr, boolean asc) {
        if (arr.size() <= 1) return arr;

        int mid = arr.size() / 2;
        List<Anime> left = mergeSort(new ArrayList<>(arr.subList(0, mid)), asc);
        List<Anime> right = mergeSort(new ArrayList<>(arr.subList(mid, arr.size())), asc);

        return merge(left, right, asc);
    }

    private static List<Anime> merge(List<Anime> left, List<Anime> right, boolean asc) {
        List<Anime> result = new ArrayList<>();
        int i = 0, j = 0;

        while (i < left.size() && j < right.size()) {
            int ly = left.get(i).getReleaseYear();
            int ry = right.get(j).getReleaseYear();

            boolean takeLeft = asc ? (ly <= ry) : (ly >= ry);
            if (takeLeft) result.add(left.get(i++));
            else result.add(right.get(j++));
        }

        while (i < left.size()) result.add(left.get(i++));
        while (j < right.size()) result.add(right.get(j++));

        return result;
    }
}
