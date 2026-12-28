package yokwe.finance.report.stats.subArray;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import yokwe.util.UnexpectedException;

public class SubArrayObject<T> implements Iterable<T>{
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public final T[]        array; // array object
	public final ArrayRange arrayRange;

	public SubArrayObject(T[] array, ArrayRange range) {
		Objects.requireNonNull(array);
		Objects.requireNonNull(range);
		Objects.checkFromToIndex(range.startIndex, range.stopIndexPlusOne, array.length);

		this.array      = array;
		this.arrayRange = range;
	}

	public SubArrayObject(T[] array) {
		Objects.requireNonNull(array);

		this(array, new ArrayRange(array));
	}

	public SubArrayObject<T> subArray(int startIndex, int stopIndexPlusOne) {
		var newRange = arrayRange.subRange(startIndex, stopIndexPlusOne);
		return new SubArrayObject<T>(array, newRange);
	}
	public SubArrayObject<T> subArray(ArrayRange range) {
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

		return new SubArrayObject<T>(this.array, that.arrayRange);
	}

	@Override
	public String toString() {
		return "[%s .. %s)".formatted(getStart(), getStopPlusOne());
	}

	public String toStringArray() {
		return "[%s .. %s)".formatted(array[0], array[array.length - 1]);
	}

	//
	// access array element
	//
	public T getStart() {
		return array[arrayRange.startIndex];
	}
	public T getStopPlusOne() {
		return array[arrayRange.stopIndexPlusOne];
	}

	// Convert to List<T>
	public List<T> toList() {
		return List.of(array).subList(arrayRange.startIndex, arrayRange.stopIndexPlusOne);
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
