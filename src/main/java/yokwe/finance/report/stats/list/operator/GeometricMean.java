package yokwe.finance.report.stats.list.operator;

import yokwe.finance.report.stats.list.operator.Operators.ReduceOperator;
import yokwe.util.UnexpectedException;

public class GeometricMean implements ReduceOperator {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	private Mean   mean = new Mean();
	private double result = Double.NaN;

	@Override
	public void accept(double value) {
		// sanity check
		if (Double.isInfinite(value)) {
			logger.error("value is infinite");
			logger.error("  value {}", Double.toString(value));
			throw new UnexpectedException("value is infinite");
		}
		if (value < 0) {
			logger.error("value is negative");
			logger.error("  value {}", Double.toString(value));
			throw new UnexpectedException("value is negative");
		}

		result = mean.applyAsDouble(Math.log(value));
	}

	@Override
	public double getAsDouble() {
		return Math.exp(result);
	}

}
