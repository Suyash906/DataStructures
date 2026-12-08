import java.util.Objects;
import java.util.Optional;
import java.util.NoSuchElementException;

final class Pair < A, B > {
    private final A a;
    private final B b;

    private Pair(A a, B b) {
        this.a = a;
        this.b = b;
    }

    static < A,
    B > Pair < A,
    B > of(A a, B b) {
        return new Pair < > (a, b);
    }

    A first() {
        return a;
    }
    B second() {
        return b;
    }

    Pair < B,
    A > swap() {
        return new Pair < > (b, a);
    }

    @Override
    public String toString() {
        return "(" + a + ", " + b + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pair < ? , ? > other)) return false; // Java 16+
        return Objects.equals(a, other.a) && Objects.equals(b, other.b);
    }

    @Override
    public int hashCode() {
        return Objects.hash(a, b);
    }
}

final class Pairs {
    private Pairs() {} // utility class, no instances

    static < A, B > List < Pair < A, B >> zip(List < A > as, List < B > bs) {
        Objects.requireNonNull(as, "as");
        Objects.requireNonNull(bs, "bs");

        int n = Math.min(as.size(), bs.size());
        List < Pair < A, B >> result = new ArrayList < > (n);
        for (int i = 0; i < n; i++) {
            result.add(Pair.of(as.get(i), bs.get(i)));
        }
        return result;
    }

    // Split a list of pairs back into two lists (return a Pair of lists)
    static < A, B > Pair < List < A > , List < B >> unzip(List < Pair < A, B >> pairs) {
        Objects.requireNonNull(pairs, "pairs should not be null");
        List < A > as = new ArrayList < > ();
        List < B > bs = new ArrayList < > ();

        for (Pair < A, B > curr: pairs) {
            as.add(curr.first());
            bs.add(curr.second());
        }

        return Pair.of(as, bs);

    }

    // Return the first pair whose first() equals key, or null if none
    static < K, V > Optional < V > lookup(List < Pair < K, V >> pairs, K key) {
        for (Pair < K, V > curr: pairs) {
            if (Objects.equals(curr.first(), key)) {
                return Optional.ofNullable(curr.second());
            }
        }
        return Optional.empty();
    }
}

class NumberBox < T extends Number > {
    T value;
    NumberBox(T value) {
        this.value = Objects.requireNonNull(value);
    }
    public T get() {
        return this.value;
    }
    public double doubled() {
        return value.doubleValue() * 2.0;
    }
    // compare by doubleValue()
    boolean greaterThan(NumberBox < ? > other) {
        return this.value.doubleValue() > other.value.doubleValue();
    }
}

class Bounds {
    // Largest element. Throw NoSuchElementException if the list is empty.
    static < T extends Comparable < ? super T >> T max(List < T > list) {
        if (list == null || list.size() == 0) {
            throw new NoSuchElementException();
        }
        T maximum = list.get(0);
        for (int i = 1; i < list.size(); i++) {
            if (list.get(i).compareTo(maximum) > 0) {
                maximum = list.get(i);
            }
        }
        return maximum;
    }

    // Smallest and largest as a Pair<T, T>. Same empty-list rule.
    // Do it in a single pass, without calling Collections.min/max.
    static < T extends Comparable < ? super T >> Pair < T, T > minMax(List < T > list) {
        if (list == null || list.size() == 0) {
            throw new NoSuchElementException();
        }
        T smallest = list.get(0);
        T largest = list.get(0);
        for (int i = 1; i < list.size(); i++) {
            if (list.get(i).compareTo(largest) > 0) {
                largest = list.get(i);
            }
            if (list.get(i).compareTo(smallest) < 0) {
                smallest = list.get(i);
            }
        }
        return Pair.of(smallest, largest);
    }

    // True if every element is >= the one before it. Empty and single-element lists count as sorted.
    static < T extends Comparable < ? super T >> boolean isSorted(List < T > list) {
        if (list == null || list.size() == 0) return true;

        for (int i = 1; i < list.size(); i++) {
            if (list.get(i - 1).compareTo(list.get(i)) > 0) {
                return false;
            }
        }
        return true;
    }

    // Sum of doubleValue() over the elements strictly greater than threshold.
    // You'll need to write the bound yourself. It needs both capabilities.
    static < T extends Number & Comparable < ? super T >> double sumAbove(List < T > list, T threshold) {
        double result = 0.0;
        for (T current: list) {
            if (current.compareTo(threshold) > 0) {
                result += current.doubleValue();
            }
        }
        return result;
    }
}

class Animal implements Comparable < Animal > {
    final int weight;
    Animal(int weight) {
        this.weight = weight;
    }
    @Override public int compareTo(Animal o) {
        return Integer.compare(weight, o.weight);
    }
    @Override public String toString() {
        return getClass().getSimpleName() + "(" + weight + ")";
    }
}
class Dog extends Animal {
    Dog(int weight) {
        super(weight);
    }
}

public class GenericsDemo2 {

    public static void main(String[] args) {
        Pair < String, Integer > p = Pair.of("age", 30);
        System.out.println(p); // (age, 30)
        System.out.println(p.swap()); // (30, age)

        Pair < Integer, String > q = p.swap(); // no cast
        System.out.println(p.equals(q.swap())); // true

        List < Pair < String, Integer >> zipped =
            Pairs.zip(List.of("a", "b", "c"), List.of(1, 2));
        System.out.println(zipped); // [(a, 1), (b, 2)]

        Pair < List < String > , List < Integer >> parts = Pairs.unzip(zipped);
        System.out.println(parts); // ([a, b], [1, 2])

        Optional < Integer > v = Pairs.lookup(zipped, "b"); // no cast
        System.out.println(v.orElse(-1)); // 2

        // These lines should NOT compile. Check that they don't:
        // String s = p.second();
        // Pair<String, String> bad = Pair.of("x", 1);

        System.out.println(Bounds.max(List.of(3, 9, 4))); // 9
        System.out.println(Bounds.max(List.of("pear", "apple", "zebra"))); // zebra

        List < Dog > dogs = List.of(new Dog(10), new Dog(30), new Dog(20));
        System.out.println(Bounds.max(dogs)); // Dog(30)
        System.out.println(Bounds.minMax(dogs)); // (Dog(10), Dog(30))

        System.out.println(Bounds.isSorted(List.of(1, 2, 2, 5))); // true
        System.out.println(Bounds.isSorted(List.of("b", "a"))); // false

        System.out.println(Bounds.sumAbove(List.of(1, 5, 10, 20), 5)); // 30.0
        System.out.println(Bounds.sumAbove(List.of(1.5, 2.5, 3.5), 2.0)); // 6.0

        NumberBox < Integer > a = new NumberBox < > (5);
        NumberBox < Double > b = new NumberBox < > (2.5);
        System.out.println(a.greaterThan(b)); // true
        System.out.println(b.doubled()); // 5.0

        // These should NOT compile. Uncomment each one and confirm:
        // NumberBox<String> bad1 = new NumberBox<>("x");
        // Bounds.max(List.of(new Object()));
        // Bounds.sumAbove(List.of("a", "b"), "a");
    }
}
