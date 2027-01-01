package yokwe.finance.report.stats.list;

import java.math.BigDecimal;
import java.util.List;

import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.FundPrice;
import yokwe.finance.data.type.StockPrice;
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


	//
	// code
	//
	public String stockCode() {
		return statsStock.code;
	}
	public String isinCode() {
		return statsFund.code;
	}

	//
	// contain
	//
	public boolean containsStock(Range range) {
		return statsStock.contains(range);
	}
	public boolean containsFund(Range range) {
		return statsFund.contains(range);
	}

	//
	// price
	//
	public DoubleList stockPriceList(Range range) {
		return statsStock.priceList(range);
	}
	public DoubleList fundPriceList(Range range) {
		return statsFund.priceList(range);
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
	public DoubleList volList(Range range) {
		return statsStock.volList(range);
	}

	//
	// unit
	//
	public DoubleList unitList(Range range) {
		return statsFund.unitList(range);
	}

}
