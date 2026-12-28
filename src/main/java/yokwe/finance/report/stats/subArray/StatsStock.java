package yokwe.finance.report.stats.subArray;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.StockPrice;
import yokwe.finance.report.stats.subArray.operator.RSI_Cutler;
import yokwe.finance.report.stats.subArray.operator.RSI_Wilder;
import yokwe.finance.stock.jp.StorageStockJP;
import yokwe.util.UnexpectedException;

public class StatsStock extends StatsPriceDiv {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	private final SubArray volArray;

	public StatsStock(String stockCode, List<StockPrice> stockPriceList_, List<DailyValue> stockDivList) {
		// sanity check
		var stockInfo = StorageStockJP.StockInfoJP.getList().stream().filter(o -> o.stockCode.equals(stockCode)).findAny().orElse(null);
		if (stockInfo == null) {
			logger.error("Unexpeced stockCode");
			logger.error("  {}", stockCode);
			throw new UnexpectedException("Unexpeced stockCode");
		}

		var stockPriceList = stockPriceList_.stream().collect(Collectors.toList());

		// add dummy data for stopIndexPlusOne
		stockPriceList.add(new StockPrice(stockPriceList.getLast().date.plusDays(1), BigDecimal.ONE.negate(), -1));

		var priceList = stockPriceList.stream().map(o -> new DailyValue(o.date, o.price)).toList();
		var volArray  = stockPriceList.stream().mapToDouble(o -> (double)o.volume).toArray();

		super(stockCode, priceList, stockDivList);

		// NOTE volArray and priceArray must have same range
		this.volArray = new SubArray(volArray, this.priceArray);
	}


	//
	// volArray
	//
	public SubArray volArray(Range range) {
		var arrayRange = arrayRange(range);
		return volArray.subArray(arrayRange);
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

		var stockPriceList = StorageStockJP.StockPrice.getList(stockCode);
		var stockDivList   = StorageStockJP.StockDiv.getList(stockCode);

		var stats = new StatsStock(stockCode, stockPriceList, stockDivList);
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
