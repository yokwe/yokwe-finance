package yokwe.finance.report.stats.array;

import java.util.Arrays;
import java.util.Iterator;
import java.util.Objects;
import java.util.PrimitiveIterator;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

import yokwe.util.ToString;
import yokwe.util.UnexpectedException;

public final class ArrayRange {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public final double[]   array;
	public final Object     arrayObject;
	public final Class<?>   arrayClass;

	public final ArrayIndex arrayIndex;


	public ArrayRange(double[] array, ArrayIndex arrayIndex) {
		Objects.requireNonNull(array);
		Objects.checkFromToIndex(arrayIndex.startIndex, arrayIndex.stopIndexPlusOne, array.length);

		this.array            = array;
		this.arrayObject      = null;
		this.arrayClass       = null;

		this.arrayIndex       = arrayIndex;
	}

	public <T> ArrayRange(T[] array, ArrayIndex arrayIndex) {
		Objects.requireNonNull(array);
		Objects.checkFromToIndex(arrayIndex.startIndex, arrayIndex.stopIndexPlusOne, array.length);

		this.array            = null;
		this.arrayObject      = array;
		this.arrayClass       = array.getClass();

		this.arrayIndex       = arrayIndex;
	}

	public ArrayRange(double[] array) {
		Objects.requireNonNull(array);
		this(array, new ArrayIndex(array));
	}

	public <T> ArrayRange(T[] array) {
		Objects.requireNonNull(array);
		this(array, new ArrayIndex(array));
	}

	@SuppressWarnings("unchecked")
	public <T> T[] asArray() {
		if (arrayObject != null) {
			return (T[])arrayClass.cast(arrayObject);
		}
		logger.error("arrayObject is null");
		throw new UnexpectedException("arrayObject is null");
	}


	//
	// access contents
	//
	public DoubleStream toDoubleStream() {
		return Arrays.stream(array, arrayIndex.startIndex, arrayIndex.stopIndexPlusOne);
	}
	public Stream<Double> toStream() {
		return toDoubleStream().boxed();
	}
	public Iterator<Double> toIterator() {
		return toStream().iterator();
	}
	public Iterable<Double> toIterable() {
		return () -> toIterator();
	}
	public PrimitiveIterator.OfDouble toDoubleIterator() {
		return toDoubleStream().iterator();
	}



	@Override
	public String toString() {
		return ToString.withFieldName(this);
	}
}
