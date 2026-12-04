package yokwe.finance.stock.jp;

import java.math.BigDecimal;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

import yokwe.finance.data.jita.StorageJITA;
import yokwe.finance.data.jpx.StorageJPX;
import yokwe.finance.data.jreit.StorageJREIT;
import yokwe.finance.data.type.DailyValue;
import yokwe.util.Makefile;
import yokwe.util.update.UpdateBase;

public class UpdateStockDivPrice extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	protected static Makefile MAKEFILE = Makefile.builder().
		input(
			StorageStockJP.StockInfoJP,
			StorageStockJP.FundFactor,
			StorageJPX.StockPriceOHLCV,
			StorageJITA.FundPrice,
			StorageJPX.StockDiv,
			StorageJITA.FundDiv,
			StorageJREIT.JREITDiv).
		output(StorageStockJP.StockPrice, StorageStockJP.StockDiv, StorageStockJP.StockVol).
		build();

	public static void main(String[] args) {
		callUpdate();
	}

	@Override
	public void update() {
		var list = StorageStockJP.StockInfoJP.getList();
		logger.info("list       {}", list.size());

		var factorMap = StorageStockJP.FundFactor.getList().stream().collect(Collectors.toMap(o -> o.stockCode, o -> o.factor));

		int count  = 0;
		int countA = 0;
		int countB = 0;
		int countC = 0;
		int countD = 0;
		int countE = 0;
		var scaleMap = new TreeMap<Integer, Integer>();

		for(var e: list) {
			var stockCode = e.stockCode;
			var isinCode  = e.isinCode;

			if ((count++ % 500) == 0) {
				logger.info("{}  /  {}", count, list.size());
			} else {
//				logger.info("{}  /  {}", count, list.size());
			}

			// calculate scale
			final int scale;
			{
				int myScale = 0;
				if (e.type.isETF()) {
					// read data from StrageFund
					var fundPriceList = StorageJITA.FundPrice.getList(isinCode).stream().map(o -> new DailyValue(o.date, o.price)).collect(Collectors.toList());
					if (fundPriceList.isEmpty()) {
						// foreign ISIN code
						countA++;
//						logger.info("AA  {}  {}  {}", stockCode, isinCode, e.name);
					} else {
						var factor = factorMap.get(e.stockCode);
						if (factor == null) {
							countB++;
						} else {
							myScale = factor.scale();
							if (myScale == 0) {
								countC++;
							} else {
								countD++;
							}
						}
					}
				} else {
					countE++;
				}
				scale = myScale;

				scaleMap.put(scale, scaleMap.containsKey(scale) ? scaleMap.get(scale) + 1 : 1);
			}

			var printOHLCVList = StorageJPX.StockPriceOHLCV.getList(stockCode);
			// update stockPrice
			{
				List<DailyValue> priceList;
				if (e.type.isETF()) {
					priceList = StorageJITA.FundPrice.getList(isinCode).stream().map(o -> new DailyValue(o.date, o.price.movePointLeft(scale))).collect(Collectors.toList());
				} else {
					priceList = printOHLCVList.stream().map(o -> new DailyValue(o.date, o.close)).collect(Collectors.toList());
				}
				StorageStockJP.StockPrice.save(e.stockCode, priceList);
			}
			// update stockDiv
			{
				List<DailyValue> divList;
				if (e.type.isETF()) {
					divList = StorageJITA.FundDiv.getList(isinCode).stream().map(o -> new DailyValue(o.date, o.value.movePointLeft(scale))).collect(Collectors.toList());
				} else if (e.type.isREIT()) {
					divList = StorageJREIT.JREITDiv.getList(stockCode);
				} else {
					divList = StorageJPX.StockDiv.getList(stockCode);
				}

				StorageStockJP.StockDiv.save(e.stockCode, divList);
			}
			// update StockVol
			{
				var volList   = printOHLCVList.stream().map(o -> new DailyValue(o.date, BigDecimal.valueOf(o.volume))).collect(Collectors.toList());
				StorageStockJP.StockVol.save(stockCode, volList);
			}
		}
		logger.info("countA    {}", countA);
		logger.info("countB    {}", countB);
		logger.info("countC    {}", countC);
		logger.info("countD    {}", countD);
		logger.info("countE    {}", countE);
		logger.info("scaleMap  {}", scaleMap);

		StorageStockJP.StockDiv.touch();
		StorageStockJP.StockPrice.touch();
		StorageStockJP.StockVol.touch();
	}
}
