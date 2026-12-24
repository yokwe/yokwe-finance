package yokwe.finance.report.stats.subArray.operator;

import yokwe.finance.report.stats.subArray.Operators.MapOperator;
import yokwe.util.UnexpectedException;

public class RSI_Cutler implements MapOperator {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static final int    DEFAULT_SIZE = 14;
	public static final double UNKNOWN_RSI  = -1;

	private final   int    size;
	private final   SMA    gain;
	private final   SMA    loss;

	private int    count     = 0;
	private double lastValue = 0;
	private double rsi       = Double.NaN;

	public RSI_Cutler() {
		this(DEFAULT_SIZE);
	}
	public RSI_Cutler(int size_) {
		size  = size_;

		gain = new SMA(size);
		loss = new SMA(size);
	}

	@Override
	public double applyAsDouble(double value) {
		// sanity check
		if (Double.isInfinite(value)) {
			logger.error("value is infinite");
			logger.error("  value {}", Double.toString(value));
			throw new UnexpectedException("value is infinite");
		}

		var change     = (count == 0) ? 0 : value - lastValue;
		var changeGain = (0 < change) ? change : 0;
		var changeLoss = (change < 0) ? -change : 0;

		var avgGain = gain.applyAsDouble(changeGain);
		var avgLoss = loss.applyAsDouble(changeLoss);

		double top = avgGain * 100;
		double bottom = avgGain + avgLoss;
		// avoid divide by zero
		rsi = (bottom == 0) ? UNKNOWN_RSI : top / bottom;

		// update for next iteration
		lastValue = value;
		count++;

		return rsi;
	}
}
