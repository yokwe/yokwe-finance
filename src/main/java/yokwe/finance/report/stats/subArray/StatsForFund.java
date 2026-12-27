package yokwe.finance.report.stats.subArray;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.FundPrice;
import yokwe.finance.fund.jp.StorageFundJP;
import yokwe.finance.report.stats.subArray.operator.RSI_Cutler;
import yokwe.finance.report.stats.subArray.operator.RSI_Wilder;
import yokwe.finance.stock.jp.StorageStockJP;

public class StatsForFund extends StatsForPriceDiv {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public final SubArray         navArray;

	public StatsForFund(String code, List<FundPrice> fundPriceList, List<DailyValue> divList) {
		var list = new ArrayList<>(fundPriceList);
		// add dummy data for stopIndexPlusOne
		list.add(new FundPrice(list.getLast().date, BigDecimal.ONE.negate(), BigDecimal.ONE.negate()));

		var priceList = list.stream().map(o -> new DailyValue(o.date, o.price)).toList();
		super(code, priceList, divList);

		var navArray = list.stream().mapToDouble(o -> o.nav.doubleValue()).toArray();
		this.navArray = new SubArray(navArray);
	}


	public static void main(String[] args) {
		logger.info("START");
		test();
		logger.info("STOP");
	}
	private static void test() {
		var factorMap = StorageStockJP.FundFactor.getList().stream().collect(Collectors.toMap(o -> o.isinCode, o -> o.factor));

		var isinCode = "JP3027620008";

		var stockName = StorageFundJP.FundInfo.getList().stream().filter(o -> o.isinCode.equals(isinCode)).map(o -> o.name).findAny().get();
		logger.info("{}  {}", isinCode, stockName);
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

		var stats = new StatsForFund(isinCode, priceList, divList);
		logger.info("stats  {}", stats);

		var range = stats.range(12, 0);

		var dateArray  = stats.dateArray(range);
		var priceArray = stats.priceArray(range);
		logger.info("dateArray   {}", dateArray.toString());
//		logger.info("dateArray   {}", dateArray.toStringArray());
		logger.info("first       {}  {}", dateArray.getStart(), priceArray.getStart());
		logger.info("lastPlusOne {}  {}", dateArray.getStopPlusOne(), priceArray.getStopPlusOne());
		logger.info("count       {}", Stats.count(priceArray));
		logger.info("count       {}", Stats.count(dateArray));
		logger.info("sum         {}", Stats.sum(priceArray));

		logger.info("rsi         {}", String.format("%.2f", Stats.rsi(priceArray, new RSI_Wilder(14))));
		logger.info("rsi         {}", String.format("%.2f", Stats.rsi(priceArray, new RSI_Wilder(7))));
		logger.info("rsi         {}", String.format("%.2f", Stats.rsi(priceArray, new RSI_Cutler(14))));
	}
}
