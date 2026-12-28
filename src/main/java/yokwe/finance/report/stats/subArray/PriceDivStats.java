package yokwe.finance.report.stats.subArray;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import yokwe.finance.data.type.DailyValue;
import yokwe.finance.report.stats.subArray.operator.RSI_Cutler;
import yokwe.finance.report.stats.subArray.operator.RSI_Wilder;
import yokwe.finance.stock.jp.StorageStockJP;

public class PriceDivStats {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	protected final String           code;
	protected final DateRange        dateRange;
	protected final SubArray         priceArray;
	protected final List<DailyValue> divList;   // for divCount and divValue
	protected final SubArray         divArray;  // for rate of return


	public PriceDivStats(String code, List<DailyValue> priceList, List<DailyValue> divList) {
		this.code       = code;

		var dateArray   = priceList.stream().map(o -> o.date).toArray(LocalDate[]::new);
		var priceArray  = priceList.stream().mapToDouble(o -> o.value.doubleValue()).toArray();

		this.dateRange  = new DateRange(dateArray);
		this.priceArray = new SubArray(priceArray, dateRange.arrayRange);
		this.divList    = divList;

		var divMap     = this.divList.stream().collect(Collectors.toMap(o -> o.date, o -> o.value));
		var divArray   = Arrays.asList(dateArray).stream().mapToDouble(o -> divMap.containsKey(o) ? divMap.get(o).doubleValue() : 0).toArray();
		this.divArray  = new SubArray(divArray, dateRange.arrayRange);
	}

	@Override
	public String toString() {
		return "{%s  %s}".formatted(code, dateRange.toString());
	}

	public String code() {
		return code;
	}

	public DateRange dateRange() {
		return dateRange;
	}

	public SubArray priceArray() {
		return priceArray;
	}

	public ArrayRange arrayRange(Range range) {
		return dateRange.getArrayRange(range.duration, range.offset);
	}

	//
	// dateRange
	//
	public DateArray dateArray(Range range) {
		return dateRange.getDateArray(range);
	}


	//
	// priceArray
	//
	public SubArray priceArray(Range range) {
		var arrayRange = arrayRange(range);
		return priceArray(arrayRange);
	}
	public SubArray priceArray(ArrayRange range) {
		return priceArray.subArray(range);
	}


	//
	// divCount
	//
	public int divCount(Range range) {
		var arrayRange = arrayRange(range);
		return divCount(arrayRange);
	}
	public int divCount(ArrayRange range) {
		var subArray = dateRange.dateArray.subArray(range);
		var fromDate = subArray.getStart().minusDays(7);
		var toDate   = subArray.getStopPlusOne();

		return (int)divList.stream().filter(o -> between(o.date, fromDate, toDate)).count();
	}


	//
	// divRange
	//
	public double divValue(Range range) {
		var arrayRange = arrayRange(range);
		return divValue(arrayRange);
	}
	public double divValue(ArrayRange range) {
		var subArray  = dateRange.dateArray.subArray(range);
		var fromDate = subArray.getStart().minusDays(7);
		var toDate   = subArray.getStopPlusOne();

		var sum = divList.stream().filter(o -> between(o.date, fromDate, toDate)).map(o -> o.value).reduce(BigDecimal.ZERO, BigDecimal::add);
		return sum.doubleValue();
	}
	private static final boolean between(LocalDate date, LocalDate fromDate, LocalDate toDate) { // fromDate is inclusive toDate is exclusive
		return !date.isBefore(fromDate) && date.isBefore(toDate);
	}


	//
	// ror_noReinvest
	//
	public double ror_noReinvest(Range range) {
		var arrayRange = arrayRange(range);
		return ror_noReinvest(arrayRange);
	}
	public double ror_noReinvest(ArrayRange range) {
		return Stats.ror_noReinvest(priceArray.subArray(range), divArray.subArray(range));
	}


	//
	// ror_reinvest
	//
	public double ror_reinvest(Range range) {
		var arrayRange = arrayRange(range);
		return ror_reinvest(arrayRange);
	}
	public double ror_reinvest(ArrayRange range) {
		return Stats.ror_reinvest(priceArray.subArray(range), divArray.subArray(range));
	}


	public static void main(String[] args) {
		logger.info("START");
		test();
		logger.info("STOP");
	}
	private static void test() {
		var stockCode = "13050";

		var stockInfo = StorageStockJP.StockInfoJP.getList().stream().filter(o -> o.stockCode.equals(stockCode)).findAny().get();
		logger.info("{}  {}  {}", stockInfo.stockCode, stockInfo.isinCode, stockInfo.name);

		var priceList = StorageStockJP.StockPrice.getList(stockCode).stream().map(o -> new DailyValue(o.date, o.price)).toList();
		var divList   = StorageStockJP.StockDiv.getList(stockCode);

//		priceList.removeIf(o -> o.date.isAfter(LocalDate.of(2026, 12, 23)));

		var stats = new PriceDivStats(stockCode, priceList, divList);
		logger.info("stats  {}", stats);

		var range = new Range(12, 0);

		var dateArray  = stats.dateArray(range);
		var priceArray = stats.priceArray(range);
		logger.info("dateArray   {}", dateArray.toString());
//		logger.info("dateArray   {}", dateArray.toStringArray());
		logger.info("first       {}  {}", dateArray.getStart(), priceArray.getStart());
		logger.info("lastPlusOne {}  {}", dateArray.getStopPlusOne(), priceArray.getStopPlusOne());
		logger.info("count       {}", Stats.count(priceArray));
		logger.info("sum         {}", Stats.sum(priceArray));

		logger.info("rsi         {}", String.format("%.2f", Stats.rsi(priceArray, new RSI_Wilder(14))));
		logger.info("rsi         {}", String.format("%.2f", Stats.rsi(priceArray, new RSI_Wilder(7))));
		logger.info("rsi         {}", String.format("%.2f", Stats.rsi(priceArray, new RSI_Cutler(14))));
	}
}
