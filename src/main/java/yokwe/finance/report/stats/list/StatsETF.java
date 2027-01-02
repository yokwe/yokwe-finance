package yokwe.finance.report.stats.list;

import java.util.List;

import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.FundPrice;
import yokwe.finance.data.type.StockPrice;
import yokwe.finance.stock.jp.StorageStockJP;
import yokwe.util.UnexpectedException;

public class StatsETF {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public final StatsStock stock;
	public final StatsFund  fund;

	public StatsETF(String stockCode, List<StockPrice> stockPriceList, List<DailyValue> stockDivList, List<FundPrice> fundPriceList, List<DailyValue> fundDivList) {
		// sanity check
		var stockInfo = StorageStockJP.StockInfoJP.getList().stream().filter(o -> o.stockCode.equals(stockCode)).findAny().orElse(null);
		if (stockInfo == null || !stockInfo.type.isETF()) {
			logger.error("Unexpeced stockCode");
			logger.error("  {}", stockCode);
			throw new UnexpectedException("Unexpeced stockCode");
		}
		var isinCode = stockInfo.isinCode;

		this.stock = new StatsStock(stockCode, stockPriceList, stockDivList);
		this.fund  = new StatsFund(isinCode, fundPriceList, fundDivList);
	}
}
