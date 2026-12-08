import java.util.Objects;
import java.util.Optional;

final class Pair<A,B> {
    private final A a;
    private final B b;
    
    private Pair(A a, B b) {
        this.a = a;
        this.b = b;
    }
    
    static <A, B> Pair<A, B> of(A a, B b) {
        return new Pair<>(a, b);
    }
    
    A first()  { return a; }
    B second() { return b; }
    
    Pair<B, A> swap() { return new Pair<>(b, a); }
    
    @Override
    public String toString() {
        return "(" + a + ", " + b + ")";
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pair<?, ?> other)) return false;   // Java 16+
        return Objects.equals(a, other.a) && Objects.equals(b, other.b);
    }

    @Override
    public int hashCode() {
        return Objects.hash(a, b);
    }
}

final class Pairs {
    private Pairs() {}   // utility class, no instances

    static <A, B> List<Pair<A, B>> zip(List<A> as, List<B> bs) {
        Objects.requireNonNull(as, "as");
        Objects.requireNonNull(bs, "bs");

        int n = Math.min(as.size(), bs.size());
        List<Pair<A, B>> result = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            result.add(Pair.of(as.get(i), bs.get(i)));
        }
        return result;
    }
    
    // Split a list of pairs back into two lists (return a Pair of lists)
    static <A, B> Pair<List<A>, List<B>> unzip(List<Pair<A, B>> pairs) {
        Objects.requireNonNull(pairs, "pairs should not be null");
        List<A> as = new ArrayList<>();
        List<B> bs = new ArrayList<>();
        
        for(Pair<A, B> curr : pairs) {
            as.add(curr.first());
            bs.add(curr.second());
        }
        
        return Pair.of(as, bs);
        
    }
    
    // Return the first pair whose first() equals key, or null if none
    static <K, V> Optional<V> lookup(List<Pair<K, V>> pairs, K key) {
        for(Pair<K, V> curr : pairs) {
            if(Objects.equals(curr.first(), key)) {
                return Optional.ofNullable(curr.second());
            }
        }
        return Optional.empty();
    }
}

public class GenericsDemo1 {
    
    public static void main(String[] args) {
        Pair<String, Integer> p = Pair.of("age", 30);
        System.out.println(p);                  // (age, 30)
        System.out.println(p.swap());           // (30, age)

        Pair<Integer, String> q = p.swap();     // no cast
        System.out.println(p.equals(q.swap())); // true

        List<Pair<String, Integer>> zipped =
            Pairs.zip(List.of("a", "b", "c"), List.of(1, 2));
        System.out.println(zipped);             // [(a, 1), (b, 2)]

        Pair<List<String>, List<Integer>> parts = Pairs.unzip(zipped);
        System.out.println(parts);              // ([a, b], [1, 2])

        Optional<Integer> v = Pairs.lookup(zipped, "b");  // no cast
        System.out.println(v.orElse(-1));                  // 2

        // These lines should NOT compile. Check that they don't:
        // String s = p.second();
        // Pair<String, String> bad = Pair.of("x", 1);
    }
}
