package yokwe.finance.report.etf;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import yokwe.finance.data.analysis.StorageAnalysis;
import yokwe.finance.data.fund.jp.StorageFundJP;
import yokwe.finance.data.provider.jita.StorageJITA;
import yokwe.finance.data.provider.jpx.StorageJPX;
import yokwe.finance.data.provider.moneybu.StorageMoneybu;
import yokwe.finance.data.stock.jp.StorageStockJP;
import yokwe.finance.data.type.DailyValue;
import yokwe.util.Makefile;
import yokwe.util.StringUtil;
import yokwe.util.UnexpectedException;
import yokwe.util.libreoffice.LibreOffice;
import yokwe.util.libreoffice.Sheet;
import yokwe.util.libreoffice.SpreadSheet;
import yokwe.util.update.UpdateBase;

public class UpdateReport extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static Makefile MAKEFILE = Makefile.builder().
		input(
			StorageJPX.StockTradeJPX,
			StorageJPX.MarketMakerCSV,
			StorageJPX.PriceHistoryDayCSV,
			StorageStockJP.StockInfoJP,
			StorageStockJP.StockDiv,
			StorageFundJP.FundInfo,
			StorageFundJP.FundNAV,
			StorageAnalysis.ForeignTaxAdjusted,
			StorageMoneybu.StockInfoMoneybu
			).
		output(StorageReportETF.ReportCSV, StorageReportETF.ReportODS).
		build();

	public static void main(String[] args) {
		logger.info("START");

		callUpdate();

		logger.info("STOP");
	}

	@Override
	public void update() {
		var taxAdjustedSet = StorageAnalysis.ForeignTaxAdjusted.getList().stream().map(o -> o.stockCode).collect(Collectors.toSet());
		var liquidityMap   = StorageJPX.StockTradeJPX.getList().stream().collect(Collectors.toMap(o -> o.stockCode, o -> o.liquidity));
		var marketMakerMap = StorageJPX.MarketMakerCSV.getList().stream().collect(Collectors.toMap(o -> o.stockCode, Function.identity()));
		var stockInfoMap   = StorageStockJP.StockInfoJP.getList().stream().collect(Collectors.toMap(o -> o.stockCode, Function.identity()));
		var fundInfoMap    = StorageFundJP.FundInfo.getList().stream().filter(o -> !o.stockCode.isEmpty()).collect(Collectors.toMap(o -> o.isinCode, Function.identity()));
		var moneybuMap     = StorageMoneybu.StockInfoMoneybu.getList().stream().collect(Collectors.toMap(o -> o.stockCode, Function.identity()));

		logger.info("taxAdjust   {}", taxAdjustedSet.size());
		logger.info("liquidity   {}", liquidityMap.size());
		logger.info("stockInfo   {}", stockInfoMap.size());
		logger.info("fundInfo    {}", fundInfoMap.size());
		logger.info("marketMaker {}", marketMakerMap.size());
		logger.info("moneybu     {}", moneybuMap.size());

		var stockList = StorageFundJP.FundInfo.getList().stream().filter(o -> !o.stockCode.isEmpty()).collect(Collectors.toList());
		logger.info("stockList  {}", stockList.size());
		stockList.removeIf(o -> !moneybuMap.containsKey(o.stockCode));
		logger.info("stockList  {}", stockList.size());

		var list = new ArrayList<ReportForm>(stockList.size());

		int countA = 0;
		int countB = 0;
		int countC = 0;
		int countD = 0;

		int countE = 0;
		int countF = 0;
		int countG = 0;

		for(var e: stockList) {
			var stockCode = e.stockCode;
			var isinCode  = e.isinCode;

			var priceOHLCVList = StorageJPX.PriceHistoryDayCSV.getList(stockCode);

			var priceList = priceOHLCVList.stream().map(o -> new DailyValue(o.date, o.close)).collect(Collectors.toList());
			var navList   = StorageFundJP.FundNAV.getList(isinCode);
			var divList   = StorageStockJP.StockDiv.getList(stockCode);

			// create divList from fundDivLst if possible
			{
				var fundDivList = StorageJITA.FundDiv.getList(isinCode);

				if (!divList.isEmpty() && !fundDivList.isEmpty()) {
					DailyValue stockDiv = null;
					DailyValue fundDiv  = null;

					// find non zero in divList
					for(var ee: divList.reversed()) {
						if (ee.value.compareTo(BigDecimal.ZERO) != 0) {
							stockDiv = ee;
							break;
						}
					}
					// find correspondence element of fundDivList
					if (stockDiv != null) {
						for(var ee: fundDivList) {
							if (ee.date.equals(stockDiv.date)) {
								fundDiv = ee;
								break;
							}
						}
					}

					if (stockDiv != null && fundDiv != null) {
						countE++;
						var factor = stockDiv.value.divide(fundDiv.value, 5, RoundingMode.HALF_EVEN).stripTrailingZeros();
//						logger.info("AA  {}  {}  {}  {}  {}", stockCode, stockDiv.date, stockDiv.value, fundDiv.value, factor.toPlainString());
//						logger.info("AA  {}  {}  {}  {}", stockCode, divList.size(), fundDivList.size(), factor.toPlainString());
						divList = fundDivList.stream().map(o -> new DailyValue(o.date, o.value.multiply(factor).stripTrailingZeros())).collect(Collectors.toList());
					} else {
						countF++;
					}
				} else {
					countG++;
				}
			}

			var lastPrice = priceList.getLast();

			var stockInfo = stockInfoMap.get(stockCode);
			if (stockInfo == null) {
				logger.error("unexpected stockCode");
				logger.error("  {}!", stockCode);
				throw new UnexpectedException("unexpected stockCode");
			}

			var fundInfo = fundInfoMap.get(isinCode);
			if (fundInfo == null) {
				logger.error("unexpected isinCode");
				logger.error("  {}!", isinCode);
				throw new UnexpectedException("unexpected isinCode");
			}

			var liquidity = liquidityMap.get(stockCode);
			if (liquidity == null) {
				logger.error("unexpected stockCode");
				logger.error("  {}!", isinCode);
				throw new UnexpectedException("unexpected stockCode");
			}

			var marketMaker = marketMakerMap.get(stockCode);
			if (marketMaker == null) {
				logger.error("unexpected stockCode");
				logger.error("  {}!", stockCode);
				throw new UnexpectedException("unexpected stockCode");
			}

			var moneybu = moneybuMap.get(stockCode);
			if (moneybu == null) {
				logger.error("unexpected stockCode");
				logger.error("  {}!", stockCode);
				throw new UnexpectedException("unexpected stockCode");
			}

			var info = new ReportForm();

			info.stockCode  = e.stockCode;
			info.isinCode   = e.isinCode;
			info.fundCode   = e.fundCode;
			info.name       = e.name;
			info.management = StringUtil.toFullWidth(marketMaker.managementCompany);
			info.inception  = e.inceptionDate;
			info.age        = durationInYearMonth(fundInfo.inceptionDate, lastPrice.date);
			info.index      = StringUtil.toFullWidth(marketMaker.indexName.strip());

			info.area       = e.investingAsset;
			info.asset      = e.investingArea;
			info.foreignTax = taxAdjustedSet.contains(e.stockCode) ? "Y" : "N";

			info.expenseRatio   = e.expenseRatio;
			info.settlementDate = e.settlementDate;

			info.minInvest = lastPrice.value.multiply(new BigDecimal(stockInfo.tradeUnit));
			info.nav       = navList.getLast().value;
			info.liquidity = liquidity;
			info.mm        = marketMaker.type.toString();
			info.inav      = moneybu.inav ? "1" : "0";

			info.divc           = e.divFreq;
			info.divList        = divList.size();

			if (moneybu.hasDivYield()) {
				countA++;
				info.divYield  = moneybu.divYield;
//				logger.info("AA  {}  {}  {}  {}", stockCode, 0, lastPrice.close.toPlainString(), info.divYield.toPlainString());
			} else {
				info.divYield = BigDecimal.ONE.negate();

				var divListSize = divList.size();
				if (divListSize == 0) {
					countB++;
					// no dividend
				} else if (divListSize < info.divc) {
					countC++;
					// less than one year dividend
					var divValue = BigDecimal.ZERO;
					for(var i = 0; i < divListSize; i++) {
						divValue = divValue.add(divList.get(i).value);
					}
					// convert to one year divValue
					var numerator   = divValue.multiply(BigDecimal.valueOf(info.divc));
					var denominator = lastPrice.value.multiply(BigDecimal.valueOf(divListSize));

					info.divYield = numerator.divide(denominator, 4, RoundingMode.HALF_EVEN);
//					logger.info("CC  {}  {}  {}  {}", stockCode, divValue.toPlainString(), lastPrice.close, info.divYield.toPlainString());
				} else {
					countD++;
					// more than one year dividend
					var divValue = BigDecimal.ZERO;
					for(var i = 0; i < info.divc; i++) {
						var n = divListSize - info.divc;
						divValue = divValue.add(divList.get(n).value);
					}

					info.divYield = divValue.divide(lastPrice.value, 4, RoundingMode.HALF_EVEN);
//					logger.info("DD  {}  {}  {}  {}", stockCode, divValue.toPlainString(), lastPrice.close, info.divYield.toPlainString());
				}
			}

			if (divList.isEmpty()) {
				info.divYieldLast = BigDecimal.ONE.negate();
			} else {
				info.divYieldLast = divList.getLast().value.multiply(BigDecimal.valueOf(info.divc)).divide(lastPrice.value, 4, RoundingMode.HALF_EVEN);
			}


			list.add(info);
		}

		logger.info("countA  {}", countA);
		logger.info("countB  {}", countB);
		logger.info("countC  {}", countC);
		logger.info("countD  {}", countD);

		logger.info("countE  {}", countE);
		logger.info("countF  {}", countF);
		logger.info("countG  {}", countG);

		logger.info("save  {}  {}", list.size(), StorageReportETF.ReportCSV.getFile());
		StorageReportETF.ReportCSV.saveWithNull(list);

		report(list);
	}

	void report(List<ReportForm> reportList) {
		String urlReport = StringUtil.toURLString(StorageReportETF.ReportODS.getFile());
		logger.info("urlReport {}", urlReport);
		logger.info("docLoad   {}", URL_TEMPLATE);
		try {
			// start LibreOffice process
			LibreOffice.initialize();

			SpreadSheet docLoad = new SpreadSheet(URL_TEMPLATE, true);
			SpreadSheet docSave = new SpreadSheet();

			String sheetName = Sheet.getSheetName(ReportForm.class);
			logger.info("sheet     {}", sheetName);
			docSave.importSheet(docLoad, sheetName, docSave.getSheetCount());
			Sheet.fillSheet(docSave, reportList);

			// remove first sheet
			docSave.removeSheet(docSave.getSheetName(0));

			docSave.store(urlReport);
			logger.info("output    {}", urlReport);

			docLoad.close();
			logger.info("close     docLoad");
			docSave.close();
			logger.info("close     docSave");
		} finally {
			// stop LibreOffice process
			LibreOffice.terminate();
		}
	}
	private static final String URL_TEMPLATE  = StringUtil.toURLString(new File("data/form/REPORT-ETF.ods"));


	private static String durationInYearMonth(LocalDate startDate, LocalDate endDate) {
		// startDate and endDate is inclusive
		if (startDate.isAfter(endDate)) {
			return "0.00";
		} else {
			LocalDate endDatePlusOne = endDate.plusDays(1);
			Period    period         = startDate.until(endDatePlusOne);
			return String.format("%d.%02d", period.getYears(), period.getMonths());
		}
	}

}
