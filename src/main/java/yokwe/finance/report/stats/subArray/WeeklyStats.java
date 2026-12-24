package yokwe.finance.report.stats.subArray;

import java.time.LocalDate;

import yokwe.finance.stock.jp.StorageStockJP;

public class WeeklyStats {
	static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public final String      code;
	public final StartIndex  startIndex;


	public WeeklyStats(String code, LocalDate[] dateArray) {
		this.code = code;
		this.startIndex = new StartIndex(dateArray);
	}

	@Override
	public String toString() {
		return "{%s  %s}".formatted(code, startIndex.toString());
	}

	public boolean isEmpty() {
		return startIndex.isEmpty();
	}

	public boolean contains(int nWeek, int nOffset) {
		return startIndex.contains(nWeek, nOffset);
	}

	public Index getIndex(int nWeek, int nOffset) {
		return startIndex.getIndex(nWeek, nOffset);
	}



	public static void main(String[] args) {
		logger.info("START");
		test();
		logger.info("STOP");
	}
	private static void test() {
		var stockCode = "13050";

		var stockName = StorageStockJP.StockInfoJP.getList().stream().filter(o -> o.stockCode.equals(stockCode)).map(o -> o.name).findAny().get();
		logger.info("{}  {}", stockCode, stockName);
		var priceList = StorageStockJP.StockPrice.getList(stockCode);
		var dateArray = priceList.stream().map(o -> o.date).toArray(LocalDate[]::new);

		var stats = new WeeklyStats(stockCode, dateArray);
		logger.info("stats  {}", stats);

		logger.info("dateArray  {}  {} .. {}", dateArray.length, dateArray[0], dateArray[dateArray.length - 1]);
		logger.info("stats.dateArray  {}", stats.startIndex.dateArray.toString());
		logger.info("stats.dateArray  {}", stats.startIndex.dateArray.toStringArray());
	}
}
