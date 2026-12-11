package yokwe.finance.stock.jp;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.TreeMap;

import yokwe.finance.data.jita.StorageJITA;
import yokwe.finance.data.jpx.StorageJPX;
import yokwe.util.Makefile;
import yokwe.util.UnexpectedException;
import yokwe.util.update.UpdateBase;

public class UpdateFundFactor extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static Makefile MAKEFILE = Makefile.builder().
		input(StorageJITA.FundInfoJITA, StorageJPX.PriceHistoryDayCSV).
		output(StorageStockJP.FundFactor).
		build();

	public static void main(String[] args) {
		logger.info("START");

		callUpdate();

		logger.info("STOP");
	}

	@Override
	public void update() {
		var fundInfoList = StorageJITA.FundInfoJITA.getList();

		var list = new ArrayList<FundFactor>(fundInfoList.size());

		int count = 0;
		int countA = 0;
		int countB = 0;
		int countC = 0;
		int countD = 0;
		var factorMap  = new TreeMap<BigDecimal, Integer>();
		var percentMap = new TreeMap<Integer, Integer>();

		for(var fundInfo: fundInfoList) {
			if ((count++ % 100) == 0) {
				logger.info("{}  /  {}  {}", count, fundInfoList.size(), fundInfo.isinCode);
			} else {
//				logger.info("{}  /  {}  {}", count, fundInfoList.size(), fundInfo.isinCode);
			}

//				logger.info("date  {}", date);
			if (fundInfo.noSettlementDate()) {
				countA++;
//					logger.info("null date  {}  {}  {}", e.isinCd, date, e.fundNm);
			} else {
				var date      = fundInfo.standardDate;
				var fundPrice = fundInfo.standardPrice;
				var isinCode  = fundInfo.isinCode;
				var stockCode = fundInfo.stockCode;
				var factor    = BigDecimal.ONE;
				if (stockCode.isEmpty()) {
					countB++;
				} else {
					var stockPriceOHLCV = StorageJPX.PriceHistoryDayCSV.getList(stockCode).stream().filter(o -> o.date.equals(date)).findFirst();
					if (stockPriceOHLCV.isPresent()) {
						countC++;
						var stockPrice = stockPriceOHLCV.get().close;

						var ratio = stockPrice.doubleValue() / fundPrice.doubleValue();
						factor = getFactor(ratio);

						list.add(new FundFactor(stockCode, isinCode, factor));

						// sanity check
						{
							var scale = factor.scale();
							var stockPrice2 = fundPrice.movePointLeft(scale);
							var percent = (int)Math.round(Math.abs(100.0 * (stockPrice.doubleValue() - stockPrice2.doubleValue()) / stockPrice.doubleValue()));

							if (20 < percent) {
								logger.error("Unexpected percent");
								logger.error("  {}  {}  {}  {}  {}  {}", stockCode, date, percent, stockPrice.toPlainString(), stockPrice2.toPlainString(), fundInfo.name);
								throw new UnexpectedException("Unexpected percent");
							}
							percentMap.put(percent, percentMap.containsKey(percent) ? percentMap.get(percent) + 1 : 1);
						}

					} else {
						countD++;
						logger.warn("__  {}  {}", stockCode);
					}
				}

				factorMap.put(factor, factorMap.containsKey(factor) ? factorMap.get(factor) + 1 : 1);
			}
		}

		logger.info("countA     {}", countA);
		logger.info("countB     {}", countB);
		logger.info("countC     {}", countC);
		logger.info("countD     {}", countD);
		logger.info("factorMap  {}", factorMap);
		logger.info("percentMap {}", percentMap);

		save(list, StorageStockJP.FundFactor);
	}

	private static BigDecimal getFactor(double ratio) {
		BigDecimal factor;
		if (isAlmostEqual(ratio, 1)) {
			factor = FACTOR_1;
		} else if (isAlmostEqual(ratio, 0.1)) {
			factor = FACTOR_01;
		} else if (isAlmostEqual(ratio, 0.01)) {
			factor = FACTOR_001;
		} else if (isAlmostEqual(ratio, 0.001)) {
			factor = FACTOR_0001;
		} else {
			logger.error("XX  {}", ratio);
			throw new UnexpectedException("unpexpected");
		}
		return factor;
	}
	private static final BigDecimal FACTOR_1    = new BigDecimal("1");
	private static final BigDecimal FACTOR_01   = new BigDecimal("0.1");
	private static final BigDecimal FACTOR_001  = new BigDecimal("0.01");
	private static final BigDecimal FACTOR_0001 = new BigDecimal("0.001");

	private static boolean isAlmostEqual(double value, double target) {
		var percent = Math.round(Math.abs((value - target) / target) * 100.0);
		return percent < 20;
	}

}
