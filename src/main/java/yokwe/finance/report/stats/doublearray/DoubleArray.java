package yokwe.finance.report.stats.doublearray;

import java.util.Arrays;
import java.util.Objects;
import java.util.PrimitiveIterator;
import java.util.stream.DoubleStream;

import yokwe.util.UnexpectedException;

public final class DoubleArray implements Iterable<Double> {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public final double[]   array;
	public final ArrayIndex arrayIndex;
	public final int        startIndex;
	public final int        stopIndexPlusOne;
	public final int        length;


	public DoubleArray(double[] array, ArrayIndex arrayIndex) {
		Objects.requireNonNull(array);
		Objects.requireNonNull(arrayIndex);

		this.array            = array;
		this.arrayIndex       = arrayIndex;
		this.startIndex       = arrayIndex.startIndex;
		this.stopIndexPlusOne = arrayIndex.stopIndexPlusOne;
		this.length           = this.stopIndexPlusOne - this.startIndex;

		Objects.checkFromToIndex(startIndex, stopIndexPlusOne, array.length);
	}

	public DoubleArray(double[] array) {
		Objects.requireNonNull(array);

		this(array, new ArrayIndex(array));
	}

	@Override
	public String toString() {
		return String.format("{%s .. %s}", getFirst(), getLast());
	}

	void requireSameArrayLength(DoubleArray that) {
		Objects.requireNonNull(that);

		if (this.array.length != that.array.length) {
			logger.error("array length is not equal");
			logger.error("this  {}", this.array.length);
			logger.error("that  {}", that.array.length);
			throw new UnexpectedException("array length is not equal");
		}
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
	public double get(int i) {
		requireNotEmptyArray();

		var index = startIndex + i;
		checkIndexRange(index);
		return array[index];
	}
	public double getFirst() {
		requireNotEmptyArray();
		return array[startIndex];
	}
	public double getLast() {
		requireNotEmptyArray();
		return array[stopIndexPlusOne - 1];
	}


	//
	// Implements Iterable<Double>
	//

	@Override
	public PrimitiveIterator.OfDouble iterator() {
		return new IteratorOfDouble(this);
	}
	private static class IteratorOfDouble implements PrimitiveIterator.OfDouble {
		private final DoubleArray doubleArray;
		private int   index;

		IteratorOfDouble(DoubleArray doubleArray) {
			this.doubleArray = doubleArray;
			index = doubleArray.startIndex;
		}

		@Override
		public boolean hasNext() {
			return index < doubleArray.stopIndexPlusOne;
		}

		@Override
		public double nextDouble() {
			return doubleArray.array[index++];
		}
	}


	//
	// Convert to DoubleStream
	//
	public DoubleStream toDoubleStream() {
		return Arrays.stream(array, startIndex, stopIndexPlusOne);
	}



	//
	// ToDoubleFromDoubleArray
	//
	public double toDouble(ToDoubleFromDoubleArray operator) {
		Objects.requireNonNull(operator);

		operator.accept(this);
		return operator.getAsDouble();
	}
	public double toDouble(ToDoubleArrayFromDoubleArray operator) {
		Objects.requireNonNull(operator);

		return operator.getAsDouble(this);
	}

	public double ema(double alpha) {
		return toDouble(EMA.fromAlpha(alpha));
	}
	public double geometricMean() {
		return toDouble(new GeometricMean());
	}
	public HV hv(double alpha) {
		var operator = HV.fromAlpah(alpha);
		operator.accept(this);
		return operator;
	}
	public HV hv() {
		return hv(HV.DEFAULT_ALPHA);
	}
	public double mean(int size) {
		return toDouble(new Mean());
	}
	public double rsiCutler(int size) {
		return toDouble(new RSI.Cutler(size));
	}
	public double rsiWilder(int size) {
		return toDouble(new RSI.Wilder(size));
	}
	public double sma(int size) {
		return toDouble(new SMA(size));
	}
	public double sum() {
		return toDouble(new Sum());
	}
	public SD sd() {
		var operator = new SD();
		operator.accept(this);
		return operator;
	}



	//
	// ToDoubleArrayFromDoubleArray
	//
	public double[] toArray(ToDoubleArrayFromDoubleArray operator) {
		Objects.requireNonNull(operator);

		return operator.applyAsDoubleArray(this);
	}

	// ema
	public double[] emaArray(double alpha) {
		return toArray(EMA.fromAlpha(alpha));
	}
	// logReturn
	public double[] logReturnArray() {
		return toArray(new LogReturn());
	}
	// macd
	public MACD macd() {
		var operator = new MACD();
		operator.accept(this);
		return operator;
	}
	// rsi cutler
	public double[] rsiCutlerArray(int size) {
		return toArray(new RSI.Cutler(size));
	}
	// rsi wilder
	public double[] rsiWilderArray(int size) {
		return toArray(new RSI.Wilder(size));
	}
	// simpleReturn
	public double[] simpleReturnArray() {
		return toArray(new SimpleReturn());
	}
	// sma
	public double[] smaArray(int size) {
		return toArray(new SMA(size));
	}

	//
	// ToDoubleFromDoubleArray2
	//
	public double toArray(ToDoubleFromDoubleArray2 operator, DoubleArray that) {
		Objects.requireNonNull(operator);
		Objects.requireNonNull(that);
		requireSameArrayLength(that);

		operator.accept(this, that);
		return operator.getAsDouble();
	}

	public static double correlation(DoubleArray left, DoubleArray right) {
		var operator = new Correlation();
		return left.toArray(operator, right);
	}
	public static Covariance covariance(DoubleArray left, DoubleArray right) {
		var operator = new Covariance();
		left.toArray(operator, right);
		return operator;
	}
	public static double rorNoReinvest(DoubleArray priceArray, DoubleArray divArray) {
		var operator = new RoR.NoReinvest();
		return priceArray.toArray(operator, divArray);
	}
	public static double rorReinvest(DoubleArray priceArray, DoubleArray divArray) {
		var operator = new RoR.Reinvest();
		return priceArray.toArray(operator, divArray);
	}

}
