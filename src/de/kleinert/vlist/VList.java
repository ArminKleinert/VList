package de.kleinert.vlist;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 *
 * @param <T>
 */
public class VList<T> implements List<T> {
    private final @Nullable Segment base;
    private final int offset;

    private VList(final @Nullable Segment seg, final int offset) {
        this(List.of(), seg, offset);
    }

    private VList(final T[] elements) {
        this(Arrays.asList(elements), null, 0);
    }

    private VList(final @NotNull List<T> inputList,
                  final @Nullable Segment segment,
                  int offset) {
        // inputList is empty => Just copy segment and offset
        if (inputList.isEmpty()) {
            this.base = segment;
            this.offset = offset;
            return;
        }

        // Simple copy constructor from inputList
        if (inputList instanceof VList<?> && segment == null && offset == 0) {
            this.base = ((VList<T>) inputList).base;
            this.offset = ((VList<T>) inputList).offset;
            return;
        }

        var inputIterator = inputList.listIterator(inputList.size());
        Segment seg;

        if (segment == null) { // No existing segment, only new input list
            var elems = new Object[]{inputIterator.previous()};
            seg = new Segment(null, elems);
            offset = 0;
        } else if (offset == 0) { // Previous segment is fully used, so need to create a new one later
            seg = segment;
        } else { // Previous segment is not full. Re-use with caution.
            assert (offset > 0);
            seg = new Segment(segment.next, Arrays.copyOf(segment.elements, segment.elements.length));
        }

        while (true) {
            while (inputIterator.hasPrevious() && offset > 0) {
                offset--;
                seg.elements[offset] = inputIterator.previous();
            }
            if (!inputIterator.hasPrevious())
                break;
            var elements = new Object[seg.elements.length * 2];
            offset = elements.length;
            seg = new Segment(seg, elements);
        }

        this.base = seg;
        this.offset = offset;
    }

    public static <T> @NotNull VList<T> empty() {
        return new VList<>(null, 0);
    }

    @Override
    public @NotNull Iterator<T> iterator() {
        return new Iterator<T>() {
            private int offset = VList.this.offset;
            private @Nullable Segment segment = VList.this.base;

            @Override
            public boolean hasNext() {
                return segment != null;
            }

            @Override
            public T next() {
                if (segment == null) throw new NoSuchElementException();
                var temp = segment.elements[offset];
                offset++;
                if (offset == segment.elements.length) {
                    offset = 0;
                    segment = segment.next;
                }
                //noinspection unchecked
                return (T) temp;
            }
        };
    }

    /**
     * <pre>
     *     size([])                          = 0
     *     size([segmentN, segmentN-1, ...]) = size(segmentN)*2 - 1 - offset
     * </pre>
     *
     */
    @Override
    public int size() {
        return base == null
                ? 0
                : base.elements.length * 2 - 1 - offset;
    }

    /**
     * <pre>
     *     cons([], e)              = [[e]]
     *     cons([fullSegment, ...]) = [[e], fullSegment, ...]
     *     cons([segmentN, ...])    = [[e & segmentN], ...]
     * </pre>
     */
    public @NotNull VList<T> cons(final T element) {
        if (offset > 0) {
            assert base != null;
            var newSegmentElements = Arrays.copyOf(base.elements, base.elements.length);
            newSegmentElements[offset - 1] = element;
            return new VList<>(new Segment(base.next, newSegmentElements), offset - 1);
        }

        var newSegmentElements = new Object[base == null ? 1 : base.elements.length << 1];
        var off = newSegmentElements.length - 1;
        newSegmentElements[off] = element;
        return new VList<>(new Segment(base, newSegmentElements), off);
    }

    public @NotNull VList<T> prepend(final T element) {
        return cons(element);
    }

    public @NotNull VList<T> prependAll(final @NotNull List<T> elements) {
        return listIntoSegments(elements, base, offset);
    }

    public @NotNull VList<T> append(final T element) {
        return appendAll(List.of(element));
    }

    public @NotNull VList<T> appendAll(final @NotNull List<T> elements) {
        return create(elements).prependAll(this);
    }

    /**
     * The list without the first element.
     * <pre>
     *     tail([])                     = []
     *     tail([[e]])                  = []
     *     tail([[e], segmentN-1, ...]) = [segmentN-1, ...]
     *     tail([[eN, eN-1, ...], ...]) = [[eN-1, ...], ...]
     * </pre>
     *
     * @return The list without the first element.
     */
    public @NotNull VList<T> tail() {
        if (base == null) return this;
        if (offset == base.elements.length) {
            if (base.next == null) return empty();
            else return new VList<>(base.next, 0);
        }
        return new VList<>(base, offset + 1);
    }

    @Override
    public T get(final int index) {
        if (index < 0 || index >= size())
            throw new IndexOutOfBoundsException("Index: " + index + "; Size: " + size());

        var i = index + offset;
        var segment = base;
        while (segment != null) {
            if (i < segment.elements.length) {
                //noinspection unchecked
                return (T) segment.elements[i];
            }
            i -= segment.elements.length;
            segment = segment.next;
        }

        throw new IllegalStateException("Impossible state: Index " + index + " out of bounds.");
    }

    private static <T> @NotNull VList<T> listIntoSegments(
            final @NotNull List<T> inputList,
            final @Nullable Segment segment,
            int offset) {
        return new VList<>(inputList, segment, offset);
    }

    public static <T> @NotNull VList<T> create(final @NotNull List<T> inputList) {
        if (inputList instanceof VList<?>) return (VList<T>) inputList;
        if (inputList.isEmpty()) return empty();
        return listIntoSegments(inputList, null, 0);
    }

    @SafeVarargs
    public static <T> @NotNull VList<T> of(T... elements) {
        if (elements.length == 0) return empty();
        return new VList<>(elements);
    }

    public @NotNull List<@NotNull List<T>> getSegments() {
        if (isEmpty()) {
            return List.of();
        }

        assert (base != null);
        var res = new ArrayList<List<T>>();

        //noinspection unchecked
        res.add((List<T>) Arrays.asList(base.elements).subList(offset, base.elements.length));

        var seg = base.next;
        while (seg != null) {
            //noinspection unchecked
            res.add((List<T>) Arrays.asList(seg.elements));
            seg = seg.next;
        }
        return Collections.unmodifiableList(res);
    }

    public @NotNull List<T> toList() {
        //noinspection unchecked
        return Arrays.asList((T[]) toArray());
    }

    // Other methods with simple implementations.

    @Override
    public boolean isEmpty() {
        return base == null;
    }

    @Override
    public boolean contains(Object o) {
        for (T t : this) {
            if (Objects.equals(t, o)) return true;
        }
        return false;
    }

    @Override
    public boolean containsAll(@NotNull Collection<?> collection) {
        for (Object o : collection) {
            if (!contains(o)) return false;
        }
        return true;
    }

    @Override
    public Object @NotNull [] toArray() {
        return toArray(new Object[0]);
    }

    @Override
    public <T1> T1 @NotNull [] toArray(T1 @NotNull [] t1s) {
        if (t1s.length < size()) t1s = Arrays.copyOf(t1s, size());
        int i = 0;
        if (base == null) return t1s;

        //noinspection SuspiciousSystemArraycopy
        System.arraycopy(base.elements, offset, t1s, 0, base.elements.length - offset);

        i += base.elements.length - offset;
        var segment = base.next;
        while (segment != null) {
            //noinspection SuspiciousSystemArraycopy
            System.arraycopy(segment.elements, 0, t1s, i, segment.elements.length);
            i += segment.elements.length;
            segment = segment.next;
        }
        return t1s;
    }

    @Override
    public int indexOf(Object o) {
        int i = 0;
        for (T t : this) {
            if (Objects.equals(t, o)) return i;
            i++;
        }
        return -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        int i = 0;
        int last = -1;
        for (T t : this) {
            if (Objects.equals(t, o) && last < i) last = i;
            i++;
        }
        return last;
    }

    @Override
    public @NotNull ListIterator<T> listIterator() {
        return listIterator(0);
    }

    @Override
    public @NotNull ListIterator<T> listIterator(final int i) {
        return new ListIterator<>() {
            final List<T> list = VList.this;
            int cursor = i;

            public boolean hasNext() {
                return this.cursor != list.size();
            }

            public T next() {
                try {
                    int i = this.cursor;
                    T next = this.list.get(i);
                    this.cursor = i + 1;
                    return next;
                } catch (IndexOutOfBoundsException var3) {
                    throw new NoSuchElementException();
                }
            }

            public void remove() {
                throw new UnsupportedOperationException();
            }

            public boolean hasPrevious() {
                return this.cursor != 0;
            }

            public T previous() {
                try {
                    int i = this.cursor - 1;
                    T previous = this.list.get(i);
                    this.cursor = i;
                    return previous;
                } catch (IndexOutOfBoundsException var3) {
                    throw new NoSuchElementException();
                }
            }

            public int nextIndex() {
                return this.cursor;
            }

            public int previousIndex() {
                return this.cursor - 1;
            }

            public void set(T e) {
                throw new UnsupportedOperationException();
            }

            public void add(T e) {
                throw new UnsupportedOperationException();
            }
        };
    }

    @Override
    public @NotNull List<T> subList(int i, int i1) {
        if (i < 0 || i1 > size() || i1 < i) throw new IllegalArgumentException();
        return VList.create(toList().subList(i, i1));
    }

    @Override
    public String toString() {
        var sj = new StringJoiner(", ", "[", "]");
        for (T t : this) {
            sj.add(String.valueOf(t));
        }
        return sj.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof List<?>)) return false;
        if (size() != ((List<?>) o).size()) return false;

        var thisIter = iterator();
        var otherIter = ((List<?>) o).iterator();
        while (thisIter.hasNext() && otherIter.hasNext())
            if (!Objects.equals(thisIter.next(), otherIter.next()))
                return false;
        return !(thisIter.hasNext() || otherIter.hasNext());
    }

    @Override
    public int hashCode() {
        int result = 0;
        for (T t : this) {
            result = 31 * result + Objects.hashCode(t);
        }
        return result;
    }

    @Override
    public boolean add(T t) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(Object o) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(@NotNull Collection<? extends T> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(int i, @NotNull Collection<? extends T> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(@NotNull Collection<?> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(@NotNull Collection<?> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public T set(int i, T t) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void add(int i, T t) {
        throw new UnsupportedOperationException();
    }

    @Override
    public T remove(int i) {
        throw new UnsupportedOperationException();
    }
}
