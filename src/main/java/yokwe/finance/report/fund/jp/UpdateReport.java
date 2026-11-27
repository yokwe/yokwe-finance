package yokwe.finance.report.fund.jp;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import yokwe.finance.data.analysis.StorageAnalysis;
import yokwe.finance.data.fund.jp.StorageFundJP;
import yokwe.finance.data.provider.click.StorageClick;
import yokwe.finance.data.provider.nikkei.StorageNikkei;
import yokwe.finance.data.provider.nikko.StorageNikko;
import yokwe.finance.data.provider.rakuten.StorageRakuten;
import yokwe.finance.data.provider.smtb.StorageSMTB;
import yokwe.finance.data.provider.sony.StorageSony;
import yokwe.finance.report.stats.MonthlyStats;
import yokwe.finance.report.stats.online.BigDecimalSMA;
import yokwe.util.FileUtil;
import yokwe.util.Makefile;
import yokwe.util.MarketHoliday;
import yokwe.util.StringUtil;
import yokwe.util.libreoffice.LibreOffice;
import yokwe.util.libreoffice.Sheet;
import yokwe.util.libreoffice.SpreadSheet;
import yokwe.util.update.UpdateBase;

public class UpdateReport extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static Makefile MAKEFILE = Makefile.builder().
			input(
					StorageAnalysis.ForeignTaxAdjusted,
					StorageFundJP.FundInfo,
					StorageFundJP.FundDiv,
					StorageFundJP.FundPrice,
					StorageFundJP.NISAInfo,
					StorageNikko.TradingFundJPNikko,
					StorageRakuten.TradingFundJPRakuten,
					StorageSMTB.TradingFundJPSMTB,
					StorageSony.TradingFundJPSony,
					StorageClick.TradingFundJPClick,
					StorageNikkei.FundDivInfo
				).
			output(StorageReportFundJP.ReportODS).
			build();

	public static void main(String[] args) {
		callUpdate();
	}

	private static final String     URL_TEMPLATE  = StringUtil.toURLString(new File("data/form/FUND_STATS.ods"));
	private static final LocalDate  LAST_DATE_OF_LAST_MONTH = LocalDate.now().withDayOfMonth(1).minusDays(1);
	private static final BigDecimal CONSUMPTION_TAX_RATE    = new BigDecimal("1.1"); // 10 percent

	@Override
	public void update() {
		var list = getReportList();
		// save ods
		generateReport(list);
//		// save csv
//		{
//			var file = StorageReportFundJP.ReportCSV.getFile();
//			logger.info("save  {}  {}", list.size(), file.getPath());
//			CSVUtil.write(ReportForm.class).file(file, list);
//		}
		// copy files
		{
			var oldFile = StorageReportFundJP.ReportODS.getFile();
			var newFile = StorageReportFundJP.ReportODS.getFile(LocalDateTime.now());
			logger.info("copy {} to {}", oldFile, newFile);
			FileUtil.copy(oldFile, newFile);
		}
	}
	private List<ReportForm> getReportList() {
		var dateStop  = MarketHoliday.JP.getLastTradingDate();
		logger.info("dateStop  {}", dateStop);

		var list = new ArrayList<ReportForm>();
		var nisaInfoMap  = StorageFundJP.NISAInfo.getList().stream().collect(Collectors.toMap(o -> o.isinCode, Function.identity()));
		var fundInfoList = StorageFundJP.FundInfo.getList();

		var fundDivMap   = StorageNikkei.FundDivInfo.getList().stream().collect(Collectors.toMap(o -> o.isinCode, Function.identity()));
		var taxSet       = StorageAnalysis.ForeignTaxAdjusted.getList().stream().map(o -> o.stockCode).collect(Collectors.toSet());

		var clickMap     = StorageClick.TradingFundJPClick.getList().stream().collect(Collectors.toMap(o -> o.isinCode, Function.identity()));
		var nikkoMap     = StorageNikko.TradingFundJPNikko.getList().stream().collect(Collectors.toMap(o -> o.isinCode, Function.identity()));
		var rakutenMap   = StorageRakuten.TradingFundJPRakuten.getList().stream().collect(Collectors.toMap(o -> o.isinCode, Function.identity()));
		var smtbMap      = StorageSMTB.TradingFundJPSMTB.getList().stream().collect(Collectors.toMap(o -> o.isinCode, Function.identity()));
		var sonyMap      = StorageSony.TradingFundJPSony.getList().stream().collect(Collectors.toMap(o -> o.isinCode, Function.identity()));

		int countNoPrice    = 0;
		int countNoFundDiv  = 0;
		int count           = 0;

		// remove not trading fund
		{
			var set = new HashSet<String>();
			set.addAll(clickMap.keySet());
			set.addAll(nikkoMap.keySet());
			set.addAll(rakutenMap.keySet());
			set.addAll(smtbMap.keySet());
			set.addAll(sonyMap.keySet());

			logger.info("fundInfoList  {}", fundInfoList.size());
			// remove entry if it is fund and it is not trading fund
			fundInfoList.removeIf(o -> o.stockCode.isEmpty() && !set.contains(o.isinCode));
			logger.info("fundInfoList  {}", fundInfoList.size());
		}

		for(var fundInfo: fundInfoList) {
			var isinCode  = fundInfo.isinCode;

			if ((++count % 500) == 1) {
				logger.info("{} / {}  {}", count, fundInfoList.size(), isinCode);
			} else {
//				logger.info("{} / {}  {}", count, fundInfoList.size(), isinCode);
			}

			MonthlyStats  monthlyStats;
			{
				var priceList = StorageFundJP.FundPrice.getList(isinCode);
				if (priceList.isEmpty()) {
					countNoPrice++;
					continue;
				}

				var divList   = MonthlyStats.getDivList(priceList, StorageFundJP.FundDiv.getList(isinCode));

				// Modify priceList to set moving average of priceList
				{
					var size = 7;
					var sma = new BigDecimalSMA(size);

					for(int index = 0; index < priceList.size(); index++) {
						var e = priceList.get(index);
						e.value = sma.apply(e.value);
					}
				}

				monthlyStats = MonthlyStats.getInstance(isinCode, priceList, divList);
			}

			BigDecimal    nav = fundInfo.totalNetAssets;

			ReportForm report = new ReportForm();
			report.isinCode  = fundInfo.isinCode;
			report.fundCode  = fundInfo.fundCode;
			report.stockCode = fundInfo.stockCode;

			report.inception  = fundInfo.inceptionDate;
			report.redemption = fundInfo.noRedemptionDate() ? null : fundInfo.redemptionDate;
			report.age        = new BigDecimal(durationInYearMonth(fundInfo.inceptionDate, LAST_DATE_OF_LAST_MONTH));

			// Use toushin category
			report.investingAsset = fundInfo.investingAsset;
			report.investingArea  = fundInfo.investingArea;
			report.taxAdjuettment = taxSet.contains(fundInfo.stockCode) ? "1" : "0";

			report.indexFundType  = fundInfo.indexFundType.replace("該当なし", "アクティブ型").replace("型", "");

			report.expenseRatio = fundInfo.expenseRatio.multiply(CONSUMPTION_TAX_RATE);
			report.buyFeeMax    = fundInfo.buyFeeMax.multiply(CONSUMPTION_TAX_RATE);
			report.nav          = nav;
			report.divc         = BigDecimal.valueOf(fundInfo.divFreq);


			if (monthlyStats != null) {
				{
					int nMonth  = 1;
					int nOffset = 0;

					if (monthlyStats.contains(nMonth, nOffset)) {
						report.rsi14 = BigDecimal.valueOf(monthlyStats.rsi(nMonth, nOffset, 14));
						report.rsi7  = BigDecimal.valueOf(monthlyStats.rsi(nMonth, nOffset,  7));
					}
				}

				// 1 year
				{
					int nMonth  = 12;
					int nOffset = 0;

					if (monthlyStats.contains(nMonth, nOffset)) {
						report.sd1Y    = BigDecimal.valueOf(monthlyStats.risk(nMonth, nOffset));
						report.div1Y   = BigDecimal.valueOf(monthlyStats.dividend(nMonth, nOffset));
						report.yield1Y = BigDecimal.valueOf(monthlyStats.yield(nMonth, nOffset));
						report.ror1Y   = BigDecimal.valueOf(monthlyStats.rateOfReturn(nMonth, nOffset));
					}
				}
				// 3 year
				{
					int nMonth = 36;
					int nOffset = 0;

					if (monthlyStats.contains(nMonth, nOffset)) {
						report.sd3Y    = BigDecimal.valueOf(monthlyStats.risk(nMonth, nOffset));
						report.div3Y   = BigDecimal.valueOf(monthlyStats.dividend(nMonth, nOffset));
						report.yield3Y = BigDecimal.valueOf(monthlyStats.yield(nMonth, nOffset));
						report.ror3Y   = BigDecimal.valueOf(monthlyStats.rateOfReturn(nMonth, nOffset));
					}
				}
				// 5 year
				{
					int nMonth = 60;
					int nOffset = 0;

					if (monthlyStats.contains(nMonth, nOffset)) {
						report.sd5Y    = BigDecimal.valueOf(monthlyStats.risk(nMonth, nOffset));
						report.div5Y   = BigDecimal.valueOf(monthlyStats.dividend(nMonth, nOffset));
						report.yield5Y = BigDecimal.valueOf(monthlyStats.yield(nMonth, nOffset));
						report.ror5Y   = BigDecimal.valueOf(monthlyStats.rateOfReturn(nMonth, nOffset));
					}
				}
				// 10 year
				{
					int nMonth = 120;
					int nOffset = 0;

					if (monthlyStats.contains(nMonth, nOffset)) {
						var sd10Y = monthlyStats.risk(nMonth, nOffset);
						if (Double.isFinite(sd10Y)) {
							report.sd10Y    = BigDecimal.valueOf(monthlyStats.risk(nMonth, nOffset));
							report.div10Y   = BigDecimal.valueOf(monthlyStats.dividend(nMonth, nOffset));
							report.yield10Y = BigDecimal.valueOf(monthlyStats.yield(nMonth, nOffset));
							report.ror10Y   = BigDecimal.valueOf(monthlyStats.rateOfReturn(nMonth, nOffset));
						} else {
							logger.warn("sd10Y is no finite  {}  {}", isinCode, fundInfo.name);
						}
					}
				}

			}

			var yieldError = false;
			{
				var fundDiv = fundDivMap.get(isinCode);
				if (fundDiv == null) {
					countNoFundDiv++;
				} else {
					if (fundDiv.hasScore1Y()) {
						report.divScore1Y = fundDiv.score1Y;
					}
					if (fundDiv.hasScore3Y()) {
						report.divScore3Y = fundDiv.score3Y;
					}
					if (fundDiv.hasScore5Y()) {
						report.divScore5Y = fundDiv.score5Y;
					}
					if (fundDiv.hasScore10Y()) {
						report.divScore10Y = fundDiv.score10Y;
					}

					// FIXME report significant difference of yield
					if (fundDiv.hasDivYield() && report.yield1Y != null) {
						var divYield = fundDiv.divYield.doubleValue() * 100;
						var yield1Y  = report.yield1Y.doubleValue() * 100;
						var diff     = Math.abs(yield1Y - divYield);
						var percent  = diff / yield1Y;
						if (10 < percent) {
							logger.info("{}", String.format("XX  %s  %s  %5s %8.4f%%  %8.4f%%  %8.2f%%  %s", fundInfo.isinCode, fundInfo.fundCode, fundInfo.stockCode, yield1Y, divYield, percent, fundInfo.name));
							yieldError = true;
						}
					}
				}
			}

			report.name     = fundInfo.name;

			if (nisaInfoMap.containsKey(isinCode)) {
				var nisaInfo = nisaInfoMap.get(isinCode);
				report.nisa = nisaInfo.tsumitate ? "1" : "0";
			} else {
				report.nisa = "";
			}


			if (report.stockCode.isEmpty()) {
				// FUND

				// nikko
				if (nikkoMap.containsKey(isinCode)) {
					report.nikko = nikkoMap.get(isinCode).salesFee;
				}
				// rakuten
				if (rakutenMap.containsKey(isinCode)) {
					report.rakuten = rakutenMap.get(isinCode).salesFee;
				}
				// prestia
//				report.prestia = "";
				// smtb
				if (smtbMap.containsKey(isinCode)) {
					report.smtb = smtbMap.get(isinCode).salesFee;
				}
				// sony
				if (sonyMap.containsKey(isinCode)) {
					report.sony = sonyMap.get(isinCode).salesFee;
				}
				// click
				if (clickMap.containsKey(isinCode)) {
					report.click = clickMap.get(isinCode).salesFee;
				}
			} else {
				// ETF
				report.nikko   = BigDecimal.ZERO;
				report.rakuten = BigDecimal.ZERO;
//				report.prestia = "";
//				report.smtb    = "";
//				report.sony    = "";
//				report.click   = "";
			}

			// special case
			if (report.div1Y == null || report.div1Y.compareTo(BigDecimal.ZERO) == 0) {
				report.yield1Y    = null;
				report.divScore1Y = null;
			}
			if (report.div3Y == null || report.div3Y.compareTo(BigDecimal.ZERO) == 0) {
				report.yield3Y    = null;
				report.divScore3Y = null;
			}
			if (report.div5Y == null || report.div5Y.compareTo(BigDecimal.ZERO) == 0) {
				report.yield5Y    = null;
				report.divScore5Y = null;
			}
			if (report.div10Y == null || report.div10Y.compareTo(BigDecimal.ZERO) == 0) {
				report.yield10Y    = null;
				report.divScore10Y = null;
			}

			if (yieldError) {
				report.yield1Y  = null;
				report.yield3Y  = null;
				report.yield5Y  = null;
				report.yield10Y = null;

				report.divScore1Y  = null;
				report.divScore3Y  = null;
				report.divScore5Y  = null;
				report.divScore10Y = null;

				report.ror1Y       = BigDecimal.ONE.negate();
				report.ror3Y       = null;
				report.ror5Y       = null;
				report.ror10Y      = null;
			}

			list.add(report);
		}

		logger.info("fundList        {}", fundInfoList.size());
		logger.info("divScoreMap     {}", fundDivMap.size());
		logger.info("countNoPrice    {}", countNoPrice);
		logger.info("countNoDivScore {}", countNoFundDiv);

		return list;
	}
	private void generateReport(List<ReportForm> reportList) {
		var urlReport = StringUtil.toURLString(StorageReportFundJP.ReportODS.getFile());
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
