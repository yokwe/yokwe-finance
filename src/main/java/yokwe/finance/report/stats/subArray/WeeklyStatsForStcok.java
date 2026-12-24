package yokwe.finance.report.stats.subArray;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.StockPrice;
import yokwe.finance.report.stats.subArray.operator.RSI_Cutler;
import yokwe.finance.report.stats.subArray.operator.RSI_Wilder;
import yokwe.finance.stock.jp.StorageStockJP;

public class WeeklyStatsForStcok {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public final String           stockCode;
	public final StartIndex       startIndex;
	public final SubArray         priceArray;
	public final SubArray         volArray;
	public final List<DailyValue> divList;   // for divCount and divValue
	public final SubArray         divArray;  // for rate of return


	public WeeklyStatsForStcok(String stockCode, List<StockPrice> priceList, List<DailyValue> divList) {
		this.stockCode = stockCode;

		var dateArray  = priceList.stream().map(o -> o.date).toArray(LocalDate[]::new);
		var priceArray = priceList.stream().mapToDouble(o -> o.close.doubleValue()).toArray();
		var volArray   = priceList.stream().mapToDouble(o -> (double)o.volume).toArray();

		this.startIndex = new StartIndex(dateArray);

		this.priceArray = new SubArray(priceArray, startIndex.index);
		this.volArray   = new SubArray(volArray, startIndex.index);
		this.divList    = divList;

		var divMap    = this.divList.stream().collect(Collectors.toMap(o -> o.date, o -> o.value));
		var divArray  = Arrays.asList(dateArray).stream().mapToDouble(o -> divMap.containsKey(o) ? divMap.get(o).doubleValue() : 0).toArray();
		this.divArray = new SubArray(divArray, startIndex.index);
	}

	@Override
	public String toString() {
		return "{%s  %s}".formatted(stockCode, startIndex.toString());
	}


	private static final boolean between(LocalDate date, LocalDate fromDate, LocalDate toDate) { // fromDate and toDate both inclusive
		return !date.isBefore(fromDate) && !date.isAfter(toDate);
	}


	public final int    divCount(Index index) {
		var subArray  = startIndex.dateArray.subArray(index);
		var fromDate = subArray.getFirst().minusDays(7);
		var toDate   = subArray.getLast();

		return (int)divList.stream().filter(o -> between(o.date, fromDate, toDate)).count();
	}
	public final double divValue(Index index) {
		var subArray  = startIndex.dateArray.subArray(index);
		var fromDate = subArray.getFirst().minusDays(7);
		var toDate   = subArray.getLast();

		var sum = divList.stream().filter(o -> between(o.date, fromDate, toDate)).map(o -> o.value).reduce(BigDecimal.ZERO, BigDecimal::add);
		return sum.doubleValue();
	}


	public static void main(String[] args) {
		logger.info("START");
		test();
		logger.info("STOP");
	}
	private static void test() {
		var stockCode = "13010";

		var stockName = StorageStockJP.StockInfoJP.getList().stream().filter(o -> o.stockCode.equals(stockCode)).map(o -> o.name).findAny().get();
		logger.info("{}  {}", stockCode, stockName);
		var priceList = StorageStockJP.PriceHistoryDayCSV.getList(stockCode);
		var divList   = StorageStockJP.StockDiv.getList(stockCode);

		var stats = new WeeklyStatsForStcok(stockCode, priceList, divList);
		logger.info("stats  {}", stats);

		var dateArray = stats.startIndex.getDateArray(52, 0);

		var priceArray = stats.priceArray.subArray(dateArray);
		logger.info("dateArray  {}", dateArray);
		logger.info("first {}  {}", dateArray.getFirst(), priceArray.getFirst());
		logger.info("last  {}  {}", dateArray.getLast(), priceArray.getLast());
		logger.info("count {}", Stats.count(priceArray));
		logger.info("sum   {}", Stats.sum(priceArray));

		logger.info("rsi       {}", String.format("%.2f", Stats.rsi(priceArray, new RSI_Wilder(14))));
		logger.info("rsi       {}", String.format("%.2f", Stats.rsi(priceArray, new RSI_Wilder(7))));
		logger.info("rsi       {}", String.format("%.2f", Stats.rsi(priceArray, new RSI_Cutler(14))));


//		logger.info("dateArray  {}  {} .. {}", dateArray.length, dateArray[0], dateArray[dateArray.length - 1]);
//		logger.info("stats.dateArray  {}", stats.startIndex.dateArray.toString());
//		logger.info("stats.dateArray  {}", stats.startIndex.dateArray.toStringArray());
	}

}
