package de.kleinert.persistentVec;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

class PersistentVector1Test {
    @Test
    void subList() {
        // TODO
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Test
    void of() {
        // Size is predecessor of a power of 2 (offset == 0)
        var vl3 = PersistentVector1.of(1, 2, 3);
        Assertions.assertEquals(3, vl3.size());
        Assertions.assertEquals(List.of(1, 2, 3), vl3);

        // Size is not predecessor of a power of 2 (offset != 0)
        var vl2 = PersistentVector1.of(1, 2);
        Assertions.assertEquals(2, vl2.size());
        Assertions.assertEquals(List.of(1, 2), vl2);

        // Empty (obviously)
        var vlEmpty = PersistentVector1.of();
        Assertions.assertEquals(0, vlEmpty.size());
        Assertions.assertEquals(List.of(), vlEmpty);
    }

    @Test
    void size() {
        Assertions.assertEquals(0, PersistentVector1.of().size());
        Assertions.assertEquals(0, PersistentVector1.create(List.of()).size());

        Assertions.assertEquals(2, PersistentVector1.of(1, 2).size());
        Assertions.assertEquals(2, PersistentVector1.create(List.of(1, 2)).size());

        Assertions.assertEquals(3, PersistentVector1.of(1, 2, 3).size());
        Assertions.assertEquals(3, PersistentVector1.create(List.of(1, 2, 3)).size());

    }

    @Test
    void sizeAfterPrepend() {
        var vl = PersistentVector1.of(1, 2, 3);
        Assertions.assertEquals(4, vl.addLeft(4).size());
        Assertions.assertEquals(3, vl.size());
        Assertions.assertEquals(5, vl.addAllLeft(List.of(4, 5)).size());
        Assertions.assertEquals(3, vl.size());
    }

    @Test
    void sizeAfterAppend() {
        var vl = PersistentVector1.of(1, 2, 3);
        Assertions.assertEquals(4, vl.addRight(4).size());
        Assertions.assertEquals(3, vl.size());
        Assertions.assertEquals(5, vl.addAllRight(List.of(4, 5)).size());
        Assertions.assertEquals(3, vl.size());
    }

    @Test
    void get() {
        // Size is predecessor of a power of 2 (offset == 0)
        var list15 = List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14);
        var vlist15 = PersistentVector1.create(list15);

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
        var vlist12 = PersistentVector1.create(list12);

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
        var vlist15 = PersistentVector1.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14);
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> vlist15.get(-1));
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> vlist15.get(vlist15.size()));
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> PersistentVector1.of().get(0));

        // Size is not predecessor of a power of 2 (offset != 0)
        var vlist12 = PersistentVector1.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11);
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> vlist12.get(-1));
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> vlist12.get(vlist12.size()));
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> PersistentVector1.of().get(0));
    }

    @Test
    void equalityToVList() {
        Assertions.assertEquals(PersistentVector1.of(), PersistentVector1.of());
        Assertions.assertEquals(PersistentVector1.of(1), PersistentVector1.of(1));
        Assertions.assertEquals(PersistentVector1.of(1, 2), PersistentVector1.of(1, 2));

        Assertions.assertNotEquals(PersistentVector1.of(1), PersistentVector1.of());
        Assertions.assertNotEquals(PersistentVector1.of(), PersistentVector1.of(1));
    }

    @Test
    void equalityToOtherLists() {
        Assertions.assertEquals(List.of(), PersistentVector1.of());
        Assertions.assertEquals(List.of(1), PersistentVector1.of(1));
        Assertions.assertEquals(List.of(1, 2), PersistentVector1.of(1, 2));

        Assertions.assertNotEquals(List.of(1), PersistentVector1.of());
        Assertions.assertNotEquals(List.of(), PersistentVector1.of(1));
    }

    @Test
    void addLeft() {
        Assertions.assertEquals(
                List.of(1), PersistentVector1.of().addLeft(1));
        Assertions.assertEquals(
                List.of(1, 4), PersistentVector1.of(4).addLeft(1));
        Assertions.assertEquals(
                List.of(1, 2, 3, 4, 5), PersistentVector1.of(3, 4, 5).addLeft(2).addLeft(1));

        // General test; Order of insertion
        Assertions.assertEquals(List.of(1, 2, 3), PersistentVector1.of().addLeft(3).addLeft(2).addLeft(1));

        // Test immutability
        var vlist = PersistentVector1.of().addLeft(3).addLeft(2);
        Assertions.assertEquals(List.of(2, 3), vlist);
        vlist.addLeft(1);
        Assertions.assertEquals(List.of(2, 3), vlist);
    }

    @Test
    void addAllLeft() {
        Assertions.assertEquals(
                List.of(1, 2, 3), PersistentVector1.of().addAllLeft(List.of(1, 2, 3)));
        Assertions.assertEquals(
                List.of(3, 4, 5), PersistentVector1.of(4, 5).addAllLeft(List.of(3)));
        Assertions.assertEquals(
                List.of(3, 4, 5), PersistentVector1.of(5).addAllLeft(List.of(3, 4)));
        Assertions.assertEquals(
                List.of(1, 2, 3, 4, 5), PersistentVector1.of(3, 4, 5).addAllLeft(List.of(1, 2)));
        Assertions.assertEquals(
                List.of(3, 4, 5), PersistentVector1.of(3, 4, 5).addAllLeft(List.of()));
    }

    @Test
    void append() {
        Assertions.assertEquals(
                List.of(1), PersistentVector1.of().addRight(1));
        Assertions.assertEquals(
                List.of(1, 4), PersistentVector1.of(1).addRight(4));
        Assertions.assertEquals(
                List.of(1, 2, 3, 4, 5), PersistentVector1.of(1, 2, 3).addRight(4).addRight(5));

        var ints = IntStream.range(0, PersistentVector1.segmentSize).boxed().toArray();
        var refList = new ArrayList<>(Arrays.asList(ints));
        refList.add(32);
        Assertions.assertEquals(
                refList,
                PersistentVector1.create(Arrays.asList(ints)).addRight(32)
        );
    }

    @Test
    void appendAll() {
        Assertions.assertEquals(
                List.of(1, 2, 3), PersistentVector1.of(1, 2, 3).addAllRight(List.of()));
        Assertions.assertEquals(
                List.of(1, 2, 3, 4, 5), PersistentVector1.of(1, 2, 3).addAllRight(List.of(4, 5)));
    }

    @Test
    void stream() {
        // General test; Order of insertion
        Assertions.assertEquals(
                List.of(1, 2, 3),
                PersistentVector1.of(1, 3, 3, 3, 3, 3, 2, 2, 4).stream()
                        .sorted().distinct()
                        .limit(3)
                        .collect(Collectors.toList()));
    }

    @Test
    void toArrayEmpty() {
        Assertions.assertArrayEquals(new Object[]{}, PersistentVector1.of().toArray());
        Assertions.assertArrayEquals(new Integer[]{}, PersistentVector1.<Integer>of().toArray(new Integer[0]));
    }

    @Test
    void toArrayOffset0() {
        var arr = new Integer[]{1, 2, 3};
        Assertions.assertArrayEquals(arr, PersistentVector1.of(arr).toArray());
        Assertions.assertArrayEquals(arr, PersistentVector1.of(arr).toArray(new Integer[0]));
    }

    @Test
    void toArrayOffset1() {
        var arr = new Integer[]{1, 2};
        Assertions.assertArrayEquals(arr, PersistentVector1.of(arr).toArray());
        Assertions.assertArrayEquals(arr, PersistentVector1.of(arr).toArray(new Integer[0]));
    }

    @Test
    void toArrayBig() {
        var arr = new Integer[4096];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = arr.length - i;
        }
        Assertions.assertArrayEquals(arr, PersistentVector1.of(arr).toArray());
        Assertions.assertArrayEquals(arr, PersistentVector1.of(arr).toArray(new Integer[0]));
    }

    @Test
    void containsAll() {
        Assertions.assertTrue(PersistentVector1.of().containsAll(List.of()));
        Assertions.assertTrue(PersistentVector1.of(1, 2, 3).containsAll(List.<Integer>of()));
        Assertions.assertTrue(PersistentVector1.of(1, 2, 3).containsAll(List.of(1, 3)));
        Assertions.assertTrue(PersistentVector1.of(1, 2, 3).containsAll(List.of(1, 2, 3)));

        Assertions.assertFalse(PersistentVector1.of().containsAll(List.of(1, 2)));// Empty list contains nothing
        Assertions.assertFalse(PersistentVector1.of(1, 2, 3).containsAll(List.of(4, 5))); // No common subset
        Assertions.assertFalse(PersistentVector1.of(1, 2, 3).containsAll(List.of(1, 2, 3, 4))); // Common subset, but not full subset
    }

    @Test
    void isEmpty() {
        Assertions.assertTrue(PersistentVector1.of().isEmpty());
        Assertions.assertTrue(PersistentVector1.create(List.of()).isEmpty());

        Assertions.assertFalse(PersistentVector1.of(1, 2, 3).isEmpty());
        Assertions.assertFalse(PersistentVector1.create(List.of(1, 2, 3)).isEmpty());
    }

    @Test
    void contains() {
        Assertions.assertTrue(PersistentVector1.of(1, 2, 3).contains(1));
        Assertions.assertTrue(PersistentVector1.of(1, 2, 3).contains(3));
        Assertions.assertTrue(PersistentVector1.of(1, 2, 3, 4).contains(1));
        Assertions.assertTrue(PersistentVector1.of(1, 2, 3, 4).contains(3));

        Assertions.assertFalse(PersistentVector1.of().contains(1));
        Assertions.assertFalse(PersistentVector1.of(1, 2, 3).contains(4));
    }

    @Test
    void indexOf() {
        Assertions.assertEquals(0, PersistentVector1.of(1, 2, 3).indexOf(1));
        Assertions.assertEquals(2, PersistentVector1.of(1, 2, 3).indexOf(3));
        Assertions.assertEquals(0, PersistentVector1.of(1, 2, 3, 4).indexOf(1));
        Assertions.assertEquals(2, PersistentVector1.of(1, 2, 3, 4).indexOf(3));

        Assertions.assertEquals(0, PersistentVector1.of(1, 2, 2, 1).indexOf(1));
        Assertions.assertEquals(1, PersistentVector1.of(1, 2, 2, 1).indexOf(2));

        Assertions.assertEquals(-1, PersistentVector1.of().indexOf(1));
        Assertions.assertEquals(-1, PersistentVector1.of(1, 2, 3).indexOf(4));
    }

    @Test
    void lastIndexOf() {
        Assertions.assertEquals(0, PersistentVector1.of(1, 2, 3).lastIndexOf(1));
        Assertions.assertEquals(2, PersistentVector1.of(1, 2, 3).lastIndexOf(3));
        Assertions.assertEquals(0, PersistentVector1.of(1, 2, 3, 4).lastIndexOf(1));
        Assertions.assertEquals(2, PersistentVector1.of(1, 2, 3, 4).lastIndexOf(3));

        Assertions.assertEquals(3, PersistentVector1.of(1, 2, 2, 1).lastIndexOf(1));
        Assertions.assertEquals(2, PersistentVector1.of(1, 2, 2, 1).lastIndexOf(2));

        Assertions.assertEquals(-1, PersistentVector1.of().lastIndexOf(1));
        Assertions.assertEquals(-1, PersistentVector1.of(1, 2, 3).lastIndexOf(4));
    }

    @Test
    void add() {
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.of(1, 2, 3).add(4));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.of(1, 2, 3).add(2, 4));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.create(List.of(1, 2, 3)).add(4));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.create(List.of(1, 2, 3)).add(2, 4));
    }

    @Test
    void addAll() {
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.of(1, 2, 3).addAll(List.of()));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.of(1, 2, 3).addAll(List.of(4, 5, 6)));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.of(1, 2, 3).addAll(PersistentVector1.of()));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.of(1, 2, 3).addAll(PersistentVector1.of(4, 5, 6)));

        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.create(List.of(1, 2, 3)).addAll(List.of()));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.create(List.of(1, 2, 3)).addAll(List.of(4, 5, 6)));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.create(List.of(1, 2, 3)).addAll(PersistentVector1.of()));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.create(List.of(1, 2, 3)).addAll(PersistentVector1.of(4, 5, 6)));
    }

    @Test
    void removeAll() {
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.of(1, 2, 3).removeAll(List.<Integer>of()));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.of(1, 2, 3).removeAll(List.of(1, 2, 3)));
    }

    @Test
    void retainAll() {
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.of(1, 2, 3).retainAll(List.<Integer>of()));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.of(1, 2, 3).retainAll(List.of(4)));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.of(1, 2, 3).retainAll(List.of(3)));
    }

    @Test
    void clear() {
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.of().clear());
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.of(1, 2, 3).clear());
    }

    @Test
    void set() {
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.of(1, 2, 3).set(0, 2));
    }

    @Test
    void remove() {
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.of(1, 2, 3).remove(2));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> PersistentVector1.of(1, 2, 3).remove((Integer) 2));
    }
}