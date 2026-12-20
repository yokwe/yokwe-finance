package yokwe.finance.report.stats.doublearray;

//
// ToDouble
//
public interface ToDoubleArrayFromDoubleArray2 {
	double applyAsDouble(double left, double right);

	default double[] applyAsDoubleArray(DoubleArray left, DoubleArray right) {
		left.requireSameArrayLength(right);

		double ret[] = new double[left.length];
		for(int i = 0, j = left.startIndex, k = right.startIndex; i < left.length; i++, j++, k++) {
			ret[i] = applyAsDouble(left.array[j], right.array[k]);
		}

		return ret;
	}
}