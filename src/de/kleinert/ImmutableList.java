package de.kleinert;

import org.jetbrains.annotations.NotNull;

import java.util.*;

public interface ImmutableList<T> extends List<T> {
    @Override
    default T get(int i) {
        int cursor = 0;
        for (T e : this) {
            if (cursor == i) return e;
        }
        throw new IndexOutOfBoundsException();
    }

    @Override
    default boolean isEmpty() {
        return !iterator().hasNext();
    }

    @Override
    default boolean contains(Object o) {
        for (T t : this) {
            if (Objects.equals(t, o)) return true;
        }
        return false;
    }

    @Override
    default @NotNull Iterator<T> iterator() {
        return listIterator();
    }

    @Override
    default boolean containsAll(@NotNull Collection<?> collection) {
        for (Object o : collection) {
            if (!contains(o)) return false;
        }
        return true;
    }

    @Override
    default Object @NotNull [] toArray() {
        return toArray(new Object[0]);
    }

    @Override
    default <T1> T1 @NotNull [] toArray(T1 @NotNull [] t1s) {
        if (t1s.length < size()) t1s = Arrays.copyOf(t1s, size());
        int i = 0;
        for (T t : this) {
            //noinspection unchecked
            t1s[i] = (T1) t;
            i++;
        }
        return t1s;
    }

    @Override
    default int indexOf(Object o) {
        int i = 0;
        for (T t : this) {
            if (Objects.equals(t, o)) return i;
            i++;
        }
        return -1;
    }

    @Override
    default int lastIndexOf(Object o) {
        int i = 0;
        int last = -1;
        for (T t : this) {
            if (Objects.equals(t, o) && last < i) last = i;
            i++;
        }
        return last;
    }

    @Override
    default @NotNull ListIterator<T> listIterator() {
        return listIterator(0);
    }

    @Override
    default @NotNull ListIterator<T> listIterator(int i) {
        return new ListIterator<>() {
            final List<T> list = ImmutableList.this;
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
    default @NotNull List<T> subList(int i, int i1) {
        return List.of();
    }

//    @Override
//    public String toString() {
//        var sj = new StringJoiner(", ", VList.class.getSimpleName() + "[", "]");
//        for (T t : this) {
//            sj.add(String.valueOf(t));
//        }
//        return sj.toString();
//    }
//
//    @Override
//    public boolean equals(Object o) {
//        if (!(o instanceof List<?>)) return false;
//        if (size() != ((List<?>) o).size()) return false;
//
//        var thisIter = iterator();
//        var otherIter = ((List<?>) o).iterator();
//        while (thisIter.hasNext() && otherIter.hasNext())
//            if (!Objects.equals(thisIter.next(), otherIter.next()))
//                return false;
//        return !(thisIter.hasNext() || otherIter.hasNext());
//    }
//
//    @Override
//    default int hashCode() {
//        int result = 0;
//        for (T t : this) {
//            result = 31 * result + Objects.hashCode(t);
//        }
//        return result;
//    }

    @Override
    default boolean add(T t) {
        throw new UnsupportedOperationException();
    }

    @Override
    default boolean remove(Object o) {
        throw new UnsupportedOperationException();
    }

    @Override
    default boolean addAll(@NotNull Collection<? extends T> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    default boolean addAll(int i, @NotNull Collection<? extends T> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    default boolean removeAll(@NotNull Collection<?> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    default boolean retainAll(@NotNull Collection<?> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    default void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    default T set(int i, T t) {
        throw new UnsupportedOperationException();
    }

    @Override
    default void add(int i, T t) {
        throw new UnsupportedOperationException();
    }

    @Override
    default T remove(int i) {
        throw new UnsupportedOperationException();
    }
}
