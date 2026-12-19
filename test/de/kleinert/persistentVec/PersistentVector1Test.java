package de.kleinert.persistentVec;

import org.junit.jupiter.api.Test;

import java.util.stream.IntStream;

class PersistentVector1Test {
    @Test
    void get() {
        var pv = new PersistentVector1<>(30, 0, new Object[][]{IntStream.range(0, 32).boxed().toArray()}, null);
//        System.out.println(pv);
    }

    @Test
    void subList() {
        {
            var pv = new PersistentVector1<>(
                    45, 0,
                    new Object[][]{IntStream.range(0, 32).boxed().toArray(), IntStream.range(32, 64).boxed().toArray()},
                    null
            ).subList(1, 32);
            System.out.println(pv);
            System.out.println(pv.innerToString());
        }
        {
            var pv = new PersistentVector1<>(
                    32, 0,
                    new Object[][]{IntStream.range(0, 32).boxed().toArray()},
                    null
            ).subList(0, 16);
            System.out.println(pv);
            System.out.println(pv.innerToString());
        }
    }
}