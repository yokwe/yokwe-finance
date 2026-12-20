package yokwe.finance.report.stats.doublearray;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

import yokwe.util.UnexpectedException;

public final class Mean implements ToDoubleArrayFromDoubleArray, DoubleConsumer, DoubleSupplier {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	private int     count = 0;
	private double  mean  = 0;

	// method for SMA
	// replace oldValue with value and update lastMean
	public double replace(double oldValue, double value) {
		// ((lastMean * count) - oldValue + value) / count
		// lastMean + (value - oldValue) / count
		mean += (value - oldValue) / count;
		return mean;
	}

	@Override
	public double applyAsDouble(double value) {
		accept(value);

		return mean;
	}

	@Override
	public void accept(double value) {
		// sanity check
		if (Double.isInfinite(value)) {
			logger.error("value is infinite");
			logger.error("  value {}", Double.toString(value));
			throw new UnexpectedException("value is infinite");
		}

		count++;
		mean += (value - mean) / count;
	}

	@Override
	public double getAsDouble() {
		return mean;
	}
}
