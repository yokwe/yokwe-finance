package yokwe.finance.report.stats.subArray.operator;

import java.util.function.IntSupplier;

import yokwe.finance.report.stats.subArray.Operators.ReduceOperator;
import yokwe.finance.report.stats.subArray.SubArray;
import yokwe.util.UnexpectedException;

public class Count implements ReduceOperator, IntSupplier {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	private int count = 0;

	@Override
	public void accept(double value) {
		// sanity check
		if (Double.isInfinite(value)) {
			logger.error("value is infinite");
			logger.error("  value {}", Double.toString(value));
			throw new UnexpectedException("value is infinite");
		}

		count++;
	}

	@Override
	public double getAsDouble() {
		return count;
	}

	@Override
	public int getAsInt() {
		return count;
	}

	public static void main(String[] args) {
		double[] data = {1, 2, 3, 4};
		var array     = new SubArray(data);
		var operator  = new Count();
		var result    =  array.reduce(operator);

		logger.info("count  {}", result);
	}
}
