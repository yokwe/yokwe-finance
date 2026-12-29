package yokwe.finance.report.stats.subArray;

public final class AnnualReturn {
	// From Beginning and Ending Values
	//   Compound Annual Growth Rate
	//   https://www.investopedia.com/terms/c/cagr.asp
	public static double cagr(double startValue, double endValue, double years) {
		return Math.pow((endValue / startValue), 1.0 / years) - 1.0;
	}

	// From Individual Annual Returns
	//   Annualized Total Return
	//   https://www.investopedia.com/terms/a/annualized-total-return.asp
	public double annual(double[] ror) {
		var array = new SubArray(ror);
		return Stats.compoundReturn(array);
	}

	public static class Month {
		public static final int MONTH_IN_YEAR =  12;

		public double getValue(double ror) {
			return Math.pow((1.0 + ror), MONTH_IN_YEAR) - 1.0;
		}
		public double getValue(double[] ror) {
			var array = new SubArray(ror);
			var result = Stats.compoundReturn(array);
			return getValue(result);
		}
	}

	public static class Week {
		public static final int WEEK_IN_YEAR  =  52;

		public double getValue(double ror) {
			return Math.pow((1.0 + ror), WEEK_IN_YEAR) - 1.0;
		}
		public double getValue(double[] ror) {
			var array = new SubArray(ror);
			var result = Stats.compoundReturn(array);
			return getValue(result);
		}
	}

	public static class Day {
		public static final int DAY_IN_YEAR   = 365;

		public double getValue(double ror) {
			return Math.pow((1.0 + ror), DAY_IN_YEAR) - 1.0;
		}
		public double getValue(double[] ror) {
			var array = new SubArray(ror);
			var result = Stats.compoundReturn(array);
			return getValue(result);
		}
	}


}
