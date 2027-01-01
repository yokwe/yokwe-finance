package yokwe.finance.report.stats.list.operator;

import yokwe.finance.report.stats.list.DoubleList;

public final class Stats {
//	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();


	public static Covariance covariance(DoubleList left, DoubleList right) {
		var operator = new Covariance();
		operator.reduce(left, right);
		return operator;
	}

	public static double[] ema(EMA operator, DoubleList list) {
		return operator.map(list);
	}

	public static double geometricMean(DoubleList list) {
		var operator = new GeometricMean();
		return operator.reduce(list);
	}

	public static HV hv(HV operator, DoubleList list) {
		operator.reduce(list);
		return operator;
	}

	public static double mean(DoubleList list) {
		var operator = new Mean();
		return operator.reduce(list);
	}

	public static double ror_noReinvest(DoubleList priceList, DoubleList divList) {
		var operator = new ROR_NoReinvest();
		return operator.reduce(priceList, divList);
	}
	public static double[] ror_noReinvestMap(DoubleList priceList, DoubleList divList) {
		var operator = new ROR_NoReinvest();
		return operator.map(priceList, divList);
	}

	public static double ror_reinvest(DoubleList priceList, DoubleList divList) {
		var operator = new ROR_Reinvest();
		return operator.reduce(priceList, divList);
	}

	public static double rsi(RSI_Cutler operator, DoubleList list) {
		return operator.reduce(list);
	}
	public static double rsi(RSI_Wilder operator, DoubleList list) {
		return operator.reduce(list);
	}

	public static SD sd(DoubleList list) {
		var operator = new SD();
		operator.reduce(list);
		return operator;
	}

	public static double[] sma(SMA operator, DoubleList list) {
		return operator.map(list);
	}


	// Compound Annual Growth Rate
	public static double cagr(double beginningValue, double endingValue, int nMonth) {
		var a = endingValue / beginningValue;
		var b = 12 / (double)nMonth;
		var c = Math.pow(a, b);
		return c - 1.0;
	}

	//
	// XXXReturn
	//
	public static double compoundReturn(DoubleList list) {
		var operator = new CompoundReturn();
		return operator.reduce(list);
	}
	public static double simpleReturn(DoubleList list) {
		var operator = new SimpleReturn();
		return operator.reduce(list);
	}
	public static double logReturn(DoubleList list) {
		var operator = new LogReturn();
		return operator.reduce(list);
	}
}
