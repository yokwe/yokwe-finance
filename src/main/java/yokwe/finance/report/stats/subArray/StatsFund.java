package yokwe.finance.report.stats.subArray;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.FundPrice;
import yokwe.finance.fund.jp.StorageFundJP;
import yokwe.finance.report.stats.subArray.operator.RSI_Cutler;
import yokwe.finance.report.stats.subArray.operator.RSI_Wilder;
import yokwe.finance.stock.jp.StorageStockJP;
import yokwe.util.UnexpectedException;

public class StatsFund extends StatsPriceDiv {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	private static final Map<String, Integer> SCALE_MAP = StorageStockJP.FundFactor.getList().stream().collect(Collectors.toMap(o -> o.isinCode, o -> o.factor.scale()));


	private final SubArray navArray;
	private final SubArray unitArray;

	public StatsFund(String isinCode, List<FundPrice> fundPriceList_, List<DailyValue> fundDivList_) {
		// sanity check
		var fundInfo = StorageFundJP.FundInfo.getList().stream().filter(o -> o.isinCode.equals(isinCode)).findAny().orElse(null);
		if (fundInfo == null) {
			logger.error("Unexpeced isinCode");
			logger.error("  {}", isinCode);
			throw new UnexpectedException("Unexpeced isinCode");
		}

		var fundPriceList = fundPriceList_.stream().collect(Collectors.toList());
		var fundDivList   = fundDivList_.stream().collect(Collectors.toList());

		// apply scale if necessary
		final int scale = SCALE_MAP.containsKey(isinCode) ? SCALE_MAP.get(isinCode) : 0;
		if (scale != 0) {
			for(var e: fundPriceList) {
				e.price = e.price.movePointLeft(scale);
			}
			for(var e: fundDivList) {
				e.value = e.value.movePointLeft(scale);
			}
		}

		// add dummy data for stopIndexPlusOne
		fundPriceList.add(new FundPrice(fundPriceList.getLast().date.plusDays(1), BigDecimal.ONE.negate(), BigDecimal.ONE.negate()));

		var priceList = fundPriceList.stream().map(o -> new DailyValue(o.date, o.price)).toList();
		super(isinCode, priceList, fundDivList);

		var navArray  = fundPriceList.stream().mapToDouble(o -> o.nav.doubleValue()).toArray();
		var unitArray = fundPriceList.stream().mapToDouble(o -> o.nav.doubleValue() / o.price.doubleValue()).toArray();

		// NOTE navArray and priceArray must have same range
		this.navArray  = new SubArray(navArray, super.priceArray);
		// NOTE unitArray and priceArray must have same range
		this.unitArray = new SubArray(unitArray, super.priceArray);
	}


	//
	// navArray
	//
	public SubArray navArray(Range range) {
		var arrayRange = arrayRange(range);
		return navArray.subArray(arrayRange);
	}


	//
	// unitArray
	//
	public SubArray unitArray(Range range) {
		var arrayRange = arrayRange(range);
		return unitArray.subArray(arrayRange);
	}



	public static void main(String[] args) {
		logger.info("START");
		test();
		logger.info("STOP");
	}
	private static void test() {
		var factorMap = StorageStockJP.FundFactor.getList().stream().collect(Collectors.toMap(o -> o.isinCode, o -> o.factor));

		var isinCode = "JP3027620008";

		var fundInfo = StorageFundJP.FundInfo.getList().stream().filter(o -> o.isinCode.equals(isinCode)).findAny().get();
		logger.info("{}  {}  {}", fundInfo.isinCode, fundInfo.stockCode, fundInfo.name);

		var priceList = StorageFundJP.FundPrice.getList(isinCode);
		var divList   = StorageFundJP.FundDiv.getList(isinCode);

		// adjust priceList and divList with factorMap
		final int scale = factorMap.containsKey(isinCode) ? factorMap.get(isinCode).scale() : 0;
		if (scale != 0) {
			for(var e: priceList) {
				e.price = e.price.movePointLeft(scale);
			}
			for(var e: divList) {
				e.value = e.value.movePointLeft(scale);
			}
		}

//		priceList.removeIf(o -> o.date.isAfter(LocalDate.of(2026, 12, 23)));

		var stats = new StatsFund(isinCode, priceList, divList);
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
