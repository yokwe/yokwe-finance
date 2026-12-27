package yokwe.finance.report.stats.subArray;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.StockPrice;
import yokwe.finance.report.stats.subArray.operator.RSI_Cutler;
import yokwe.finance.report.stats.subArray.operator.RSI_Wilder;
import yokwe.finance.stock.jp.StorageStockJP;

public class StatsForStock extends StatsForPriceDiv {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public final SubArray         volArray;

	public StatsForStock(String code, List<StockPrice> stockPriceList, List<DailyValue> divList) {
		var list = new ArrayList<>(stockPriceList);
		// add dummy data for stopIndexPlusOne
		list.add(new StockPrice(list.getLast().date, BigDecimal.ONE.negate(), -1));

		var priceList = list.stream().map(o -> new DailyValue(o.date, o.price)).toList();
		super(code, priceList, divList);

		var volArray = list.stream().mapToDouble(o -> (double)o.volume).toArray();
		this.volArray = new SubArray(volArray);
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

		var priceList = StorageStockJP.StockPrice.getList(stockCode);
		var divList   = StorageStockJP.StockDiv.getList(stockCode);

//		priceList.removeIf(o -> o.date.isAfter(LocalDate.of(2026, 12, 23)));

		var stats = new StatsForStock(stockCode, priceList, divList);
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
