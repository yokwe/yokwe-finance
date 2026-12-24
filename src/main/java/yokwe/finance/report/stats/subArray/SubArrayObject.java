package yokwe.finance.report.stats.subArray;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import yokwe.util.UnexpectedException;

public class SubArrayObject<T> implements Iterable<T>{
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public final T[]   array; // array object
	public final Range range;

	public SubArrayObject(T[] array, Range range) {
		Objects.requireNonNull(array);
		Objects.requireNonNull(range);
		Objects.checkFromToIndex(range.startIndex, range.stopIndexPlusOne, array.length);

		this.array = array;
		this.range = range;
	}

	public SubArrayObject(T[] array) {
		Objects.requireNonNull(array);

		this(array, new Range(array));
	}

	public SubArrayObject<T> subArray(int startIndex, int stopIndexPlusOne) {
		var newRange = range.subRange(startIndex, stopIndexPlusOne);
		return new SubArrayObject<T>(array, newRange);
	}
	public SubArrayObject<T> subArray(Range range) {
		return new SubArrayObject<T>(array, range);
	}
	public <S> SubArrayObject<T> subArray(SubArrayObject<S> that) {
		Objects.requireNonNull(that);

		if (this.array.length != that.array.length) {
			logger.error("Unexpected value");
			logger.error("  {}", this.array.length);
			logger.error("  {}", that.array.length);
			throw new UnexpectedException("Unexpected value");
		}

		return new SubArrayObject<T>(this.array, that.range);
	}

	@Override
	public String toString() {
		return "{{%d .. %d}  {%s .. %s}}".formatted(range.startIndex, range.stopIndexPlusOne, getFirst(), getLast());
	}

	public String toStringArray() {
		return "{{%d .. %d}  {%s .. %s}}".formatted(0, array.length - 1, array[0], array[array.length - 1]);
	}

	//
	// access array element
	//
	public T get(int i) {
		return array[range.getPos(i)];
	}
	public T getFirst() {
		return array[range.startIndex];
	}
	public T getLast() {
		return array[range.stopIndexPlusOne];
	}

	// Convert to List<T>
	public List<T> toList() {
		return List.of(array).subList(range.startIndex, range.stopIndexPlusOne);
	}


	//
	// Implements Iterable<T>
	//
	@Override
	public Iterator<T> iterator() {
		return toList().iterator();
	}


	//
	// Convert to Stream<T>
	//
	public Stream<T> toStream() {
		return toList().stream();
	}

}
