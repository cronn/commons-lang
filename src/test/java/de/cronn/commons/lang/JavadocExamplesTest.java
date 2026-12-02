package de.cronn.commons.lang;

import static org.assertj.core.api.Assertions.*;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.SequencedMap;
import java.util.SequencedSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * The code examples of the Javadoc, included via {@code {@snippet}}, so that the compiler and the
 * assertions keep them up to date.
 */
class JavadocExamplesTest {

  @Test
  void toLinkedHashSet() {
    // @start region=toLinkedHashSet
    SequencedSet<Integer> numbers = Stream.of(3, 1, 2, 1, 3).collect(StreamUtil.toLinkedHashSet());
    // iteration order: 3, 1, 2
    // @end region=toLinkedHashSet

    assertThat(numbers).containsExactly(3, 1, 2);
  }

  @Test
  void toLinkedHashMap() {
    // @start region=toLinkedHashMap
    SequencedMap<Integer, String> byLength =
        Stream.of("one", "three", "eleven")
            .collect(StreamUtil.toLinkedHashMap(String::length, value -> value.toUpperCase()));
    // {3=ONE, 5=THREE, 6=ELEVEN}; adding "seven" would throw an IllegalArgumentException,
    // because its length 5 is a duplicate key
    // @end region=toLinkedHashMap

    assertThat(byLength).containsExactly(entry(3, "ONE"), entry(5, "THREE"), entry(6, "ELEVEN"));
    assertThatExceptionOfType(IllegalArgumentException.class)
        .isThrownBy(() ->
            Stream.of("one", "three", "seven")
                .collect(StreamUtil.toLinkedHashMap(String::length, value -> value)));
  }

  @Test
  void groupingBy() {
    // @start region=groupingBy
    SequencedMap<Character, List<String>> byInitial =
        Stream.of("one", "two", "three", "four", "ten")
            .collect(StreamUtil.groupingBy(value -> value.charAt(0)));
    // {o=[one], t=[two, three, ten], f=[four]}, the keys are in encounter order
    // @end region=groupingBy

    assertThat(byInitial.keySet()).containsExactly('o', 't', 'f');
    assertThat(byInitial.get('t')).containsExactly("two", "three", "ten");
  }

  @Test
  void toSingleElement() {
    // @start region=toSingleElement
    int number =
        Stream.of(1, 2, 3).filter(value -> value > 2).collect(StreamUtil.toSingleElement());
    // number = 3

    // Stream.of(1, 2, 3, 4).filter(value -> value > 2).collect(StreamUtil.toSingleElement())
    // throws an IllegalStateException: Exactly one element expected but got 2: [3, 4]
    // @end region=toSingleElement

    assertThat(number).isEqualTo(3);
    assertThatExceptionOfType(IllegalStateException.class)
        .isThrownBy(() ->
            Stream.of(1, 2, 3, 4).filter(value -> value > 2).collect(StreamUtil.toSingleElement()))
        .withMessageContaining("Exactly one element expected but got 2: [3, 4]");
  }

  @Test
  void toSingleOptionalElement() {
    // @start region=toSingleOptionalElement
    Optional<Integer> number =
        Stream.of(1, 2, 3).filter(value -> value > 2).collect(StreamUtil.toSingleOptionalElement());
    // Optional[3]; an empty stream gives Optional.empty(), more than one element throws
    // @end region=toSingleOptionalElement

    assertThat(number).hasValue(3);
  }

  @Test
  void hasDuplicates() {
    // @start region=hasDuplicates
    boolean one = StreamUtil.hasDuplicates(Stream.of(1, 2, 3)); // false
    boolean two = StreamUtil.hasDuplicates(Stream.of(1, 2, 1, 3)); // true

    // with a comparator that defines when two elements are equal
    boolean three =
        StreamUtil.hasDuplicates(
            Stream.of("Hello", "world", "HELLO"), String.CASE_INSENSITIVE_ORDER); // true
    boolean four =
        StreamUtil.hasDuplicates(Stream.of("a", "A"), Comparator.naturalOrder()); // false
    // @end region=hasDuplicates

    assertThat(one).isFalse();
    assertThat(two).isTrue();
    assertThat(three).isTrue();
    assertThat(four).isFalse();
  }

  @Test
  void distinctByKey() {
    // @start region=distinctByKey
    List<String> result =
        Stream.of("one", "two", "three", "four")
            .filter(StreamUtil.distinctByKey(value -> value.charAt(0)))
            .toList();
    // ["one", "two", "four"]: "three" has the same first letter as "two"
    // @end region=distinctByKey

    assertThat(result).containsExactly("one", "two", "four");
  }

  @Test
  void alphanumericComparator() {
    // @start region=alphanumericComparator
    List<String> sorted =
        Stream.of("file10", "file2", "file1").sorted(AlphanumericComparator.getInstance()).toList();
    // [file1, file2, file10], a plain string comparison would give [file1, file10, file2]
    // @end region=alphanumericComparator

    assertThat(sorted).containsExactly("file1", "file2", "file10");
  }

  @Test
  void orderedSet() {
    // @start region=orderedSet
    SequencedSet<String> set = SetUtils.orderedSet("b", "a", "b", "c");
    // iteration order: b, a, c; the set is mutable
    // @end region=orderedSet

    assertThat(set).containsExactly("b", "a", "c");
  }
}
