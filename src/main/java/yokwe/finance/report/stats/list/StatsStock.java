package yokwe.finance.report.stats.list;

import java.util.List;

import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.StockPrice;

public class StatsStock extends StatsPriceDiv {
//	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public final DoubleList volList;

	public StatsStock(String stockCode, List<StockPrice> stockPriceList, List<DailyValue> divList) {
		var priceList = stockPriceList.stream().map(o -> new DailyValue(o.date, o.price)).toList();
		super(stockCode, priceList, divList);

		var volArray = stockPriceList.stream().mapToDouble(o -> o.volume).toArray();
		this.volList = new DoubleList(volArray);
	}

	public DoubleList volList(Range range) {
		var indexRange = toDateIndexRange(range);
		return volList.subList(indexRange);
	}

}
