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

public class StatsForPriceDiv {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public final String           code;
	public final DateRange        dateRange;
	public final SubArray         priceArray;
	public final List<DailyValue> divList;   // for divCount and divValue
	public final SubArray         divArray;  // for rate of return


	public StatsForPriceDiv(String code, List<DailyValue> priceList, List<DailyValue> divList) {
		this.code       = code;

		// add dummy data for stopIndexPlusOne
//		var newPriceList = new ArrayList<DailyValue>(priceList);
//		var lastEntry = newPriceList.getLast();
//		newPriceList.add(new DailyValue(lastEntry.date.plusDays(1), BigDecimal.ONE.negate()));

		var dateArray   = priceList.stream().map(o -> o.date).toArray(LocalDate[]::new);
		var priceArray  = priceList.stream().mapToDouble(o -> o.value.doubleValue()).toArray();

		this.dateRange  = new DateRange(dateArray);
		this.priceArray = new SubArray(priceArray, dateRange.range);
		this.divList    = divList;

		var divMap     = this.divList.stream().collect(Collectors.toMap(o -> o.date, o -> o.value));
		var divArray   = Arrays.asList(dateArray).stream().mapToDouble(o -> divMap.containsKey(o) ? divMap.get(o).doubleValue() : 0).toArray();
		this.divArray  = new SubArray(divArray, dateRange.range);
	}

	@Override
	public String toString() {
		return "{%s  %s}".formatted(code, dateRange.toString());
	}

	public Range range(int duration, int offset) {
		return dateRange.getRange(duration, offset);
	}

	public DateArray dateArray(Range range) {
		return dateRange.getDateArray(range);
	}

	public SubArray priceArray(Range range) {
		return priceArray.subArray(range);
	}

	public int    divCount(Range range) {
		var subArray  = dateRange.dateArray.subArray(range);
		var fromDate = subArray.getStart().minusDays(7);
		var toDate   = subArray.getStopPlusOne();

		return (int)divList.stream().filter(o -> between(o.date, fromDate, toDate)).count();
	}
	public double divValue(Range range) {
		var subArray  = dateRange.dateArray.subArray(range);
		var fromDate = subArray.getStart().minusDays(7);
		var toDate   = subArray.getStopPlusOne();

		var sum = divList.stream().filter(o -> between(o.date, fromDate, toDate)).map(o -> o.value).reduce(BigDecimal.ZERO, BigDecimal::add);
		return sum.doubleValue();
	}
	private static final boolean between(LocalDate date, LocalDate fromDate, LocalDate toDate) { // fromDate is inclusive toDate is exclusive
		return !date.isBefore(fromDate) && date.isBefore(toDate);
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

		var stats = new StatsForPriceDiv(stockCode, priceList, divList);
		logger.info("stats  {}", stats);

		var range = stats.range(12, 0);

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
