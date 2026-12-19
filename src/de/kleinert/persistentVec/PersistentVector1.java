package de.kleinert.persistentVec;

import org.jetbrains.annotations.NotNull;

import java.util.*;

public class PersistentVector1<T> extends AbstractList<T> {
    private static final int segmentSize = 32;
    private final int cnt;
    public final int shift;
    public final Object[][] segments;

    public PersistentVector1(int cnt, int shift, Object[][] segments, List<T> alternativeList) {
        if (alternativeList == null) {
            this.cnt = cnt;
            this.shift = shift;
            this.segments = segments;
        } else if (alternativeList instanceof PersistentVector1<?>) {
            var pv = (PersistentVector1<?>) alternativeList;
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

            var iter = alternativeList.iterator();
            while (iter.hasNext()) {
                cursor = (cursor + 1) % segmentSize;
                if (cursor == 0) {
                    segI++;
                    segments[segI] = new Object[segmentSize];
                }

                var e = iter.next();

                segments[segI][cursor] = e;
            }
        }
    }

    public String innerToString() {
        return new StringJoiner(", ", PersistentVector1.class.getSimpleName() + "[", "]")
                .add("\ncnt=" + cnt)
                .add("\nshift=" + shift)
                .add("\nsegments=" + Arrays.deepToString(segments))
                .add("\ntoString=" + toString() + '\n')
                .toString();
    }

    @Override
    public @NotNull Iterator<T> iterator() {
        super.iterator();
        return new Iterator<>() {
            int cursor = shift;
            int seg = 0;
            int counter = 0;

            @Override
            public boolean hasNext() {
                return counter < size();
            }

            @Override
            public T next() {
                if (!hasNext())
                    throw new NoSuchElementException();
                T e = (T) segments[seg][cursor];
                cursor++;
                if (cursor >= segmentSize) {
                    seg++;
                    cursor = 0;
                }
                counter++;
                return e;
            }
        };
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
    public @NotNull PersistentVector1<T> subList(int startInclusive, int endExclusive) {
        if (startInclusive == 0 && endExclusive == size())
            return this;

        var newLength = endExclusive - startInclusive - 1;
        var newShift = (startInclusive + shift) % segmentSize;

        if (newShift != 0) {
            return new PersistentVector1<>(newLength, newShift, segments, null);
        }

        var startSegment = findSegment(startInclusive);
        var endSegment = findSegment(endExclusive);
        Object[][] newSegments = Arrays.copyOfRange(segments, startSegment, endSegment + 1);

        return new PersistentVector1<>(newLength, newShift, newSegments, null);
    }

    public @NotNull PersistentVector1<T> with(int i, T e) {
        var segI = findSegment(i);
        var innerIndex = inSegmentIndex(segI, i);

        if (Objects.equals(segments[segI][innerIndex], e)) {
            return this;
        }

        Object[][] newSegments = Arrays.copyOf(segments, segments.length);
        var segment = Arrays.copyOf(newSegments[segI], segmentSize);
        segment[innerIndex] = e;
        newSegments[segI] = segment;

        return new PersistentVector1<>(size(), shift, newSegments, null);
    }
}
