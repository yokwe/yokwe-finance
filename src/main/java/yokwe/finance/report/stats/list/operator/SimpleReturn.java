package yokwe.finance.report.stats.list.operator;

import yokwe.finance.report.stats.list.operator.Operators.MapOperator;
import yokwe.util.UnexpectedException;

public final class SimpleReturn implements MapOperator {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static final double getValue(double startValue, double endValue) {
		// (endValue - startValue) / startValue
		// (endValue / statValue) - 1
		return (endValue / startValue) - 1;
	}


	private boolean hasValue;
	private double  value;
	private double  lastValue = Double.NaN;

	public SimpleReturn() {
		hasValue = false;
		value    = Double.NaN;
	}

	@Override
	public double applyAsDouble(double newValue) {
		// sanity check
		if (Double.isInfinite(newValue)) {
			logger.error("newValue is infinite");
			logger.error("  newValue {}", Double.toString(value));
			throw new UnexpectedException("newValue is infinite");
		}

		if (hasValue) {
			lastValue = value;
		} else {
			hasValue  = true;
			lastValue = newValue;
		}
		value = newValue;

		return getValue(lastValue, value);
	}
}
