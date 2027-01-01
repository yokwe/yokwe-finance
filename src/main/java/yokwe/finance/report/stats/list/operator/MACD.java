package yokwe.finance.report.stats.list.operator;

import yokwe.finance.report.stats.list.operator.Operators.ReduceOperator;
import yokwe.util.UnexpectedException;

public class MACD implements ReduceOperator {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static final int    PERIOD_A      = 26;
	public static final int    PERIOD_B      = 12;
	public static final int    PERIOD_SIGNAL = 9;

	public MACD() {
		this(PERIOD_A, PERIOD_B, PERIOD_SIGNAL);
	}

	public MACD(int periodA, int periodB, int periodSignal) {
		emaA   = EMA.fromDays(periodA);
		emaB   = EMA.fromDays(periodB);
		signal = new SMA(periodSignal);
	}

	private EMA emaA;
	private EMA emaB;
	private SMA signal;

	private double lastValue     = Double.NaN;
	private double lastSignal    = Double.NaN;
	private double lastHistogram = Double.NaN;

	public double getValue() {
		return lastValue;
	}
	public double getSignal() {
		return lastSignal;
	}
	public double getHistogram() {
		return lastHistogram;
	}


	@Override
	public double getAsDouble() {
		return getValue();
	}
	@Override
	public void accept(double value) {
		// sanity check
		if (Double.isInfinite(value)) {
			logger.error("value is infinite");
			logger.error("  value {}", Double.toString(value));
			throw new UnexpectedException("value is infinite");
		}

		lastValue = emaB.applyAsDouble(value) - emaA.applyAsDouble(value);
		lastSignal = signal.applyAsDouble(lastValue);
		lastHistogram = lastValue - lastSignal;
	}
}
