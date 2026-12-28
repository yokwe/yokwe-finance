package yokwe.finance.report.stats.subArray;

import java.math.BigDecimal;
import java.util.List;

import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.FundPrice;
import yokwe.finance.data.type.StockPrice;
import yokwe.finance.fund.jp.StorageFundJP;
import yokwe.finance.report.stats.subArray.operator.RSI_Cutler;
import yokwe.finance.report.stats.subArray.operator.RSI_Wilder;
import yokwe.finance.stock.jp.StorageStockJP;
import yokwe.util.UnexpectedException;

public class StatsETF {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public final StatsStock statsStock;
	public final StatsFund  statsFund;

	public StatsETF(String stockCode, List<StockPrice> stockPriceList, List<DailyValue> stockDivList, List<FundPrice> fundPriceList, List<DailyValue> fundDivList) {
		// sanity check
		var stockInfo = StorageStockJP.StockInfoJP.getList().stream().filter(o -> o.stockCode.equals(stockCode)).findAny().orElse(null);
		if (stockInfo == null || !stockInfo.type.isETF()) {
			logger.error("Unexpeced stockCode");
			logger.error("  {}", stockCode);
			throw new UnexpectedException("Unexpeced stockCode");
		}
		var isinCode = stockInfo.isinCode;

		this.statsStock = new StatsStock(stockCode, stockPriceList, stockDivList);
		this.statsFund  = new StatsFund(isinCode, fundPriceList, fundDivList);
	}

	@Override
	public String toString() {
		return "{stock  %s  fund  %s".formatted(statsStock, statsFund);
	}


	//
	// code
	//
	public String stockCode() {
		return statsStock.code;
	}
	public String isinCode() {
		return statsFund.code;
	}

	public boolean contains(Range range) {
		return statsFund.contans(range);
	}


	//
	// return data period as month
	//
	public int fundPeriod() {
		return (int)statsFund.period().toTotalMonths();
	}
	public int stockPeriod() {
		return (int)statsStock.period().toTotalMonths();
	}


	//
	// dateRange
	//
	public DateArray dateArray(Range range) {
		return statsFund.dateArray(range);
	}


	//
	// price
	//
	public SubArray stockPriceArray(Range range) {
		return statsStock.priceArray(range);
	}
	public SubArray fundPriceArray(Range range) {
		return statsFund.priceArray(range);
	}


	//
	// div
	//
	public int divCount(Range range) {
		return statsFund.divCount(range);
	}
	public BigDecimal divValue(Range range) {
		return statsFund.divValue(range);
	}


	//
	// vol
	//
	public SubArray volArray(Range range) {
		return statsStock.volArray(range);
	}


	//
	// nav
	//
	public SubArray navArray(Range range) {
		return statsFund.navArray(range);
	}


	//
	// unit
	//
	public SubArray unitArray(Range range) {
		return statsFund.unitArray(range);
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

		var isinCode = stockInfo.isinCode;

		var stockPriceList = StorageStockJP.StockPrice.getList(stockCode);
		var stockDivList   = StorageStockJP.StockDiv.getList(stockCode);
		var fundPriceList  = StorageFundJP.FundPrice.getList(isinCode);
		var fundDivList    = StorageFundJP.FundDiv.getList(isinCode);


		var stats = new StatsETF(stockCode, stockPriceList, stockDivList, fundPriceList, fundDivList);

		logger.info("stats  {}", stats);

		var range = new Range(12, 0);
		logger.info("range  {}", range);

		var dateArray  = stats.dateArray(range);
		var priceArray = stats.stockPriceArray(range);

		logger.info("dateArray   {}", dateArray.toString());
//		logger.info("dateArray   {}", dateArray.toStringArray());
		logger.info("first       {}  {}", dateArray.getStart(), priceArray.getStart());
		logger.info("lastPlusOne {}  {}", dateArray.getStopPlusOne(), priceArray.getStopPlusOne());
		logger.info("count       {}", Stats.count(stats.statsStock.priceArray));
		logger.info("count       {}", Stats.count(stats.statsFund.priceArray));
		logger.info("sum         {}", Stats.sum(priceArray));

		logger.info("rsi         {}", String.format("%.2f", Stats.rsi(priceArray, new RSI_Wilder(14))));
		logger.info("rsi         {}", String.format("%.2f", Stats.rsi(priceArray, new RSI_Wilder(7))));
		logger.info("rsi         {}", String.format("%.2f", Stats.rsi(priceArray, new RSI_Cutler(14))));
	}
}
