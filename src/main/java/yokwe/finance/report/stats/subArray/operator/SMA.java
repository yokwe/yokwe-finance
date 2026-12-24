package yokwe.finance.report.stats.subArray.operator;

import yokwe.finance.report.stats.subArray.SubArray;
import yokwe.finance.report.stats.subArray.Operators.MapOperator;
import yokwe.util.UnexpectedException;

public class SMA implements MapOperator {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	private final int      size;
	private final double[] data;

	private int      count   = 0;
	private int      index   = 0;
	private double   average = Double.NaN;

	private Mean mean = new Mean();

	public SMA(int size_) {
		size = size_;
		data = new double[size];
	}

	@Override
	public double applyAsDouble(double value) {
		// sanity check
		if (Double.isInfinite(value)) {
			logger.error("value is infinite");
			logger.error("  value {}", Double.toString(value));
			throw new UnexpectedException("value is infinite");
		}

		if (count < size) {
			count++;

			// write data
			data[index] = value;
			// update mean
			average = mean.applyAsDouble(value);
		} else {
			// save old value
			double oldValue = data[index];
			// overwrite data
			data[index] = value;
			// update mean with oldValue and value
			average = mean.replace(oldValue, value);
		}

		// update for next iteration
		index++;
		if (index == size) {
			index = 0;
		}
		return average;
	}



	public static void main(String[] args) {
		logger.info("START");

		double[] data = {10, 11, 12, 13, 14, 15, 16};

		var array = new SubArray(data);
		var operator = new SMA(5);

		var result = array.map(operator);

		for(int i = 0; i < data.length; i++) {
			logger.info("SMA  {}  {}", data[i], result[i]);
		}

		logger.info("STOP");
	}

}
