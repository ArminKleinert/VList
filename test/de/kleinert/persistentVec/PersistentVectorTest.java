package de.kleinert.persistentVec;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

class PersistentVectorTest {
    @Test
    void subList() {
        // TODO
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Test
    void of() {
        // Size is predecessor of a power of 2 (offset == 0)
        var vl3 = PersistentVector.of(1, 2, 3);
        Assertions.assertEquals(3, vl3.size());
        Assertions.assertEquals(List.of(1, 2, 3), vl3);

        // Size is not predecessor of a power of 2 (offset != 0)
        var vl2 = PersistentVector.of(1, 2);
        Assertions.assertEquals(2, vl2.size());
        Assertions.assertEquals(List.of(1, 2), vl2);

        // Empty (obviously)
        var vlEmpty = PersistentVector.of();
        Assertions.assertEquals(0, vlEmpty.size());
        Assertions.assertEquals(List.of(), vlEmpty);
    }

    @Test
    void size() {
        Assertions.assertEquals(0, PersistentVector.of().size());
        Assertions.assertEquals(0, PersistentVector.create(List.of()).size());

        Assertions.assertEquals(2, PersistentVector.of(1, 2).size());
        Assertions.assertEquals(2, PersistentVector.create(List.of(1, 2)).size());

        Assertions.assertEquals(3, PersistentVector.of(1, 2, 3).size());
        Assertions.assertEquals(3, PersistentVector.create(List.of(1, 2, 3)).size());

    }

    @Test
    void sizeAfterPrepend() {
        var vl = PersistentVector.of(1, 2, 3);
        Assertions.assertEquals(4, vl.prepend(4).size());
        Assertions.assertEquals(3, vl.size());
        Assertions.assertEquals(5, vl.prependAll(List.of(4, 5)).size());
        Assertions.assertEquals(3, vl.size());
    }

    @Test
    void sizeAfterAppend() {
        var vl = PersistentVector.of(1, 2, 3);
        Assertions.assertEquals(4, vl.append(4).size());
        Assertions.assertEquals(3, vl.size());
        Assertions.assertEquals(5, vl.appendAll(List.of(4, 5)).size());
        Assertions.assertEquals(3, vl.size());
    }

    @Test
    void get() {
        // Size is predecessor of a power of 2 (offset == 0)
        var list15 = List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14);
        var vlist15 = PersistentVector.create(list15);

        // Forwards get(...) check
        for (int i = 0; i < list15.size(); i++) {
            Assertions.assertEquals(list15.get(i), vlist15.get(i));
        }

        // Backwards get(...) check
        for (int i = list15.size() - 1; i >= 0; i--) {
            Assertions.assertEquals(list15.get(i), vlist15.get(i));
        }

        // Size is not predecessor of a power of 2 (offset != 0)

        var list12 = List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11);
        var vlist12 = PersistentVector.create(list12);

        // Forwards get(...) check
        for (int i = 0; i < list12.size(); i++) {
            Assertions.assertEquals(list12.get(i), vlist12.get(i));
        }

        // Backwards get(...) check
        for (int i = list12.size() - 1; i >= 0; i--) {
            Assertions.assertEquals(list12.get(i), vlist12.get(i));
        }
    }

    @Test
    void getOutOfBounds() {
        // Size is predecessor of a power of 2 (offset == 0)
        var vlist15 = PersistentVector.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14);
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> vlist15.get(-1));
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> vlist15.get(vlist15.size()));
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> PersistentVector.of().get(0));

        // Size is not predecessor of a power of 2 (offset != 0)
        var vlist12 = PersistentVector.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11);
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> vlist12.get(-1));
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> vlist12.get(vlist12.size()));
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> PersistentVector.of().get(0));
    }

    @Test
    void equalityToVList() {
        Assertions.assertEquals(PersistentVector.of(), PersistentVector.of());
        Assertions.assertEquals(PersistentVector.of(1), PersistentVector.of(1));
        Assertions.assertEquals(PersistentVector.of(1, 2), PersistentVector.of(1, 2));

        Assertions.assertNotEquals(PersistentVector.of(1), PersistentVector.of());
        Assertions.assertNotEquals(PersistentVector.of(), PersistentVector.of(1));
    }

    @Test
    void equalityToOtherLists() {
        Assertions.assertEquals(List.of(), PersistentVector.of());
        Assertions.assertEquals(List.of(1), PersistentVector.of(1));
        Assertions.assertEquals(List.of(1, 2), PersistentVector.of(1, 2));

        Assertions.assertNotEquals(List.of(1), PersistentVector.of());
        Assertions.assertNotEquals(List.of(), PersistentVector.of(1));
    }

    @Test
    void prepend() {
        Assertions.assertEquals(
                List.of(1), PersistentVector.of().prepend(1));
        Assertions.assertEquals(
                List.of(1, 4), PersistentVector.of(4).prepend(1));
        Assertions.assertEquals(
                List.of(1, 2, 3, 4, 5), PersistentVector.of(3, 4, 5).prepend(2).prepend(1));

        // General test; Order of insertion
        Assertions.assertEquals(List.of(1, 2, 3), PersistentVector.of().prepend(3).prepend(2).prepend(1));

        // Test immutability
        var vlist = PersistentVector.of().prepend(3).prepend(2);
        Assertions.assertEquals(List.of(2, 3), vlist);
        vlist.prepend(1);
        Assertions.assertEquals(List.of(2, 3), vlist);

        var ints = IntStream.range(0, PersistentVector.segmentSize).boxed().toArray();
        var pv = PersistentVector.create(Arrays.asList(ints));
        var refList = new ArrayList<>(Arrays.asList(ints));

        Assertions.assertEquals(refList, pv);

        refList.add(0,32);
        Assertions.assertEquals(refList, pv.prepend(32));
        Assertions.assertEquals(pv.prepend(32), refList);
        Assertions.assertEquals(new LinkedList<>(refList), pv.prepend(32));
        Assertions.assertEquals(pv.prepend(32), new LinkedList<>(refList));
    }

    @Test
    void prependAll() {
        Assertions.assertEquals(
                List.of(1, 2, 3), PersistentVector.of().prependAll(List.of(1, 2, 3)));
        Assertions.assertEquals(
                List.of(3, 4, 5), PersistentVector.of(4, 5).prependAll(List.of(3)));
        Assertions.assertEquals(
                List.of(3, 4, 5), PersistentVector.of(5).prependAll(List.of(3, 4)));
        Assertions.assertEquals(
                List.of(1, 2, 3, 4, 5), PersistentVector.of(3, 4, 5).prependAll(List.of(1, 2)));
        Assertions.assertEquals(
                List.of(3, 4, 5), PersistentVector.of(3, 4, 5).prependAll(List.of()));
    }

    @Test
    void append() {
        Assertions.assertEquals(
                List.of(1), PersistentVector.of().append(1));
        Assertions.assertEquals(
                List.of(1, 4), PersistentVector.of(1).append(4));
        Assertions.assertEquals(
                List.of(1, 2, 3, 4, 5), PersistentVector.of(1, 2, 3).append(4).append(5));

        var ints = IntStream.range(0, PersistentVector.segmentSize).boxed().toArray();
        var pv = PersistentVector.create(Arrays.asList(ints));
        var refList = new LinkedList<>(Arrays.asList(ints));
        refList.add(32);
        Assertions.assertEquals(refList, pv.append(32));
    }

    @Test
    void appendAll() {
        Assertions.assertEquals(
                List.of(1, 2, 3), PersistentVector.of(1, 2, 3).appendAll(List.of()));
        Assertions.assertEquals(
                List.of(1, 2, 3, 4, 5), PersistentVector.of(1, 2, 3).appendAll(List.of(4, 5)));
    }

    @Test
    void insert() {
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> PersistentVector.of().insert(-1, ""));
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> PersistentVector.of().insert(1, ""));

        Assertions.assertEquals(List.of(1), PersistentVector.of().insert(0, 1));

        Assertions.assertEquals(List.of(4, 1), PersistentVector.of(1).insert(0, 4));
        Assertions.assertEquals(List.of(1, 4), PersistentVector.of(1).insert(1, 4));

        Assertions.assertEquals(
                List.of(1, 2, 3, 5, 4), PersistentVector.of(1, 2, 3).insert(3, 4).insert(3, 5));
        Assertions.assertEquals(
                List.of(1, 2, 3, 4, 5), PersistentVector.of(1, 2, 3).insert(3, 4).insert(4, 5));

        var ints = IntStream.range(0, PersistentVector.segmentSize).boxed().toArray();
        var pv = PersistentVector.create(Arrays.asList(ints));
        var refList = new LinkedList<>(Arrays.asList(ints));
        refList.addFirst(32);
        Assertions.assertEquals(refList, pv.insert(0, 32));

        refList = new LinkedList<>(Arrays.asList(ints));
        refList.addLast(32);
        Assertions.assertEquals(refList, pv.insert(PersistentVector.segmentSize, 32));

        refList = new LinkedList<>(Arrays.asList(ints));
        refList.add(16, 32);
        Assertions.assertEquals(refList, pv.insert(16, 32));
    }

    @Test
    void insertAll() {
//        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> PersistentVector.of().insertAll(-1, Arrays.asList("", "")));
//        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> PersistentVector.of().insert(1, Arrays.asList("", "")));
//
//        Assertions.assertEquals(List.of(1), PersistentVector.of().insert(0, 1));
//
//        Assertions.assertEquals(List.of(4, 1), PersistentVector.of(1).insert(0, 4));
//        Assertions.assertEquals(List.of(1, 4), PersistentVector.of(1).insert(1, 4));
//
//        Assertions.assertEquals(
//                List.of(1, 2, 3, 5, 4), PersistentVector.of(1, 2, 3).insert(3, 4).insert(3, 5));
//        Assertions.assertEquals(
//                List.of(1, 2, 3, 4, 5), PersistentVector.of(1, 2, 3).insert(3, 4).insert(4, 5));
//
//        var ints = IntStream.range(0, PersistentVector.segmentSize).boxed().toArray();
//        var pv = PersistentVector.create(Arrays.asList(ints));
//        var refList = new LinkedList<>(Arrays.asList(ints));
//        refList.addFirst(32);
//        Assertions.assertEquals(refList, pv.insert(0, 32));
//
//        refList = new LinkedList<>(Arrays.asList(ints));
//        refList.addLast(32);
//        Assertions.assertEquals(refList, pv.insert(PersistentVector.segmentSize, 32));
//
//        refList = new LinkedList<>(Arrays.asList(ints));
//        refList.add(16, 32);
//        Assertions.assertEquals(refList, pv.insert(16, 32));
    }

    @Test
    void stream() {
        // General test; Order of insertion
        Assertions.assertEquals(
                List.of(1, 3, 2),
                PersistentVector.of(1, 3, 3, 3, 3, 3, 2, 2, 4).stream()
                        .distinct()
                        .limit(3)
                        .collect(Collectors.toList()));
    }

    @Test
    void toArrayEmpty() {
        Assertions.assertArrayEquals(new Object[]{}, PersistentVector.of().toArray());
        Assertions.assertArrayEquals(new Integer[]{}, PersistentVector.<Integer>of().toArray(new Integer[0]));
    }

    @Test
    void toArrayOffset0() {
        var arr = new Integer[]{1, 2, 3};
        Assertions.assertArrayEquals(arr, PersistentVector.of(arr).toArray());
        Assertions.assertArrayEquals(arr, PersistentVector.of(arr).toArray(new Integer[0]));
    }

    @Test
    void toArrayOffset1() {
        var arr = new Integer[]{1, 2};
        Assertions.assertArrayEquals(arr, PersistentVector.of(arr).toArray());
        Assertions.assertArrayEquals(arr, PersistentVector.of(arr).toArray(new Integer[0]));
    }

    @Test
    void toArrayBig() {
        var arr = new Integer[4096];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = arr.length - i;
        }
        Assertions.assertArrayEquals(arr, PersistentVector.of(arr).toArray());
        Assertions.assertArrayEquals(arr, PersistentVector.of(arr).toArray(new Integer[0]));
    }

    @Test
    void containsAll() {
        Assertions.assertTrue(PersistentVector.of().containsAll(List.of()));
        Assertions.assertTrue(PersistentVector.of(1, 2, 3).containsAll(List.<Integer>of()));
        Assertions.assertTrue(PersistentVector.of(1, 2, 3).containsAll(List.of(1, 3)));
        Assertions.assertTrue(PersistentVector.of(1, 2, 3).containsAll(List.of(1, 2, 3)));

        Assertions.assertFalse(PersistentVector.of().containsAll(List.of(1, 2)));// Empty list contains nothing
        Assertions.assertFalse(PersistentVector.of(1, 2, 3).containsAll(List.of(4, 5))); // No common subset
        Assertions.assertFalse(PersistentVector.of(1, 2, 3).containsAll(List.of(1, 2, 3, 4))); // Common subset, but not full subset
    }

    @Test
    void isEmpty() {
        Assertions.assertTrue(PersistentVector.of().isEmpty());
        Assertions.assertTrue(PersistentVector.create(List.of()).isEmpty());

        Assertions.assertFalse(PersistentVector.of(1, 2, 3).isEmpty());
        Assertions.assertFalse(PersistentVector.create(List.of(1, 2, 3)).isEmpty());
    }

    @Test
    void contains() {
        Assertions.assertTrue(PersistentVector.of(1, 2, 3).contains(1));
        Assertions.assertTrue(PersistentVector.of(1, 2, 3).contains(3));
        Assertions.assertTrue(PersistentVector.of(1, 2, 3, 4).contains(1));
        Assertions.assertTrue(PersistentVector.of(1, 2, 3, 4).contains(3));

        Assertions.assertFalse(PersistentVector.of().contains(1));
        Assertions.assertFalse(PersistentVector.of(1, 2, 3).contains(4));
    }

    @Test
    void indexOf() {
        Assertions.assertEquals(0, PersistentVector.of(1, 2, 3).indexOf(1));
        Assertions.assertEquals(2, PersistentVector.of(1, 2, 3).indexOf(3));
        Assertions.assertEquals(0, PersistentVector.of(1, 2, 3, 4).indexOf(1));
        Assertions.assertEquals(2, PersistentVector.of(1, 2, 3, 4).indexOf(3));

        Assertions.assertEquals(0, PersistentVector.of(1, 2, 2, 1).indexOf(1));
        Assertions.assertEquals(1, PersistentVector.of(1, 2, 2, 1).indexOf(2));

        Assertions.assertEquals(-1, PersistentVector.of().indexOf(1));
        Assertions.assertEquals(-1, PersistentVector.of(1, 2, 3).indexOf(4));
    }

    @Test
    void lastIndexOf() {
        Assertions.assertEquals(0, PersistentVector.of(1, 2, 3).lastIndexOf(1));
        Assertions.assertEquals(2, PersistentVector.of(1, 2, 3).lastIndexOf(3));
        Assertions.assertEquals(0, PersistentVector.of(1, 2, 3, 4).lastIndexOf(1));
        Assertions.assertEquals(2, PersistentVector.of(1, 2, 3, 4).lastIndexOf(3));

        Assertions.assertEquals(3, PersistentVector.of(1, 2, 2, 1).lastIndexOf(1));
        Assertions.assertEquals(2, PersistentVector.of(1, 2, 2, 1).lastIndexOf(2));

        Assertions.assertEquals(-1, PersistentVector.of().lastIndexOf(1));
        Assertions.assertEquals(-1, PersistentVector.of(1, 2, 3).lastIndexOf(4));
    }

    @Test
    void add() {
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.of(1, 2, 3).add(4));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.of(1, 2, 3).add(2, 4));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.create(List.of(1, 2, 3)).add(4));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.create(List.of(1, 2, 3)).add(2, 4));
    }

    @Test
    void addAll() {
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.of(1, 2, 3).addAll(List.of()));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.of(1, 2, 3).addAll(List.of(4, 5, 6)));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.of(1, 2, 3).addAll(PersistentVector.of()));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.of(1, 2, 3).addAll(PersistentVector.of(4, 5, 6)));

        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.create(List.of(1, 2, 3)).addAll(List.of()));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.create(List.of(1, 2, 3)).addAll(List.of(4, 5, 6)));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.create(List.of(1, 2, 3)).addAll(PersistentVector.of()));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.create(List.of(1, 2, 3)).addAll(PersistentVector.of(4, 5, 6)));
    }

    @Test
    void removeAll() {
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.of(1, 2, 3).removeAll(List.<Integer>of()));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.of(1, 2, 3).removeAll(List.of(1, 2, 3)));
    }

    @Test
    void retainAll() {
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.of(1, 2, 3).retainAll(List.<Integer>of()));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.of(1, 2, 3).retainAll(List.of(4)));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.of(1, 2, 3).retainAll(List.of(3)));
    }

    @Test
    void clear() {
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.of().clear());
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.of(1, 2, 3).clear());
    }

    @Test
    void set() {
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.of(1, 2, 3).set(0, 2));
    }

    @Test
    void remove() {
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.of(1, 2, 3).remove(2));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector.of(1, 2, 3).remove((Integer) 2));
    }
}