package yokwe.finance.report.stats.doublearray;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

//
// ToDouble
//
public interface ToDoubleFromDoubleArray extends DoubleConsumer, DoubleSupplier {
	@Override
	void accept(double value);

	@Override
	double getAsDouble();

	default void accept(DoubleArray doubleArray) {
		for(int i = doubleArray.startIndex; i < doubleArray.stopIndexPlusOne; i++) {
			accept(doubleArray.array[i]);
		}
	}
}