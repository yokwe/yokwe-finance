package yokwe.finance.report.stats.list;

import java.math.RoundingMode;
import java.util.List;

import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.FundPrice;

public class StatsFund extends StatsPriceDiv {
//	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public final DoubleList navList;
	public final DoubleList unitList;

	public StatsFund(String isinCode, List<FundPrice> fundPriceList, List<DailyValue> divList) {
		var priceList = fundPriceList.stream().map(o -> new DailyValue(o.date, o.price)).toList();
		super(isinCode, priceList, divList);

		var navArray = fundPriceList.stream().mapToDouble(o -> o.nav.doubleValue()).toArray();
		navList = new DoubleList(navArray);

		var unitArray = fundPriceList.stream().mapToDouble(o -> o.nav.divide(o.price, 0, RoundingMode.HALF_EVEN).doubleValue()).toArray();
		unitList = new DoubleList(unitArray);
	}

	public DoubleList navList(Range range) {
		var indexRange = toDateIndexRange(range);
		return navList.subList(indexRange);
	}
	public DoubleList unitList(Range range) {
		var indexRange = toDateIndexRange(range);
		return unitList.subList(indexRange);
	}

}
