package yokwe.finance.stock.jp;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import yokwe.finance.data.jita.StorageJITA;
import yokwe.finance.data.jpx.StorageJPX;
import yokwe.finance.data.jreit.StorageJREIT;
import yokwe.finance.data.moneybu.StockInfoMoneybu;
import yokwe.finance.data.moneybu.StorageMoneybu;
import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.StockInfoJP;
import yokwe.finance.fund.jp.StorageFundJP;
import yokwe.util.Makefile;
import yokwe.util.UnexpectedException;
import yokwe.util.update.UpdateBase;

public class UpdateStockDivPrice extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	protected static Makefile MAKEFILE = Makefile.builder().
		input(StorageStockJP.StockInfoJP, StorageJPX.StockPriceOHLCV, StorageJPX.StockDiv, StorageJITA.FundPrice,  StorageFundJP.FundDiv).
		output(StorageStockJP.StockDiv, StorageStockJP.StockPrice, StorageStockJP.StockVol).
		build();

	public static void main(String[] args) {
		callUpdate();
	}

	@Override
	public void update() {
		var list = StorageStockJP.StockInfoJP.getList();
		logger.info("list       {}", list.size());

		int countA = 0;
		int countB = 0;
		int countC = 0;
		var factorMap = new TreeMap<BigDecimal, Integer>();

		for(var e: list) {
			var stockCode = e.stockCode;
			var isinCode  = e.isinCode;

			int scale = 0;

			var printOHLCVList = StorageJPX.StockPriceOHLCV.getList(stockCode);

			// update StockVol
			{
				var volList   = printOHLCVList.stream().map(o -> new DailyValue(o.date, BigDecimal.valueOf(o.volume))).collect(Collectors.toList());
				StorageStockJP.StockVol.save(stockCode, volList);
			}

			// update StockPrice
			{
				var priceList = printOHLCVList.stream().map(o -> new DailyValue(o.date, o.close)).collect(Collectors.toList());

				if (e.type.isETF()) {
					// read data from StrageFund
					var fundPriceList = StorageJITA.FundPrice.getList(isinCode).stream().map(o -> new DailyValue(o.date, o.price)).collect(Collectors.toList());
					if (fundPriceList.isEmpty()) {
						countA++;
//						logger.info("XX  {}  {}  {}", stockCode, isinCode, e.name);
					} else {
						countB++;
						var factor = getFactor(e, fundPriceList);
						scale = factor.scale();

						// use fundPriceList as priceList
						priceList = fundPriceList;
						for(var ee: priceList) {
							ee.value = ee.value.movePointLeft(scale);
						}

						// update factorMap
						factorMap.put(factor, factorMap.containsKey(factor) ? factorMap.get(factor) + 1 : 1);
					}
				} else {
					countC++;
				}

				StorageStockJP.StockPrice.save(e.stockCode, priceList);
			}
			// update stockDiv
			{
				var divList   = StorageJPX.StockDiv.getList(stockCode);
				if (e.type.isETF()) {
					// use StorageJITA.FundDiv
					divList = StorageJITA.FundDiv.getList(isinCode);
					for(var ee: divList) {
						ee.value = ee.value.movePointLeft(scale);
					}
				} else if (e.type.isREIT()) {
					// use StorageJREIT.JREITDiv
					divList = StorageJREIT.JREITDiv.getList(stockCode);
				}

				StorageStockJP.StockDiv.save(e.stockCode, divList);
			}
		}
		logger.info("countA  {}", countA);
		logger.info("countB  {}", countB);
		logger.info("countC  {}", countC);
		logger.info("factor  {}", factorMap);

		StorageStockJP.StockDiv.touch();
		StorageStockJP.StockPrice.touch();
		StorageStockJP.StockVol.touch();
	}

	BigDecimal getFactor(StockInfoJP stockInfo, List<DailyValue> fundPriceList) {
		var stockCode = stockInfo.stockCode;

		var moneybu = MONEYBU_MAP.get(stockCode);
		if (moneybu == null) {
			logger.error("Unexpected stockCode");
			logger.error("  {}!", stockCode);
			throw new UnexpectedException("Unexpected stockCode");
		}

		var priceDate  = moneybu.priceDate;
		var priceFund  = moneybu.priceFund;
		var priceFund2 = fundPriceList.stream().filter(o -> o.date.equals(priceDate)).findAny();

		if (priceFund2.isPresent()) {
			var factor = priceFund.divide(priceFund2.get().value, 5, RoundingMode.HALF_EVEN).stripTrailingZeros();
			// sanity check
			if (!factor.unscaledValue().equals(BigInteger.ONE)) {
				logger.error("Unexpected factor");
				logger.error("  {}  {}  {}  {}  {}", stockCode, priceDate, priceFund, priceFund2, factor);
				throw new UnexpectedException("Unexpected facter");
			}
			return factor;
		} else {
			// fund price has inconsistency
			// needs rebuild fund price of stockInfo.isinCode
			logger.info("no priceFund2  {}  {}  {}  {}", stockInfo.isinCode, stockInfo.stockCode, priceDate, fundPriceList);
			return BigDecimal.ONE;
		}

	}
	private static Map<String, StockInfoMoneybu> MONEYBU_MAP = StorageMoneybu.StockInfoMoneybu.getList().stream().collect(Collectors.toMap(o -> o.stockCode, Function.identity()));
}
