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

	public final double[] array; // array object
	public final Index    index;

	public SubArray(double[] array, Index index) {
		Objects.requireNonNull(array);
		Objects.requireNonNull(index);
		Objects.checkFromToIndex(index.startIndex, index.stopIndexPlusOne, array.length);

		this.array = array;
		this.index = index;
	}

	public SubArray(double[] array) {
		Objects.requireNonNull(array);

		this(array, new Index(array));
	}

	public SubArray subArray(int startIndex, int stopIndexPlusOne) {
		var newIndex = index.subIndex(startIndex, stopIndexPlusOne);
		return new SubArray(array, newIndex);
	}

	public SubArray subArray(SubArray that) {
		Objects.requireNonNull(that);

		if (this.array.length != that.array.length) {
			logger.error("Unexpected value");
			logger.error("  {}", this.array.length);
			logger.error("  {}", that.array.length);
			throw new UnexpectedException("Unexpected value");
		}

		return new SubArray(this.array, that.index);
	}
	public <T> SubArray subArray(SubArrayObject<T> that) {
		Objects.requireNonNull(that);

		if (this.array.length != that.array.length) {
			logger.error("Unexpected value");
			logger.error("  {}", this.array.length);
			logger.error("  {}", that.array.length);
			throw new UnexpectedException("Unexpected value");
		}

		return new SubArray(this.array, that.index);
	}

	public SubArray subArray(Index idnex) {
		return new SubArray(array, index);
	}

	@Override
	public String toString() {
		return "{{%d .. %d}  {%s .. %s}}".formatted(index.startIndex, index.stopIndexPlusOne, getFirst(), getLast());
	}

	public String toStringArray() {
		return "{{%d .. %d}  {%s .. %s}}".formatted(0, array.length - 1, array[0], array[array.length - 1]);
	}



	//
	// access array element
	//
	public double get(int i) {
		return array[index.getPos(i)];
	}
	public double getFirst() {
		return array[index.startIndex];
	}
	public double getLast() {
		return array[index.stopIndexPlusOne];
	}


	//
	// Implements Iterable<Double>
	//

	@Override
	public PrimitiveIterator.OfDouble iterator() {
		return new IteratorOfDouble(array, index.iterator());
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
		return Arrays.stream(array, index.startIndex, index.stopIndexPlusOne);
	}


	//
	// Map and Reduce
	//

	public double reduce(ReduceOperator operator) {
		Objects.requireNonNull(operator);

		for(double e: array) {
			operator.accept(e);
		}
		return operator.getAsDouble();
	}
	public double reduce(MapOperator operator) {
		Objects.requireNonNull(operator);

		var ret = Double.NaN;
		for(double e: array) {
			ret = operator.applyAsDouble(e);
		}
		return ret;
	}
	public double reduce(DoubleUnaryOperator operator) {
		Objects.requireNonNull(operator);

		var ret = Double.NaN;
		for(double e: array) {
			ret = operator.applyAsDouble(e);
		}
		return ret;
	}
	public static double reduce2(ReduceOperator2 operator, SubArray left, SubArray right) {
		Objects.requireNonNull(operator);
		Objects.requireNonNull(left);
		Objects.requireNonNull(right);
		if (!left.index.equals(right.index)) {
			logger.error("index not equals");
			logger.error("  left   {}", left.index);
			logger.error("  right  {}", right.index);
			throw new UnexpectedException("index not equals");
		}

		for(var i: left.index) {
			operator.accept(left.array[i], right.array[i]);
		}
		return operator.getAsDouble();
	}

	public double[] map(MapOperator operator) {
		Objects.requireNonNull(operator);

		var ret = new double[index.length];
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
		if (!left.index.equals(right.index)) {
			logger.error("index not equals");
			logger.error("  left   {}", left.index);
			logger.error("  right  {}", right.index);
			throw new UnexpectedException("index not equals");
		}

		var ret = new double[left.index.length];
		var j = 0;
		for(var i: left.index) {
			ret[j++] = operator.applyAsDouble(left.array[i], right.array[i]);
		}
		return ret;
	}
}
