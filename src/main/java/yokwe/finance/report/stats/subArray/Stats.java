package yokwe.finance.report.stats.subArray;

import yokwe.finance.report.stats.subArray.operator.CompoundReturn;
import yokwe.finance.report.stats.subArray.operator.Correlation;
import yokwe.finance.report.stats.subArray.operator.Count;
import yokwe.finance.report.stats.subArray.operator.Covariance;
import yokwe.finance.report.stats.subArray.operator.EMA;
import yokwe.finance.report.stats.subArray.operator.GeometricMean;
import yokwe.finance.report.stats.subArray.operator.HV;
import yokwe.finance.report.stats.subArray.operator.LogReturn;
import yokwe.finance.report.stats.subArray.operator.Mean;
import yokwe.finance.report.stats.subArray.operator.ROR_NoReinvest;
import yokwe.finance.report.stats.subArray.operator.ROR_Reinvest;
import yokwe.finance.report.stats.subArray.operator.RSI_Cutler;
import yokwe.finance.report.stats.subArray.operator.RSI_Wilder;
import yokwe.finance.report.stats.subArray.operator.SD;
import yokwe.finance.report.stats.subArray.operator.SMA;
import yokwe.finance.report.stats.subArray.operator.SimpleReturn;
import yokwe.finance.report.stats.subArray.operator.Sum;

public final class Stats {

	public static double correlation(SubArray left, SubArray right) {
		var operator = new Correlation();
		return SubArray.reduce2(operator, left, right);
	}

	public static int count(SubArray array) {
		var operator = new Count();
		array.reduce(operator);
		return operator.getAsInt();
	}
	public static int count(DateArray array) {
		return array.arrayRange.length;
	}

	public static Covariance covariance(SubArray left, SubArray right) {
		var operator = new Covariance();
		SubArray.reduce2(operator, left, right);
		return operator;
	}

	public static double[] ema(SubArray array, EMA operator) {
		return array.map(operator);
	}

	public static double geometricMean(SubArray array) {
		var operator = new GeometricMean();
		return array.reduce(operator);
	}

	public static HV hv(SubArray array, HV operator) {
		array.reduce(operator);
		return operator;
	}

	public static double mean(SubArray array) {
		var operator = new Mean();
		return array.reduce(operator);
	}

	public static double ror_noReinvest(SubArray priceArray, SubArray divArray) {
		var operator = new ROR_NoReinvest();
		return SubArray.reduce2(operator, priceArray, divArray);
	}
	public static double[] ror_noReinvestMap(SubArray priceArray, SubArray divArray) {
		var operator = new ROR_NoReinvest();
		return SubArray.map2(operator, priceArray, divArray);
	}


	public static double ror_reinvest(SubArray priceArray, SubArray divArray) {
		var operator = new ROR_Reinvest();
		return SubArray.reduce2(operator, priceArray, divArray);
	}

	public static double rsi(SubArray array, RSI_Cutler operator) {
		return array.reduce(operator);
	}

	public static double rsi(SubArray array, RSI_Wilder operator) {
		return array.reduce(operator);
	}

	public static SD sd(SubArray array) {
		var operator = new SD();
		array.reduce(operator);
		return operator;
	}

	public static double[] sma(SubArray array, SMA operator) {
		return array.map(operator);
	}

	public static double sum(SubArray array) {
		var operator = new Sum();
		return array.reduce(operator);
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
	public static double simpleReturn(SubArray array) {
		var operator = new SimpleReturn();
		return array.reduce(operator);
	}
	public static double compoundReturn (SubArray array) {
		var operator = new CompoundReturn();
		return array.reduce(operator);
	}
	public static double logReturn(SubArray array) {
		var operator = new LogReturn();
		return array.reduce(operator);
	}

}
