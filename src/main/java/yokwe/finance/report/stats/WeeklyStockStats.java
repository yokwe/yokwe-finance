package yokwe.finance.report.stats;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import yokwe.finance.data.type.DailyValue;
import yokwe.finance.report.stats.doublearray.ArrayIndex;
import yokwe.finance.report.stats.doublearray.DateArray;
import yokwe.finance.report.stats.doublearray.DoubleArray;
import yokwe.finance.report.stats.doublearray.SimpleReturn;
import yokwe.finance.stock.jp.StorageStockJP;
import yokwe.util.UnexpectedException;

public class WeeklyStockStats {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();


	public static void main(String[] args) {
		logger.info("START");

		var stockInfoMap = StorageStockJP.StockInfoJP.getList().stream().collect(Collectors.toMap(o -> o.stockCode, Function.identity()));

		var code  = "13010";
		var nWeek = 52;
		var nOffset = 0;


		var stockInfo = stockInfoMap.get(code);
		logger.info("{}  {}", stockInfo.stockCode, stockInfo.name);

		var priceList = StorageStockJP.PriceHistoryDayCSV.getList(code).stream().map(o -> new DailyValue(o.date, o.close)).collect(Collectors.toList());
		var divList   = StorageStockJP.StockDiv.getList(code);

		// limit to last 10 years
		var dateStart = LocalDate.now().minusYears(10).minusWeeks(2); // inclusive
		var dateStop  = LocalDate.of(2099, 1, 1);                     // inclusive
		priceList.removeIf(o -> o.date.isBefore(dateStart) || o.date.isAfter(dateStop));
		divList.  removeIf(o -> o.date.isBefore(dateStart) || o.date.isAfter(dateStop));

		logger.info("priceList  {}  {}", priceList.getFirst(), priceList.getLast());

		var stats = WeeklyStockStats.getInstance(code, priceList, divList);

		logger.info("startIndex  {}  {}  {}", stats.firstDate, stats.lastDate, stats.startIndexArray.length);


		if (stats.contains(nWeek)) {
			var arrayIndex = stats.getArrayIndex(nWeek, nOffset);
			var dateArray = stats.dateArray(arrayIndex);
			var priceArray = stats.priceArray(arrayIndex);
			var divArray   = stats.divArray(arrayIndex);

			logger.info("nWeek  {}  nOffset  {}", nWeek, nOffset);
			logger.info("dateArray   {}", dateArray);
			logger.info("priceArray  {}", priceArray);

			var firstPrice = priceArray.getFirst();
			var lastPrice = priceArray.getLast();

			var divValue   = stats.divValue(arrayIndex);
			var divCount   = stats.divCount(arrayIndex);
			logger.info("div  {}  {}", divCount, divValue);

			logger.info("rsiC {}","%.2f".formatted(priceArray.rsiCutler(14)));
			logger.info("rsiW {}","%.2f".formatted(priceArray.rsiWilder(14)));

			var simpleReturn = new DoubleArray(priceArray.simpleReturnArray());
			logger.info("sd   {}", "%.2f".formatted(simpleReturn.sd().standardDeviation() * 100));
			logger.info("hv   {}", "%.2f".formatted(priceArray.hv().getAsDouble() * 100));


			logger.info("ror   {}", "%.2f".formatted(SimpleReturn.getValue(firstPrice, lastPrice) * 100));
			logger.info("ror   {}", "%.2f".formatted(SimpleReturn.getValue(firstPrice,  DoubleArray.rorNoReinvest(priceArray, divArray)) * 100));


		}


		logger.info("STOP");
	}


	// https://www.nomura.co.jp/terms/japan/hi/A02397.html
//	public static final int DAY_IN_YEAR   = 250;
	public static final int WEEK_IN_YEAR  =  52;
	public static final int MONTH_IN_YEAR =  12;

	public static WeeklyStockStats getInstance(String code, List<DailyValue> priceList, List<DailyValue> divList) {
		if (priceList.isEmpty()) {
			logger.warn("price is empty   {}", code);
			return null;
		}

		LocalDate[]  dateArray;
		double[]     priceArray;
		double[]     divArray;
		DailyValue[] divDailyValueArray;

		{
			var newPriceList = new ArrayList<DailyValue>(priceList);
			// add dummy data for last stopIndexPlusOne -- NEED THIS
			var lastPrice = newPriceList.getLast();
			newPriceList.add(new DailyValue(lastPrice.date.plusDays(1), BigDecimal.ONE.negate()));

			dateArray   = newPriceList.stream().map(o -> o.date).toArray(LocalDate[]::new);
			priceArray  = newPriceList.stream().mapToDouble(o -> o.value.doubleValue()).toArray();

			var divMap = divList.stream().collect(Collectors.toMap(o -> o.date, o -> o.value));
			divArray     = Arrays.stream(dateArray).mapToDouble(o -> divMap.containsKey(o) ? divMap.get(o).doubleValue() : 0.0).toArray();

			divDailyValueArray = divList.stream().toArray(DailyValue[]::new);
		}


		final int[] startIndexArray = getStartIndexArray(code, dateArray);
		if (startIndexArray.length == 0) {
			// return null if duration is less than or equals 1
			logger.warn("Period is zero   {}  {}  {}..{}", code, startIndexArray.length,
					dateArray[0], dateArray[dateArray.length - 1]);
			return null;
		}
		if (startIndexArray.length < 5) {
			// return null if duration is less than 5
			logger.warn("Period is short  {}  {}  {}..{}  {}..{}", code, startIndexArray.length,
					dateArray[0], dateArray[dateArray.length - 1],
					dateArray[startIndexArray[0]], dateArray[startIndexArray[startIndexArray.length - 1]]);
			return null;
		}

		return new WeeklyStockStats(code, startIndexArray, dateArray, priceArray, divArray, divDailyValueArray);
	}

	protected static int[] getStartIndexArray(String code, LocalDate[] dateArray) {
		// special case  -  dateArray is empty
		if (dateArray.length < 14) {
			return new int[0];
		}

		var lastDate = dateArray[dateArray.length - 1];
		var lastWeekNumber = -1;

		var list = new ArrayList<Integer>((dateArray.length / 5) + 1);
		for(int i = 1; i < dateArray.length; i++) {
			var date = dateArray[i];
			int days = (int)ChronoUnit.DAYS.between(date, lastDate) + 6;
			var weekNumber = days / 7;

			if (lastWeekNumber != weekNumber) {
				// start of new week
				list.add(i);
				lastWeekNumber = weekNumber;
			}
		}

		var ret = list.stream().mapToInt(o -> o).toArray();
		return ret;
	}


	public final String       code;

	public final int[]        startIndexArray;  // array of startIndex
											    // startIndexArray[0] is startIndex() of first week
											    // startIndexArray[1] is startIndex() of second week also stopIndex() of first week
											    // startIndexArray[startIndexArray.length - 2] is startIndex() of last week
											    // startIndexArray[startIndexArray.length - 1] is stopIndexPlusOne() of last week
	public final LocalDate[]  dateArray;        // 日付
	public final double[]     priceArray;       // 基準価格
	public final double[]     divArray;         // 分配金

	public final DailyValue[] divDailyValueArray;     // for dividendCount;

	public final int          startIndex;       // startIndex for firstDate
	public final int          stopIndexPlusOne; // stopIndexPlusOne for lastDate
	public final LocalDate    firstDate;        // logical first date
	public final LocalDate    lastDate;         // logical last date

	public final int          length;           // length of array
	public final int          duration;         // length of startIndexArray  duration in week

	public final double[]     rorDailyArray;    // dailyReturnArray.length == length  日次リターン
	public final double[]     rorWeeklyArray;   // rorArray.length == duration        週次リターン

	protected WeeklyStockStats(
		String code, int startIndexArray[], LocalDate[] dateArray, double[] priceArray, double[] divArray, DailyValue[] divDailyValueArray) {
		this.code               = code;
		this.startIndexArray    = startIndexArray;
		this.dateArray          = dateArray;
		this.priceArray         = priceArray;
		this.divArray           = divArray;
		this.divDailyValueArray = divDailyValueArray;

		this.startIndex         = startIndexArray[0];
		this.stopIndexPlusOne   = startIndexArray[startIndexArray.length - 1];
		this.firstDate          = dateArray[startIndex];
		this.lastDate           = dateArray[stopIndexPlusOne];

		this.length             = stopIndexPlusOne - startIndex + 1;
		this.duration           = startIndexArray.length;

		// rorDailayArray
//		{
//			this.rorDailyArray = new double[length];
//			for(int i = 1; i < rorDailyArray.length; i++) {
//				var startValue = priceArray[startIndex + i - 1]; // previous
//				var stopValue  = priceArray[startIndex + i - 0]; // current
//
//				this.rorDailyArray[i] = (stopValue / startValue) - 1;
//			}
//		}
		rorDailyArray = null;

		// rorWeeklyArray
//		{
//			var length = startIndexArray.length;
//			this.rorWeeklyArray = new double[length];
//			for(int i = 1; i < rorWeeklyArray.length; i++) {
//				var startIndex = startIndexArray[i - 1]; // previous
//				var stopIndex  = startIndexArray[i - 0]; // current
//
//				var startValue = priceArray[startIndex];
//				var stopValue  = priceArray[stopIndex];
//				this.rorWeeklyArray[i] = (stopValue / startValue) - 1;
//			}
//		}
		rorWeeklyArray = null;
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
	public boolean contains(int nWeek) {
		return contains(nWeek, 0);
	}

	public ArrayIndex getArrayIndex(int nWeek, int nOffset) {
		// sanity check
		checkWeekOffset(nWeek, nOffset);

		var startIndex       = getStartIndex(nWeek, nOffset);
		var stopIndexPlusOne = getStopIndexPlusOne (nWeek, nOffset);
		return new ArrayIndex(startIndex, stopIndexPlusOne);
	}
	public ArrayIndex getArrayIndex(int nWeek) {
		return getArrayIndex(nWeek, 0);
	}


	public LocalDate startDate(int nWeek, int nOffset) {
		var array = dateArray(nWeek, nOffset);
		return array.getFirst();
	}

	public LocalDate stopDate(int nWeek, int nOffset) {
		var array = dateArray(nWeek, nOffset);
		return array.getLast();
	}

	public DateArray dateArray(int nWeek, int nOffset) {
		return new DateArray(dateArray, getArrayIndex(nWeek, nOffset));
	}
	public DoubleArray priceArray(int nWeek, int nOffset) {
		return new DoubleArray(priceArray, getArrayIndex(nWeek, nOffset));
	}
	public DoubleArray divArray(int nWeek, int nOffset) {
		return new DoubleArray(divArray, getArrayIndex(nWeek, nOffset));
	}
	//
	public DateArray dateArray(ArrayIndex arrayIndex) {
		return new DateArray(dateArray, arrayIndex);
	}
	public DoubleArray priceArray(ArrayIndex arrayIndex) {
		return new DoubleArray(priceArray, arrayIndex);
	}
	public DoubleArray divArray(ArrayIndex arrayIndex) {
		return new DoubleArray(divArray, arrayIndex);
	}


	//
	// dividend
	//
	public List<DailyValue> divDailyValueList(ArrayIndex arrayIndex) {
		var dateArray = dateArray(arrayIndex);
		var startDate = dateArray.getFirst().minusDays(7); // avoid effect of holiday and week end for dividend pay date
		var stopDate  = dateArray.getLast();
		var list = Arrays.stream(divDailyValueArray).filter(o -> !o.date.isBefore(startDate) && o.date.isBefore(stopDate)).toList();
		return list;
	}
	public double divValue(ArrayIndex arrayIndex) {
		var list = divDailyValueList(arrayIndex);
		return list.stream().mapToDouble(o -> o.value.doubleValue()).sum();
	}
	public int divCount(ArrayIndex arrayIndex) {
		var list = divDailyValueList(arrayIndex);
		return list.size();
	}

	//
	// dateArray  priceArray  divArray
	//
//	public double yield(int nWeek, int nOffset) {
//		// sanity check
//		checkWeekOffset(nWeek, nOffset);
//
////		var startIndex = getStartIndex(nWeek, nOffset); // exclusive
//		var stopIndex  = getStopIndex(nWeek, nOffset);  // inclusive
//
//		var endPrice = priceArray[stopIndex - 1];
//		var dividend = dividend(nWeek, nOffset);
//
//		return (dividend / endPrice) * WEEK_IN_YEAR / nWeek; // calculate annual yield
//	}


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

}
