package yokwe.finance.report.stats.doublearray;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Objects;
import java.util.stream.Stream;

import yokwe.util.UnexpectedException;

public class DateArray implements Iterable<LocalDate> {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public final LocalDate[] array;
	public final int         startIndex;
	public final int         stopIndexPlusOne;
	public final int         length;


	public DateArray(LocalDate[] array, ArrayIndex arrayIndex) {
		Objects.requireNonNull(array);
		Objects.requireNonNull(arrayIndex);

		this.array            = array;
		this.startIndex       = arrayIndex.startIndex;
		this.stopIndexPlusOne = arrayIndex.stopIndexPlusOne;
		this.length           = this.stopIndexPlusOne - this.startIndex;

		Objects.checkFromToIndex(startIndex, stopIndexPlusOne, array.length);
	}

	public DateArray(LocalDate[] array) {
		Objects.requireNonNull(array);

		this(array, new ArrayIndex(array));
	}

	@Override
	public String toString() {
		return String.format("{%s .. %s}", getFirst(), getLast());
	}

	void requireNotEmptyArray() {
		if (array.length == 0) {
			logger.error("empty array");
			throw new UnexpectedException("empty array");
		}
	}
	void checkIndexRange(int index) {
		if (index < startIndex || stopIndexPlusOne <= index) {
			logger.error("Unexpectec index");
			logger.error("  {}  {}  {}", index, startIndex, stopIndexPlusOne);
			throw new UnexpectedException("Unexpectec index");
		}
	}

	//
	// access array element
	//
	public LocalDate get(int i) {
		requireNotEmptyArray();

		var index = startIndex + i;
		checkIndexRange(index);
		return array[index];
	}
	public LocalDate getFirst() {
		requireNotEmptyArray();

		return array[startIndex];
	}
	public LocalDate getLast() {
		requireNotEmptyArray();

		return array[stopIndexPlusOne - 1];
	}

	//
	// Implements Iterable<LocalDate>
	//
	@Override
	public Iterator<LocalDate> iterator() {
		return Arrays.asList(array).subList(startIndex, stopIndexPlusOne).iterator();
	}

	//
	// Convert to Stream<LocalDate>
	//
	public Stream<LocalDate> toStream() {
		return Arrays.stream(array, startIndex, stopIndexPlusOne);
	}
}
