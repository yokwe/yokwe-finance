package yokwe.finance.report.stats.doublearray;

import java.util.function.DoubleSupplier;

public interface ToDoubleFromDoubleArray2 extends DoubleSupplier {
	void accept(double left, double right);

	@Override
	double getAsDouble();

	default void accept(DoubleArray left, DoubleArray right) {
		left.requireSameArrayLength(right);

		for(int i = 0, j = left.startIndex, k = right.startIndex; i < left.length; i++, j++, k++) {
			accept(left.array[j], right.array[k]);
		}
	}
}
