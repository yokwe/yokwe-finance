package yokwe.finance.report.stats.subArray;

import java.util.Arrays;
import java.util.Objects;
import java.util.PrimitiveIterator;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;

import yokwe.finance.report.stats.subArray.Operators.MapOperator;
import yokwe.finance.report.stats.subArray.Operators.MapOperator2;
import yokwe.finance.report.stats.subArray.Operators.ReduceOperator;
import yokwe.finance.report.stats.subArray.Operators.ReduceOperator2;
import yokwe.util.UnexpectedException;

public final class SubArray implements Iterable<Double> {
	static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public final double[]   array; // array object
	public final ArrayRange arrayRange;

	public SubArray(double[] array, SubArray that) {
		this(array, that.arrayRange);
	}
	public SubArray(double[] array, DateRange that) {
		this(array, that.arrayRange);
	}
	private SubArray(double[] array, ArrayRange arrayRange) {
		Objects.requireNonNull(array);
		Objects.requireNonNull(arrayRange);

		if (arrayRange.startIndex < 0 || arrayRange.stopIndexPlusOne < 0 || arrayRange.stopIndexPlusOne < arrayRange.startIndex || array.length <= arrayRange.stopIndexPlusOne) {
			logger.error("Unepxpected value");
			logger.error("  {}", array.length);
			logger.error("  {}", arrayRange.startIndex);
			logger.error("  {}", arrayRange.stopIndexPlusOne);
			throw new UnexpectedException("Unepxpected value");
		}

		this.array      = array;
		this.arrayRange = arrayRange;
	}

	public SubArray(double[] array) {
		Objects.requireNonNull(array);

		this(array, new ArrayRange(array));
	}

	public SubArray subArray(SubArray that) {
		Objects.requireNonNull(that);

		if (this.array.length != that.array.length) {
			logger.error("Unexpected value");
			logger.error("  {}", this.array.length);
			logger.error("  {}", that.array.length);
			throw new UnexpectedException("Unexpected value");
		}

		return new SubArray(this.array, that.arrayRange);
	}
	public <T> SubArray subArray(SubArrayObject<T> that) {
		Objects.requireNonNull(that);

		if (this.array.length != that.array.length) {
			logger.error("Unexpected value");
			logger.error("  {}", this.array.length);
			logger.error("  {}", that.array.length);
			throw new UnexpectedException("Unexpected value");
		}

		return new SubArray(this.array, that.arrayRange);
	}

	public SubArray subArray(ArrayRange range) {
		return new SubArray(array, range);
	}

	@Override
	public String toString() {
		return "{{%d .. %d}  [%s .. %s)}".formatted(arrayRange.startIndex, arrayRange.stopIndexPlusOne, getStart(), getStopPlusOne());
	}

	public String toStringArray() {
		return "{{%d .. %d}  [%s .. %s)}".formatted(0, array.length - 1, array[0], array[array.length - 1]);
	}



	//
	// access array element
	//
	public double getStart() {
		return array[arrayRange.startIndex];
	}
	public double getStopPlusOne() {
		return array[arrayRange.stopIndexPlusOne];
	}


	//
	// Implements Iterable<Double>
	//

	@Override
	public PrimitiveIterator.OfDouble iterator() {
		return new IteratorOfDouble(array, arrayRange.iterator());
	}
	private static class IteratorOfDouble implements PrimitiveIterator.OfDouble {
		double[]                array;
		PrimitiveIterator.OfInt iterator;

		IteratorOfDouble(double[] array, PrimitiveIterator.OfInt iterator) {
			this.array    = array;
			this.iterator = iterator;
		}

		@Override
		public boolean hasNext() {
			return iterator.hasNext();
		}

		@Override
		public double nextDouble() {
			return array[iterator.nextInt()];
		}
	}


	//
	// Convert to DoubleStream
	//
	public DoubleStream toDoubleStream() {
		return Arrays.stream(array, arrayRange.startIndex, arrayRange.stopIndexPlusOne);
	}


	//
	// Map and Reduce
	//

	public double reduce(ReduceOperator operator) {
		Objects.requireNonNull(operator);

		for(var i: arrayRange) {
			operator.accept(array[i]);
		}
		return operator.getAsDouble();
	}
	public double reduce(MapOperator operator) {
		Objects.requireNonNull(operator);

		var ret = Double.NaN;
		for(double e: this) {
			ret = operator.applyAsDouble(e);
		}
		return ret;
	}
	public double reduce(DoubleUnaryOperator operator) {
		Objects.requireNonNull(operator);

		var ret = Double.NaN;
		for(var i: arrayRange) {
			ret = operator.applyAsDouble(array[i]);
		}
		return ret;
	}
	public static double reduce2(ReduceOperator2 operator, SubArray left, SubArray right) {
		Objects.requireNonNull(operator);
		Objects.requireNonNull(left);
		Objects.requireNonNull(right);
		if (!left.arrayRange.equals(right.arrayRange)) {
			logger.error("range not equals");
			logger.error("  left   {}", left.arrayRange);
			logger.error("  right  {}", right.arrayRange);
			throw new UnexpectedException("range not equals");
		}

		for(var i: left.arrayRange) {
			operator.accept(left.array[i], right.array[i]);
		}
		return operator.getAsDouble();
	}
	public static double reduce2(MapOperator2 operator, SubArray left, SubArray right) {
		Objects.requireNonNull(operator);
		Objects.requireNonNull(left);
		Objects.requireNonNull(right);
		if (!left.arrayRange.equals(right.arrayRange)) {
			logger.error("range not equals");
			logger.error("  left   {}", left.arrayRange);
			logger.error("  right  {}", right.arrayRange);
			throw new UnexpectedException("range not equals");
		}

		double ret = Double.NaN;
		for(var i: left.arrayRange) {
			ret = operator.applyAsDouble(left.array[i], right.array[i]);
		}
		return ret;
	}

	public double[] map(MapOperator operator) {
		Objects.requireNonNull(operator);

		var ret = new double[arrayRange.length];
		var i = 0;
		for(var e: array) {
			ret[i++] = operator.applyAsDouble(e);
		}
		return ret;
	}
	public static double[] map2(MapOperator2 operator, SubArray left, SubArray right) {
		Objects.requireNonNull(operator);
		Objects.requireNonNull(left);
		Objects.requireNonNull(right);
		if (!left.arrayRange.equals(right.arrayRange)) {
			logger.error("range not equals");
			logger.error("  left   {}", left.arrayRange);
			logger.error("  right  {}", right.arrayRange);
			throw new UnexpectedException("range not equals");
		}

		var ret = new double[left.arrayRange.length];
		var j = 0;
		for(var i: left.arrayRange) {
			ret[j++] = operator.applyAsDouble(left.array[i], right.array[i]);
		}
		return ret;
	}
}
