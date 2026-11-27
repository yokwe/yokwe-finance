package yokwe.finance.report.stats;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import yokwe.finance.data.provider.jpx.StorageJPX;
import yokwe.finance.data.type.DailyValue;
import yokwe.util.UnexpectedException;

public class WeeklyStockStats {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	// https://www.nomura.co.jp/terms/japan/hi/A02397.html
	public static final int DAY_IN_YEAR   = 250;
	public static final int WEEK_IN_YEAR  =  52;
	public static final int MONTH_IN_YEAR =  12;

	public static final int DURATION_1M =   4;
	public static final int DURATION_3M =  13;
	public static final int DURATION_6M =  26;
	public static final int DURATION_1Y =  52;
	public static final int DURATION_3Y = 156;
	public static final int DURATION_5Y = 260;


	public static void main(String[] args) {
		logger.info("START");

		var list = StorageJPX.StockCodeNameJPX.getList();
		for(var e: list) {
			var code      = e.stockCode;
			var priceList = StorageJPX.StockPriceOHLCV.getList(code).stream().map(o -> new DailyValue(o.date, o.close)).collect(Collectors.toList());
			var divList   = StorageJPX.StockDiv.getList(code);

			var stats = new WeeklyStockStats(code, priceList, divList);
			if (stats.hasValue()) {
				continue;
			}

//			logger.info("XX  {}  {}-{}  {}-{}", isinCode, stats.firstDate, stats.lastDate, priceList.getFirst().date, priceList.getLast().date);
		}

		logger.info("STOP");
	}


	public static WeeklyStockStats getInstance(String code, List<DailyValue> priceList, List<DailyValue> divList) {
		if (priceList.isEmpty()) {
			logger.warn("price is empty   {}", code);
			return null;
		}

		LocalDate[]  dateArray;
		double[]     priceArray;
		double[]     divArray;
		{
			// limit to last 10 years
			var dateStart = priceList.getLast().date.minusYears(10).minusWeeks(1);
			var dateSet   = priceList.stream().map(o -> o.date).filter(o -> o.isAfter(dateStart)).collect(Collectors.toSet());

			dateArray   = priceList.stream().filter(o -> dateSet.contains(o.date)).map(o -> o.date).toArray(LocalDate[]::new);
			priceArray  = priceList.stream().filter(o -> dateSet.contains(o.date)).mapToDouble(o -> o.value.doubleValue()).toArray();

			var divMap = divList.stream().collect(Collectors.toMap(o -> o.date, o -> o.value));
			divArray = Arrays.stream(dateArray).mapToDouble(o -> divMap.containsKey(o) ? divMap.get(o).doubleValue() : 0.0).toArray();
		}


		final int[] startIndexArray = getStartIndexArray(code, dateArray);

		// period is too short
		// period is not more than 4 weeks
		if (startIndexArray.length == 0) {
			// return null if duration is less than or equals 1
			logger.warn("Period is zero   {}  {}  {}..{}", code, startIndexArray.length,
					dateArray[0], dateArray[dateArray.length - 1]);
			return null;
		}
		if (startIndexArray.length <= DURATION_1M) {
			// return null if duration is less than or equals 1
			logger.warn("Period is short  {}  {}  {}..{}  {}..{}", code, startIndexArray.length,
					dateArray[0], dateArray[dateArray.length - 1],
					dateArray[startIndexArray[0]], dateArray[startIndexArray[startIndexArray.length - 1]]);
			return null;
		}

		var returnArray   = getReturnArray(priceArray);
		var rateOfReturns = getRateOfReturnArray(startIndexArray, priceArray, divArray);

		return new WeeklyStockStats(dateArray, priceArray, divArray, returnArray, startIndexArray, rateOfReturns);
	}

	protected static final int[] EMPTY_INT_ARRAY = new int[0];
	protected static int[]    getStartIndexArray(String code, LocalDate[] dateArray) {
		// special case  -  dateArray is empty
		if (dateArray.length < 5) {
			return EMPTY_INT_ARRAY;
		}

		int offset;
		{
			var lastDate = dateArray[dateArray.length - 1];
			var lastDateIndex = toDateIndex(lastDate);
			offset = 7 - (lastDateIndex % 7);
			//  0 => 7
			//  1 => 6
			//  6 => 1

			if (((toDateIndex(lastDate) + offset) % 7) != 0) {
				throw new UnexpectedException("Wrong offset");
			}
		}

		var list = new ArrayList<Integer>((dateArray.length / 5) + 1);

		{
			var lastWeek = -1;
			for(int i = 1; i < dateArray.length; i++) {
				var week = (toDateIndex(dateArray[i]) + offset) / 7;
				if (lastWeek != week) {
					// start of new week
					list.add(i);
					lastWeek = week;
				}
			}
			if (!list.isEmpty() && dateArray[1].getDayOfWeek() != DayOfWeek.MONDAY) {
				list.removeFirst();
			}
		}

		return list.isEmpty() ? EMPTY_INT_ARRAY : list.stream().mapToInt(o -> o).toArray();
	}
	protected static int toDateIndex(LocalDate date) {
		// date.getDayOfWeek().getValue() returns 1 for Monday and 7 for Sunday
		return date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR) * 7 + (date.getDayOfWeek().getValue() - 1);
	}


	protected static double[] getReturnArray(double[] priceArray) {
		var ret = new double[priceArray.length];

		ret[0] = 0;
		for(int i = 1; i < priceArray.length; i++) {
			double startValue = priceArray[i - 1];
			double endValue   = priceArray[i];
			ret[i] = (endValue / startValue) - 1;
		}
		return ret;
	}
	protected static double[] getRateOfReturnArray(int[] startIndexArray, double[] priceArray, double[] divArray) {
		List<Double> rorPriceList = new ArrayList<>(startIndexArray.length);

		for(int i = 1; i < startIndexArray.length; i++) {
			int startIndex       = startIndexArray[i - 1];
			int stopIndexPlusOne = startIndexArray[i];

			double startValue = priceArray[startIndex - 1];
			double endValue   = priceArray[stopIndexPlusOne - 1];
			double rorPrice   = (endValue / startValue) - 1;

			rorPriceList.add(rorPrice);
		}

		// reverse list. So first entry of list point to latest week
		Collections.reverse(rorPriceList);

		return rorPriceList.stream().mapToDouble(o -> o).toArray();
	}


	public final int          length;           // length of array
	public final LocalDate[]  dateArray;        // 日付
	public final double[]     priceArray;       // 基準価格
	public final double[]     divArray;         // 分配金
	public final double[]     returnArray;      // 日次リターン

	public final int          duration;         // duration in week
	public final LocalDate    firstDate;        // logical first date
	public final LocalDate    lastDate;         // logical last date

	public final int[]        startIndexArray;  // array of startIndex
	                                            // startIndexArray[0] is startIndex of first week
	                                            // startIndexArray[1] is startIndex of second week also stopIndexPlusOne of first week
	                                            // startIndexArray[startIndexArray.length - 2] is startIndex of last week
	                                            // startIndexArray[startIndexArray.length - 1] is stopIndexPlusOne of week month

	public final int          startIndex;       // startIndex for firstDate
	public final int          stopIndexPlusOne; // stopIndexPlusOne for lastDate

	public final double[]     rorArray;    // rorArray.length == duration

	public WeeklyStockStats(String code, List<DailyValue> priceList, List<DailyValue> divList) {
		LocalDate[]  dateArray        = null;
		double[]     priceArray       = null;
		double[]     divArray         = null;
		double[]     returnArray      = null;
		int[]        startIndexArray  = null;
		double[]     rorArray         = null;

		Set<LocalDate> dateSet;
		{

			if (priceList.isEmpty()) {
				dateArray = new LocalDate[0];
			} else {
				// limit to last 10 years
				var dateStart = priceList.getLast().date.minusYears(10).minusWeeks(1);
				dateArray = priceList.stream().map(o -> o.date).filter(o -> o.isAfter(dateStart)).toArray(LocalDate[]::new);
			}
			dateSet = Arrays.stream(dateArray).collect(Collectors.toSet());
		}

		startIndexArray = getStartIndexArray(code, dateArray);

		// period is too short
		// period is not more than 4 weeks
		if (DURATION_1M < startIndexArray.length) {
			priceArray = priceList.stream().filter(o -> dateSet.contains(o.date)).mapToDouble(o -> o.value.doubleValue()).toArray();
			{
				var divMap = divList.stream().collect(Collectors.toMap(o -> o.date, o -> o.value));
				divArray = Arrays.stream(dateArray).mapToDouble(o -> divMap.containsKey(o) ? divMap.get(o).doubleValue() : 0.0).toArray();
			}

			returnArray = getReturnArray(priceArray);
			rorArray    = getRateOfReturnArray(startIndexArray, priceArray, divArray);
		} else {
			if (startIndexArray.length == 0) {
				logger.warn("startIndexArray is empty  {}  {}", code, dateArray.length);
			} else {
				logger.warn("startIndexArray is short  {}  {}  {}..{}", code, startIndexArray.length,
					dateArray[0], dateArray[dateArray.length - 1]);
			}
			startIndexArray = null;
		}

		// set final fields
		this.length            = dateArray.length;
		this.dateArray         = dateArray;
		this.priceArray        = priceArray;
		this.divArray          = divArray;
		this.returnArray       = returnArray;

		this.duration          = (startIndexArray == null) ? 0 : startIndexArray.length;
		this.firstDate         = (startIndexArray == null) ? null : dateArray[startIndexArray[0]];
		this.lastDate          = (startIndexArray == null) ? null : dateArray[startIndexArray[startIndexArray.length - 1]];

		this.startIndexArray   = startIndexArray;
		this.startIndex        = (startIndexArray == null) ? 0 : startIndexArray[0];
		this.stopIndexPlusOne  = (startIndexArray == null) ? 0 : startIndexArray[startIndexArray.length - 1];

		this.rorArray          = rorArray;
	}

	protected WeeklyStockStats(
		LocalDate[] dateArray, double[] priceArray, double[] divArray, double[] returnArray,
		int startIndexArray[],
		double[] rorPriceArray) {
		this.length            = dateArray.length;
		this.dateArray         = dateArray;
		this.priceArray        = priceArray;
		this.divArray          = divArray;
		this.returnArray       = returnArray;

		this.duration          = startIndexArray.length;
		this.firstDate         = dateArray[startIndexArray[0]];
		this.lastDate          = dateArray[startIndexArray[startIndexArray.length - 1]];

		this.startIndexArray   = startIndexArray;
		this.startIndex        = startIndexArray[0];
		this.stopIndexPlusOne  = startIndexArray[startIndexArray.length - 1];

		this.rorArray          = rorPriceArray;
	}

	public boolean hasValue() {
		return startIndexArray != null;
	}

	public boolean contains(int nWeek, int nOffset) {
		if (nWeek <= 0 || nOffset < 0) {
			logger.error("Unexpected value");
			logger.error("  nWeek    {}", nWeek);
			logger.error("  nOffset  {}", nOffset);
			throw new UnexpectedException("Unexpected value");
		}
		return (nWeek + nOffset) <= duration;
	}

	public LocalDate startDate(int nWeek, int nOffset) {
		// sanity check
		checkWeekOffset(nWeek, nOffset);

		final int startIndex = getStartIndex(nWeek, nOffset);
		return dateArray[startIndex];
	}

	public LocalDate stopDate(int nWeek, int nOffset) {
		// sanity check
		checkWeekOffset(nWeek, nOffset);

		var stopIndexPlusOne = getStopIndexPlusOne(nWeek, nOffset);
		return dateArray[stopIndexPlusOne - 1];
	}

	public double rateOfReturn(int nWeek, int nOffset) {
		// sanity check
		checkWeekOffset(nWeek, nOffset);

		// calculate rate of return using weekly data
		double value = 1.0;
		for(int i = 0; i < nWeek; i++) {
			value *= (1 + rorArray[nOffset + i]);
		}
		return Math.pow(value, (double)WEEK_IN_YEAR / nWeek) - 1; // convert from weekly value to yearly value
	}

	public double dividend(int nWeek, int nOffset) {
		// sanity check
		checkWeekOffset(nWeek, nOffset);
		var startIndex       = getStartIndex(nWeek, nOffset);
		var stopIndexPlusOne = getStopIndexPlusOne(nWeek, nOffset);

		return Arrays.stream(divArray, startIndex, stopIndexPlusOne).sum();
	}

	public double yield(int nWeek, int nOffset) {
		// sanity check
		checkWeekOffset(nWeek, nOffset);

//		var startIndex       = getStartIndex(nWeek, nOffset);
		var stopIndexPlusOne = getStopIndexPlusOne(nWeek, nOffset);

		double endPrice = priceArray[stopIndexPlusOne - 1];
		double dividend = dividend(nWeek, nOffset);
		return (dividend / endPrice) * WEEK_IN_YEAR / nWeek; // calculate annual yield
	}

	public LocalDate[] dateArray(int nWeek, int nOffset) {
		return copyOfRange(nWeek, nOffset, dateArray);
	}
	public double[] priceArray(int nWeek, int nOffset) {
		return copyOfRange(nWeek, nOffset, priceArray);
	}
	public double[] divArray(int nWeek, int nOffset) {
		return copyOfRange(nWeek, nOffset, divArray);
	}
	public double[] returnArray(int nWeek, int nOffset) {
		return copyOfRange(nWeek, nOffset, returnArray);
	}

	protected void checkWeekOffset(int nWeek, int nOffset) {
		if (nWeek <= 0 || nOffset < 0 || duration < (nWeek + nOffset)) {
			logger.error("Unexpected value");
			logger.error("  nWeek     {}", nWeek);
			logger.error("  nOffset   {}", nOffset);
			logger.error("  duration  {}", duration);
			throw new UnexpectedException("Unexpected value");
		}
	}
	protected int getStartIndex(int nWeek, int nOffset) {
		return startIndexArray[startIndexArray.length - 1 - nWeek - nOffset];
	}
	protected int getStopIndexPlusOne(int nWeek, int nOffset) {
		return startIndexArray[startIndexArray.length - 1 - nOffset];
	}

	protected <T> T[] copyOfRange(int nWeek, int nOffset, T[] array) {
		// sanity check
		checkWeekOffset(nWeek, nOffset);

		var startIndex       = getStartIndex(nWeek, nOffset);
		var stopIndexPlusOne = getStopIndexPlusOne(nWeek, nOffset);

		return Arrays.copyOfRange(array, startIndex, stopIndexPlusOne);
	}
	protected double[] copyOfRange(int nWeek, int nOffset, double[] array) {
		// sanity check
		checkWeekOffset(nWeek, nOffset);

		var startIndex       = getStartIndex(nWeek, nOffset);
		var stopIndexPlusOne = getStopIndexPlusOne(nWeek, nOffset);

		return Arrays.copyOfRange(array, startIndex, stopIndexPlusOne);
	}

}
