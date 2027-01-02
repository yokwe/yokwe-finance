package yokwe.finance.report.etf;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import yokwe.finance.data.analysis.StorageAnalysis;
import yokwe.finance.data.jpx.StorageJPX;
import yokwe.finance.data.moneybu.StorageMoneybu;
import yokwe.finance.fund.jp.StorageFundJP;
import yokwe.finance.report.stats.list.Range;
import yokwe.finance.report.stats.list.StatsETF;
import yokwe.finance.stock.jp.StorageStockJP;
import yokwe.util.FileUtil;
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
			StorageAnalysis.ForeignTaxAdjusted,
			StorageJPX.MarketMakerCSV,
			StorageStockJP.StockInfoJP,
			StorageFundJP.FundInfo,
			StorageMoneybu.StockInfoMoneybu,

			StorageStockJP.StockPrice,
			StorageStockJP.StockDiv,
			StorageFundJP.FundPrice,
			StorageFundJP.FundDiv
			).
		output(StorageReportETF.ReportODS).
		build();

	public static void main(String[] args) {
		logger.info("START");

		callUpdate();

		logger.info("STOP");
	}

	@Override
	public void update() {
		var taxAdjustedSet = StorageAnalysis.ForeignTaxAdjusted.getList().stream().map(o -> o.stockCode).collect(Collectors.toSet());
		var marketMakerMap = StorageJPX.MarketMakerCSV.getList().stream().collect(Collectors.toMap(o -> o.stockCode, Function.identity()));
		var stockInfoMap   = StorageStockJP.StockInfoJP.getList().stream().collect(Collectors.toMap(o -> o.stockCode, Function.identity()));
		var fundInfoMap    = StorageFundJP.FundInfo.getList().stream().filter(o -> !o.stockCode.isEmpty()).collect(Collectors.toMap(o -> o.isinCode, Function.identity()));
		var moneybuMap     = StorageMoneybu.StockInfoMoneybu.getList().stream().collect(Collectors.toMap(o -> o.stockCode, Function.identity()));
		var scaleMap       = StorageStockJP.FundFactor.getList().stream().collect(Collectors.toMap(o -> o.stockCode, o -> o.factor.scale()));

		logger.info("taxAdjust    {}", taxAdjustedSet.size());
		logger.info("stockInfo    {}", stockInfoMap.size());
		logger.info("fundInfo     {}", fundInfoMap.size());
		logger.info("marketMaker  {}", marketMakerMap.size());
		logger.info("moneybu      {}", moneybuMap.size());

		var fundInfoList = StorageFundJP.FundInfo.getList();
		logger.info("fundInfoList {}", fundInfoList.size());
		fundInfoList.removeIf(o -> o.stockCode.isEmpty());
		logger.info("fundInfoList {}", fundInfoList.size());

		var list = new ArrayList<ReportForm>(fundInfoList.size());

		var range = new Range(12, 0);

		int count  = 0;
		int countA = 0;
		int countB = 0;
		int countC = 0;
		int countD = 0;

		for(var fundInfo: fundInfoList) {
			var stockCode = fundInfo.stockCode;
			var isinCode  = fundInfo.isinCode;
			var name      = fundInfo.name;

			if ((++count % 50) == 1) {
				logger.info("{} / {}  {}", count, fundInfoList.size(), stockCode);
			} else {
//				logger.info("{} / {}  {}", count, fundInfoList.size(), stockCode);
			}

			var stockPriceList = StorageStockJP.StockPrice.getList(stockCode);
			var stockDivList   = StorageStockJP.StockDiv.getList(stockCode);
			var fundPriceList  = StorageFundJP.FundPrice.getList(isinCode);
			var fundDivList    = StorageFundJP.FundDiv.getList(isinCode);

			// apply scale if necessary
			final int scale = scaleMap.containsKey(stockCode) ? scaleMap.get(stockCode) : 0;
			if (scale != 0) {
				for(var e: fundPriceList) {
					e.price = e.price.movePointLeft(scale);
				}
				for(var e: fundDivList) {
					e.value = e.value.movePointLeft(scale);
				}
			}

//			if (stockPriceList.size() < 14) {
//				logger.warn("stockPriceList is too small  {}", stockPriceList.size());
//				continue;
//			}
//			if (fundPriceList.size() < 14) {
//				logger.warn("fundPriceList  is too small  {}", fundPriceList.size());
//				continue;
//			}

			var stockInfo = stockInfoMap.get(stockCode);
			if (stockInfo == null) {
				throw new UnexpectedException("Unexpected");
			}


			var lastStockPrice = stockPriceList.getLast();
			var lastFundPrice  = fundPriceList.getLast();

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


			var stats = new StatsETF(stockCode, stockPriceList, stockDivList, fundPriceList, fundDivList);
			if (!stats.fund.contains(range)) {
				logger.warn("not contains  {}  {}  {}", stockCode, stats.fund, name);
			}

			{
//				var priceList = stockPriceList.stream().map(o -> new DailyValue(o.date, o.price)).toList();
//				var stats = WeeklyStockStats.getInstance(stockCode, priceList, divList);
			}

			var form = new ReportForm();

			form.stockCode  = fundInfo.stockCode;
			form.isinCode   = fundInfo.isinCode;
			form.fundCode   = fundInfo.fundCode;
			form.name       = fundInfo.name;
			form.management = fundInfo.management;
			form.inception  = fundInfo.inceptionDate;
			form.age        = new BigDecimal(durationInYearMonth(fundInfo.inceptionDate, lastStockPrice.date));
			form.index      = marketMaker.index;

			form.area       = fundInfo.investingArea;
			form.asset      = SIMPLE_CATEGORY_MAP.get(moneybu.category);
			form.foreignTax = taxAdjustedSet.contains(fundInfo.stockCode) ? "Y" : "N";

			form.expenseRatio   = fundInfo.expenseRatio;
			form.settlementDate = fundInfo.settlementDate;

			form.minInvest = lastStockPrice.price.multiply(new BigDecimal(stockInfo.tradeUnit));
			form.nav       = lastFundPrice.nav;
			form.liquidity = stockInfo.liquidity;
			form.mm        = marketMaker.type.toString();
			form.inav      = moneybu.inav ? "1" : "0";

			var divFreq    = fundInfo.divFreq;
			var divCount   = stats.fund.divCount(range);
			var divValue   = stats.fund.divValue(range);

			form.divc      = divFreq;
			form.divList   = divCount;

			if (moneybu.hasDivYield()) {
				countA++;
				form.divYield  = moneybu.divYield;
//				logger.info("AA  {}  {}  {}  {}", stockCode, 0, lastPrice.close.toPlainString(), info.divYield.toPlainString());
			} else {
				form.divYield = BigDecimal.ONE.negate();

				if (form.divList == 0) {
					countB++;
					// no dividend
				} else if (form.divList < form.divc) {
					countC++;
					// less than one year dividend
					// convert to one year divValue
					var numerator   = divValue.multiply(BigDecimal.valueOf(divFreq));
					var denominator = lastStockPrice.price.multiply(BigDecimal.valueOf(divCount));

					form.divYield = numerator.divide(denominator, 4, RoundingMode.HALF_EVEN);
//					logger.info("CC  {}  {}  {}  {}", stockCode, divValue.toPlainString(), lastPrice.close, info.divYield.toPlainString());
				} else {
					countD++;
					// more than one year dividend

					form.divYield = divValue.divide(lastStockPrice.price, 4, RoundingMode.HALF_EVEN);
//					logger.info("DD  {}  {}  {}  {}", stockCode, divValue.toPlainString(), lastPrice.close, info.divYield.toPlainString());
				}
			}

			if (stockDivList.isEmpty()) {
				form.divYieldLast = BigDecimal.ONE.negate();
			} else {
				form.divYieldLast = stockDivList.getLast().value.multiply(BigDecimal.valueOf(form.divc)).divide(lastStockPrice.price, 4, RoundingMode.HALF_EVEN);
			}

			list.add(form);
		}

		logger.info("countA  {}", countA);
		logger.info("countB  {}", countB);
		logger.info("countC  {}", countC);
		logger.info("countD  {}", countD);

		logger.info("save  {}  {}", list.size(), StorageReportETF.ReportCSV.getFile());
		StorageReportETF.ReportCSV.saveWithNull(list);

		report(list);
	}

	static final Map<String, String> SIMPLE_CATEGORY_MAP = Map.ofEntries(
		Map.entry("アクティブ運用型ETF",		"アクティブ"),
		Map.entry("インバース商品",			"インバース"),
		Map.entry("エンハンスト型ETF",			"エンハンスト"),
		Map.entry("ボラティリティETF",			"ボラティリティ"),
		Map.entry("レバレッジ商品",			"レバレッジ"),
		Map.entry("外国株ETF",				"外国株"),
		Map.entry("外国株ETN",				"外国株"),
		Map.entry("外国債券ETF",				"外国債券"),
		Map.entry("国内株ETF",				"国内株"),
		Map.entry("国内株ETN",				"国内株"),
		Map.entry("国内債券ETF",				"国内債券"),
		Map.entry("商品（外国投資法人債）ETF",	"商品（外国投資法人債）"),
		Map.entry("商品ETF",					"商品"),
		Map.entry("不動産ETF",				"不動産"),
		Map.entry("不動産ETN",				"不動産")
	);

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

		var oldFile = StorageReportETF.ReportODS.getFile();
		var newFile = StorageReportETF.ReportODS.getFile(LocalDateTime.now());
		logger.info("copy {} to {}", oldFile, newFile);
		FileUtil.copy(oldFile, newFile);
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
