package yokwe.finance.report.stats.subArray;

import java.util.Objects;
import java.util.PrimitiveIterator;
import java.util.stream.IntStream;

import yokwe.util.UnexpectedException;

public final class Range implements Iterable<Integer> {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public final int startIndex;
	public final int stopIndexPlusOne;
	public final int length;

	public Range(int startIndex, int stopIndexPlusOne) {
		// sanity check
		if (startIndex < 0 || stopIndexPlusOne < 0 || stopIndexPlusOne < startIndex) {
			logger.error("Unexpected value");
			logger.error("  {}", startIndex);
			logger.error("  {}", stopIndexPlusOne);
			throw new UnexpectedException("Unexpected value");
		}

		this.startIndex       = startIndex;
		this.stopIndexPlusOne = stopIndexPlusOne;
		this.length           = stopIndexPlusOne - startIndex;
	}
	public Range(double[] array) {
		Objects.nonNull(array);
		this(0, array.length);
	}
	public <T> Range(T[] array) {
		Objects.nonNull(array);
		this(0, array.length);
	}

	@Override
	public String toString() {
		return "{%d  %d}".formatted(startIndex, stopIndexPlusOne);
	}

	@Override
	public boolean equals(Object object) {
		if (object != null && object instanceof Range) {
			var that = (Range)object;
			return this.startIndex == that.startIndex && this.stopIndexPlusOne == that.stopIndexPlusOne;
		} else {
			return false;
		}
	}

	public boolean isEmpty() {
		return length == 0;
	}

	//
	// Implements Iterable<Integer>
	//

	@Override
	public PrimitiveIterator.OfInt iterator() {
		return toIntStream().iterator();
	}

	//
	// Convert to IntStream
	//
	public IntStream toIntStream() {
		return IntStream.range(startIndex, stopIndexPlusOne);
	}



	public Range subRange(int startIndex_, int stopIndexPlusOne_) {
		var offset = this.startIndex;
		var newStartIndex       = offset + startIndex_;
		var newStopIndexPlusOne = offset + stopIndexPlusOne_;

		// sanity check
		if (newStartIndex < startIndex || stopIndexPlusOne < newStopIndexPlusOne || newStopIndexPlusOne < newStartIndex) {
			logger.error("Unexpected value");
			logger.error("  {}", startIndex);
			logger.error("  {}", stopIndexPlusOne);
			logger.error("  {}", startIndex_);
			logger.error("  {}", stopIndexPlusOne_);
			throw new UnexpectedException("Unexpected value");
		}

		return new Range(newStartIndex, newStopIndexPlusOne);
	}

	public int getPos(int i) {
		var pos = startIndex + i;

		// sanity check
		if (pos < startIndex || stopIndexPlusOne <= pos) {
			logger.error("Unexpected value");
			logger.error("  {}", pos);
			logger.error("  {}", startIndex);
			logger.error("  {}", stopIndexPlusOne);
			throw new UnexpectedException("Unexpected value");
		}

		return pos;
	}
}