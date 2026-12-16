package yokwe.finance.data.jpx;

import java.math.BigDecimal;
import java.time.Duration;

import yokwe.finance.data.type.StockCodeJP;
import yokwe.util.Makefile;
import yokwe.util.StringUtil;
import yokwe.util.URLUtil;
import yokwe.util.http.HttpUtil;
import yokwe.util.libreoffice.LibreOffice;
import yokwe.util.libreoffice.Sheet;
import yokwe.util.libreoffice.SpreadSheet;
import yokwe.util.update.UpdateBase;

public class UpdateMarketMaker extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static Makefile MAKEFILE = Makefile.builder().
		input().
		output(StorageJPX.MarketMakerCSV).
		build();


	public static void main(String[] args) {
		callUpdate();
	}

	@Override
	public void update() {
		gracePeriod = Duration.ofDays(1);

		downloadFile();
		updateFile();
	}

	void downloadFile() {
		if (needsUpdate(StorageJPX.MarketMakerXLSX)) {
			var url  = "https://www.jpx.co.jp/equities/products/etfs/market-making/nlsgeu000002vwg1-att/nlsgeu0000033egt.xlsx";
			var data = HttpUtil.getInstance().downloadRaw(url);
			logger.info("save  {}  {}", data.length, StorageJPX.MarketMakerXLSX);
			StorageJPX.MarketMakerXLSX.save(data);
		}
	}

	void updateFile() {
		{
			try {
				LibreOffice.initialize();

				var url = URLUtil.toURL(StorageJPX.MarketMakerXLSX.getFile());
				try (SpreadSheet spreadSheet = new SpreadSheet(url, true)) {
					var list = Sheet.extractSheet(spreadSheet, MarketMaker.class);

					{
						String lastType = null;
						for(var e: list) {
							if (e.category == null) {
								e.category = lastType;
							} else {
								lastType = e.category;
							}
							if (e.stockCode.endsWith(".0")) {
								e.stockCode = e.stockCode.replace(".0", "");
							}
							e.stockCode = StockCodeJP.toStockCode5(e.stockCode); // make 5 digits
							{
								var minimuOffer = new BigDecimal(e.minimumOffer).stripTrailingZeros();
								e.minimumOffer = minimuOffer.toPlainString();
							}
							if (e.liquidityTier.endsWith(".0")) {
								e.liquidityTier = e.liquidityTier.replace(".0", "");
							}
							if (e.incentiveBPS.endsWith(".0")) {
								e.incentiveBPS = e.incentiveBPS.replace(".0", "");
							}

							// remove new line in index name
							if (e.index.contains("\n")) {
								e.index = e.index.replace("\n", "");
							};

							// change to full with character
							e.name       = StringUtil.toFullWidth(e.name);
							e.index      = StringUtil.toFullWidth(e.index);
							e.management = StringUtil.toFullWidth(e.management);
						}
					}

					logger.info("save  {}  {}", list.size(), StorageJPX.MarketMakerCSV);
					StorageJPX.MarketMakerCSV.save(list);
				}
			} finally {
				LibreOffice.terminate();
			}
		}
	}
}
