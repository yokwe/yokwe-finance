package yokwe.finance.stock.jp;

import java.util.ArrayList;
import java.util.function.Function;
import java.util.stream.Collectors;

import yokwe.finance.data.jita.StorageJITA;
import yokwe.finance.data.jpx.StorageJPX;
import yokwe.finance.data.jreit.StorageJREIT;
import yokwe.finance.data.moneybu.StorageMoneybu;
import yokwe.finance.data.type.StockCodeJP;
import yokwe.finance.data.type.StockInfoJP;
import yokwe.finance.data.type.StockInfoJP.Type;
import yokwe.finance.data.yahoo.StorageYahoo;
import yokwe.util.Makefile;
import yokwe.util.UnexpectedException;
import yokwe.util.update.UpdateBase;

public class UpdateStockInfo extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	protected static Makefile MAKEFILE = Makefile.builder().
		input(StorageJPX.StockCodeNameJPX, StorageJITA.FundInfoJITA, StorageJREIT.JREITInfo, StorageYahoo.CompanyInfoJP, StorageMoneybu.StockInfoMoneybu).
		output(StorageStockJP.StockInfoJP).
		build();

	public static void main(String[] args) {
		callUpdate();
	}

	@Override
	public void update() {
		var stockList      = StorageJPX.StockCodeNameJPX.getList();
		var stockTradeMap  = StorageJPX.StockTradeJPX.getList().stream().collect(Collectors.toMap(o -> o.stockCode, Function.identity()));
		var fundMap        = StorageJITA.FundInfoJITA.getList().stream().filter(o -> !o.stockCode.isEmpty()).collect(Collectors.toMap(o -> o.stockCode, Function.identity()));
		var jreitMap       = StorageJREIT.JREITInfo.getList().stream().collect(Collectors.toMap(o -> o.stockCode, Function.identity()));
		var companyInfoMap = StorageYahoo.CompanyInfoJP.getList().stream().collect(Collectors.toMap(o -> o.stockCode, Function.identity()));
		var moneybuMap     = StorageMoneybu.StockInfoMoneybu.getList().stream().collect(Collectors.toMap(o -> o.stockCode, Function.identity()));


		var list = new ArrayList<StockInfoJP>(stockList.size());

		int count = 0;
		for(var stock: stockList) {
			var stockCode = stock.stockCode;

			if ((++count % 1000) == 1) {
				logger.info("{}  /  {}", count, stockList.size());
			}

			var stockTrade = stockTradeMap.get(stockCode);
			if (stockTrade == null) {
				logger.error("Unexpected stockCode");
				logger.error("  {}!", stock.stockCode);
				throw new UnexpectedException("Unexpected stockCode");
			}

			String isinCode  = stock.isinCode;
			int    tradeUnit = stockTrade.tradeUnit;
			Type   type      = stock.type;
			String sector    = type.simpleType.toString(); // set default value for now
			String industry  = type.simpleType.toString(); // set default value for now
			String name      = stock.name;

			// update sector and industry
			if (type.isETF() || type.isETN()) {
				var foreignRegistered = !isinCode.startsWith("JP");
				var moneybu = moneybuMap.get(stockCode);
				if (moneybu == null) {
					var fundInfo = fundMap.get(stockCode);
					if (fundInfo == null) {
						if (foreignRegistered) {
							industry = "ETF-外国籍";
						}
					} else {
						sector   = "ETF-" + fundInfo.investingAsset;
						industry = "ETF-" + fundInfo.investingArea;
					}
				} else {
					sector = (foreignRegistered ? "外国籍-" : "") + type.simpleType.name();
					industry = moneybu.category;
				}
			} else if (type.isREIT() || type.isInfra()) {
				var jreitInfo = jreitMap.get(stockCode);
				if (jreitInfo != null) {
					industry = "REIT-" + jreitInfo.category.replace(" ", "");
				}
			} else if (StockCodeJP.isPreferredStock(stockCode)) {
				sector    = "PREF";
				industry  = "PREF";
			} else {
				var companyInfo = companyInfoMap.get(stockCode);
				if (companyInfo != null) {
					sector    = companyInfo.sector;
					industry  = companyInfo.industry;
				} else {
					sector    = "*" + type + "*";
					industry  = "*" + type + "*";
				}
			}

			var stockInfo = new StockInfoJP(stockCode, isinCode, tradeUnit, type, sector, industry, name);
			list.add(stockInfo);
		}

		save(list, StorageStockJP.StockInfoJP); // use save for make
	}

}
