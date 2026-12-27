package yokwe.finance.stock.jp;

import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

import yokwe.finance.data.jita.StorageJITA;
import yokwe.finance.data.jpx.StorageJPX;
import yokwe.finance.data.jreit.StorageJREIT;
import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.StockPrice;
import yokwe.util.Makefile;
import yokwe.util.update.UpdateBase;

public class UpdateStockDivPrice extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	protected static Makefile MAKEFILE = Makefile.builder().
		input(
			StorageStockJP.StockInfoJP,
			StorageStockJP.FundFactor,
			StorageJPX.PriceHistoryDayCSV,
			StorageJPX.StockDiv,
			StorageJITA.FundDiv,
			StorageJREIT.JREITDiv).
		output(StorageStockJP.StockPrice, StorageStockJP.StockDiv).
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
		var scaleMap = new TreeMap<Integer, Integer>();

		for(var e: list) {
			var stockCode = e.stockCode;
			var isinCode  = e.isinCode;

			if ((count++ % 500) == 0) {
				logger.info("{}  /  {}", count, list.size());
			} else {
//				logger.info("{}  /  {}", count, list.size());
			}

			final int scale = factorMap.containsKey(stockCode) ? factorMap.get(stockCode).scale() : 0;
			scaleMap.put(scale, scaleMap.containsKey(scale) ? scaleMap.get(scale) + 1 : 1);

			var printOHLCVList = StorageJPX.PriceHistoryDayCSV.getList(stockCode);
			// update stockPrice
			{
				var priceList = printOHLCVList.stream().map(o -> new StockPrice(o.date, o.close, o.volume)).collect(Collectors.toList());
				StorageStockJP.StockPrice.save(e.stockCode, priceList);
			}
			// update stockDiv
			{
				List<DailyValue> divList;
				if (e.type.isETF()) {
					divList = StorageJITA.FundDiv.getList(isinCode).stream().map(o -> new DailyValue(o.date, o.value.movePointLeft(scale))).collect(Collectors.toList());
				} else if (e.type.isREIT() || e.type.isInfra()) {
					divList = StorageJREIT.JREITDiv.getList(stockCode);
				} else {
					divList = StorageJPX.StockDiv.getList(stockCode);
				}

				StorageStockJP.StockDiv.save(e.stockCode, divList);
			}
		}

		logger.info("scaleMap  {}", scaleMap);

		StorageStockJP.StockDiv.touch();
		StorageStockJP.StockPrice.touch();
	}
}
