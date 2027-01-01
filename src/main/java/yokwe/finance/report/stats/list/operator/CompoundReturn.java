package yokwe.finance.report.stats.list.operator;

import yokwe.finance.report.stats.list.operator.Operators.ReduceOperator;
import yokwe.util.UnexpectedException;

public class CompoundReturn implements ReduceOperator {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	private int    count  = 0;
	private double result = 1.0;

	@Override
	public void accept(double value) {
		// sanity check
		if (Double.isInfinite(value)) {
			logger.error("value is infinite");
			logger.error("  value {}", Double.toString(value));
			throw new UnexpectedException("value is infinite");
		}

		count++;
		result *= value + 1.0;
	}

	@Override
	public double getAsDouble() {
		return Math.pow(result, 1.0 / count) - 1.0;
	}
}