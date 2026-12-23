package de.kleinert.persistentVec;

import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public class PersistentVector<T> extends AbstractList<T> {
    public static final int segmentSize = 32;
    private final int cnt;
    public final int shift;
    public final Object[][] segments;

    public PersistentVector(int cnt, int shift, Object[][] segments, List<T> alternativeList) {
        if (alternativeList == null) {
            this.cnt = cnt;
            this.shift = shift;
            this.segments = segments;
        } else if (alternativeList instanceof PersistentVector<?>) {
            var pv = (PersistentVector<?>) alternativeList;
            this.cnt = pv.cnt;
            this.shift = pv.shift;
            this.segments = pv.segments;
        } else {
            this.cnt = alternativeList.size();
            this.shift = 0;
            boolean needOneMore = this.cnt % segmentSize == 0;

            this.segments = new Object[
                    needOneMore ? (this.cnt / segmentSize) : (this.cnt / segmentSize + 1)
                    ][];

            int cursor = -1;
            int segI = -1;

            for (T e : alternativeList) {
                cursor = (cursor + 1) % segmentSize;
                if (cursor == 0) {
                    segI++;
                    this.segments[segI] = new Object[segmentSize];
                }

                this.segments[segI][cursor] = e;
            }
        }
    }

    @SafeVarargs
    public static <T> PersistentVector<T> of(T... xs) {
        return new PersistentVector<>(-1, -1, null, Arrays.asList(xs));
    }

    public static <T> PersistentVector<T> create(Collection<T> xs) {
        return new PersistentVector<>(-1, -1, null, xs instanceof List<?> ? ((List<T>) xs) : new ArrayList<>(xs));
    }

    public String innerToString() {
        return new StringJoiner(", ", PersistentVector.class.getSimpleName() + "[", "]")
                .add("\ncnt=" + cnt)
                .add("\nshift=" + shift)
                .add("\nsegments=" + Arrays.deepToString(segments))
                .add("\nsegmentSizes=" + Arrays.stream(segments).map(a -> a.length).collect(Collectors.toList()))
                //.add("\ntoString=" + toString() + '\n')
                .toString();
    }

    @Override
    public int size() {
        return cnt;
    }

    private int findSegment(int i) {
        if (i < segmentSize - shift)
            return 0;

        i -= shift;
        return i / segmentSize;
    }

    public T get(int i) {
        if (i < 0 || i >= size())
            throw new IndexOutOfBoundsException(i + " is out of bounds (size is " + size() + ")");
        var si = this.findSegment(i);
        return (T) segments[si][inSegmentIndex(si, i)];
    }

    private int inSegmentIndex(int segIndex, int totalIndex) {
        final var innerIndex = totalIndex % segmentSize;
        if (segIndex == 0)
            return (innerIndex % (segmentSize - shift)) + shift;
        return innerIndex % segmentSize;
    }

    @Override
    public @NotNull PersistentVector<T> subList(int startInclusive, int endExclusive) {
        // TODO: Fix and optimize
//        if (startInclusive == 0 && endExclusive == size())
//            return this;
//
//        var newLength = endExclusive - startInclusive - 1;
//        var newShift = (startInclusive + shift) % segmentSize;
//
//        if (newShift != 0) {
//            return new PersistentVector<>(newLength, newShift, segments, null);
//        }
//
//        var startSegment = findSegment(startInclusive);
//        var endSegment = findSegment(endExclusive);
//        Object[][] newSegments = Arrays.copyOfRange(segments, startSegment, endSegment + 1);
//
//        return new PersistentVector<>(newLength, newShift, newSegments, null);
        return PersistentVector.create(super.subList(startInclusive, endExclusive));
    }

    public @NotNull PersistentVector<T> replaced(int i, T e) {
        var segI = findSegment(i);
        var innerIndex = inSegmentIndex(segI, i);

        if (Objects.equals(segments[segI][innerIndex], e)) {
            return this;
        }

        Object[][] newSegments = Arrays.copyOf(segments, segments.length);
        var segment = Arrays.copyOf(newSegments[segI], segmentSize);
        segment[innerIndex] = e;
        newSegments[segI] = segment;

        return new PersistentVector<>(size(), shift, newSegments, null);
    }

    private int endOffset() {
        return (segmentSize - ((size() - shift) % segmentSize)) % segmentSize;
    }

    public PersistentVector<T> append(T e) {
        var endOffset = endOffset();
        var needNewSegment = endOffset == 0 || segments.length == 0;

        var newSegments = Arrays.copyOf(segments, needNewSegment ? segments.length + 1 : segments.length);
        Object[] seg;

        if (needNewSegment) {// No space in final segment, need new one
            seg = new Object[segmentSize];
            seg[0] = e;
        } else { // There is space in the last segment.
            seg = Arrays.copyOf(segments[segments.length - 1], segmentSize);
            seg[segmentSize - endOffset] = e;
        }

        newSegments[newSegments.length - 1] = seg;

        return new PersistentVector<>(cnt + 1, shift, newSegments, null);
    }

    public PersistentVector<T> prepend(T e) {
        var needNewSegment = shift == 0;

        var newSegments = new Object[needNewSegment ? segments.length + 1 : segments.length][];
        System.arraycopy(segments, 0, newSegments, needNewSegment ? 1 : 0, segments.length);
        Object[] seg;
        int newShift;

        if (needNewSegment) {// No space in final segment, need new one
            seg = new Object[segmentSize];
            seg[segmentSize - 1] = e;
            newShift = segmentSize - 1;
        } else { // There is space in the last segment.
            seg = Arrays.copyOf(segments[0], segmentSize);
            seg[shift - 1] = e;
            newShift = shift - 1;
        }

        newSegments[0] = seg;

        return new PersistentVector<>(cnt + 1, newShift, newSegments, null);
    }

    public PersistentVector<T> insert(int index, T e) {
        if (index < 0 || index > size())
            throw new IndexOutOfBoundsException("size=" + size() + "; index=" + index);

        if (index == 0) return prepend(e);
        if (index == size()) return append(e);

        PersistentVector<T> result = this.subList(0, index);
        result = result.append(e);
        result = result.appendAll(this.subList(index, size()));
        return result;
    }

    public PersistentVector<T> appendAll(Collection<T> xs) {
        // TODO: Optimize
        var res = this;
        for (T x : xs) {
            res = res.append(x);
        }
        return res;
    }

    public PersistentVector<T> prependAll(Collection<T> xs) {
        // TODO: Optimize
        if (xs instanceof List<?>) {
            var res = this;
            var backwardsIterator = ((List<T>) xs).listIterator(xs.size());
            while (backwardsIterator.hasPrevious()) {
                var e = backwardsIterator.previous();
                res = res.prepend(e);
            }
            return res;
        } else {
            return PersistentVector.create(xs).appendAll(xs);
        }
    }

    public PersistentVector<T> insertAll(int index, Collection<T> xs) {
        if (index < 0 || index > size())
            throw new IndexOutOfBoundsException("size=" + size() + "; index=" + index);

        if (index == 0) return prependAll(xs);
        if (index == size()) return appendAll(xs);

        PersistentVector<T> result = subList(0, index);
        result = result.appendAll(xs);
        result = result.appendAll(subList(index, size()));
        return result;
    }

    @Override
    public boolean addAll(@NotNull Collection<? extends T> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(@NotNull Collection<?> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public final boolean equals(Object o) {
        return super.equals(o);
    }

    @Override
    public @NotNull Iterator<T> iterator() {
//        super.iterator();
//        return new Iterator<>() {
//            int cursor = shift;
//            int seg = 0;
//            int counter = 0;
//
//            @Override
//            public boolean hasNext() {
//                return counter < size();
//            }
//
//            @Override
//            public T next() {
//                if (!hasNext())
//                    throw new NoSuchElementException();
//                Object[] segment = segments[seg];
//                T e = (T) segment[cursor];
//                cursor++;
//                if (cursor >= segmentSize) {
//                    seg++;
//                    cursor = 0;
//                }
//                counter++;
//                return e;
//            }
//        };
        return new ListItr(this, 0);
    }

    public @NotNull ListIterator<T> listIterator() {
        return this.listIterator(0);
    }

    public @NotNull ListIterator<T> listIterator(int index) {
        return new ListItr(this, index);
    }


    private class ListItr implements ListIterator<T> {
        int cursor = shift;
        int seg = 0;
        int counter = 0;

        ListItr(PersistentVector<T> v, int index) {
            this.counter = index;
            seg = findSegment(index);
            cursor = inSegmentIndex(seg, index);
        }

        @Override
        public boolean hasNext() {
            return counter < size();
        }

        @Override
        public T next() {
            if (!hasNext())
                throw new NoSuchElementException();
            Object[] segment = segments[seg];
            T e = (T) segment[cursor];
            cursor++;
            if (cursor >= segmentSize) {
                seg++;
                cursor = 0;
            }
            counter++;
            return e;
        }

        public boolean hasPrevious() {
            return this.cursor != 0;
        }

        public T previous() {
            if (counter == 0 || counter > size())
                PersistentVector.this.get(counter); // Throws exception

            T value;
            if (cursor == 0) {
                value = (T) segments[seg - 1][segmentSize - 1];
                seg--;
                cursor = segmentSize - 1;
            } else {
                value = (T) segments[seg][cursor - 1];
                cursor--;
            }
            counter--;
            return value;
        }

        public int nextIndex() {
            return this.counter;
        }

        public int previousIndex() {
            return this.counter - 1;
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void set(T t) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void add(T t) {
            throw new UnsupportedOperationException();
        }
    }
}
