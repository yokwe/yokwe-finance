package yokwe.finance.report.stats.list.operator;

import yokwe.finance.report.stats.list.DoubleList;
import yokwe.finance.report.stats.list.operator.Operators.ReduceOperator;
import yokwe.util.UnexpectedException;

public class Sum implements ReduceOperator {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	private double  sum = 0;

	@Override
	public void accept(double value) {
		// sanity check
		if (Double.isInfinite(value)) {
			logger.error("value is infinite");
			logger.error("  value {}", Double.toString(value));
			throw new UnexpectedException("value is infinite");
		}

		sum += value;
	}

	@Override
	public double getAsDouble() {
		return sum;
	}

	public static void main(String[] args) {
		double[] data = {1, 2, 3, 4};
		var list      = new DoubleList(data);
		var operator  = new Sum();
		var result    = operator.reduce(list);
		logger.info("sum  {}", result);
	}
}
