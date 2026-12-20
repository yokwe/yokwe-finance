package yokwe.finance.report.stats.doublearray;

import java.util.function.DoubleUnaryOperator;

//
// ToDouble
//
public interface ToDoubleArrayFromDoubleArray extends DoubleUnaryOperator {
	@Override
	double applyAsDouble(double value);

	default double[] applyAsDoubleArray(DoubleArray doubleArray) {
		var ret = new double[doubleArray.length];

		for(int i = doubleArray.startIndex, j = 0; i < doubleArray.stopIndexPlusOne; i++, j++) {
			ret[j] = applyAsDouble(doubleArray.array[i]);
		}

		return ret;
	}

	default double getAsDouble(DoubleArray doubleArray) {
		double ret = Double.NaN;

		for(var i = doubleArray.startIndex; i < doubleArray.stopIndexPlusOne; i++) {
			ret = applyAsDouble(doubleArray.array[i]);
		}

		return ret;
	}
}