package yokwe.finance.report.stats.list.operator;

import yokwe.finance.report.stats.list.operator.Operators.ReduceOperator;
import yokwe.util.UnexpectedException;

//
// return historical volatility
//
public final class HV implements ReduceOperator {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static final double CONFIDENCE_95_PERCENT = 1.65;
	public static final double CONFIDENCE_99_PERCENT = 2.33;

	public static final int TIME_HORIZON_DAY     =   1;
	public static final int TIME_HORIZON_WEEK    =   5;
	public static final int TIME_HORIZON_MONTH   =  21;
	public static final int TIME_HORIZON_YEAR    = 252;

	public static final double DEFAULT_ALPHA   = 0.06; // 1 - 0.94

	public static HV fromAlpah(double alpha) {
		return new HV(alpha);
	}

	private final EMA ema;
	private double emaResult = Double.NaN;

	private boolean firstTime    = true;
	private double  lastLogValue = 0;

	public HV() {
		this(DEFAULT_ALPHA);
	}
	private HV(double alpha) {
		ema = EMA.fromAlpha(alpha);
	}

	public double getVaR(double confidence, int timeHorizon) {
		return getAsDouble() * confidence * Math.sqrt(timeHorizon);
	}
	public double getVaR95(int timeHorizon) {
		return getVaR(CONFIDENCE_95_PERCENT, timeHorizon);
	}
	public double getVaR99(int timeHorizon) {
		return getVaR(CONFIDENCE_99_PERCENT, timeHorizon);
	}

	@Override
	public void accept(double value) {
		// sanity check
		if (Double.isInfinite(value)) {
			logger.error("value is infinite");
			logger.error("  value {}", Double.toString(value));
			throw new UnexpectedException("value is infinite");
		}

		double logValue = Math.log(value);

		if (firstTime) {
			// skip first data
			firstTime = false;
		} else {
			double change = logValue - lastLogValue;
			emaResult = ema.applyAsDouble(change * change);
		}

		// update for next iteration
		lastLogValue = logValue;
	}

	@Override
	public double getAsDouble() {
		return Math.sqrt(emaResult);
	}
}
