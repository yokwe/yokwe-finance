package yokwe.finance.report.stats;

import java.util.List;

import yokwe.finance.data.fund.jp.StorageFundJP;
import yokwe.finance.data.provider.jita.StorageJITA;
import yokwe.finance.data.type.DailyValue;
import yokwe.util.UnexpectedException;

public class WeeklyFundStats extends WeeklyStockStats {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static void main(String[] args) {
		logger.info("START");

		var list = StorageJITA.FundInfoJITA.getList();
		for(var e: list) {
			var isinCode  = e.isinCode;
			var priceList = StorageFundJP.FundPrice.getList(isinCode);
			var divList   = StorageFundJP.FundDiv.getList(isinCode);
			var navList   = StorageFundJP.FundNAV.getList(isinCode);

			var stats = new WeeklyFundStats(isinCode, priceList, divList, navList);
			if (!stats.hasValue()) {
				continue;
			}

//			logger.info("XX  {}  {}-{}  {}-{}", isinCode, stats.firstDate, stats.lastDate, priceList.getFirst().date, priceList.getLast().date);
		}

		logger.info("STOP");
	}

	public final double[]     navArray;    // 純資産総額
	public final double[]     unitsArray;  // 口数 = 純資産総額 / 基準価格

	public WeeklyFundStats(String code, List<DailyValue> priceList, List<DailyValue> divList, List<DailyValue> navList) {
		super(code, priceList, divList);

		double[] navArray   = null;
		double[] unitsArray = null;

		if (hasValue()) {
			// sanity check
			{
				var dateListPrice = priceList.stream().map(o -> o.date).toList();
				var dateListNAV   = navList.stream().map(o -> o.date).toList();

				if (!dateListPrice.equals(dateListNAV)) {
					logger.error("Unexpected navist");
					throw new UnexpectedException("Unexpected navList");
				}
			}

			navArray   = navList.stream().mapToDouble(o -> o.value.doubleValue()).toArray();
			unitsArray = new double[priceArray.length];
			for(int i = 0; i < priceArray.length; i++) {
				unitsArray[i] = Math.round(navArray[i] / priceArray[i]);
			}
		}

		this.navArray   = navArray;
		this.unitsArray = unitsArray;
	}

}
