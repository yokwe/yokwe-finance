package yokwe.finance.data.jpx;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import yokwe.finance.data.type.StockPrice;
import yokwe.finance.data.type.StockCodeJP;
import yokwe.util.FileUtil;
import yokwe.util.Makefile;
import yokwe.util.Storage;
import yokwe.util.http.HttpUtil;
import yokwe.util.json.JSON;
import yokwe.util.update.UpdateBase;

public class UpdatePriceHistoryMonth extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static Makefile MAKEFILE = Makefile.builder().
		input(StorageJPX.StockCodeNameJPX).
		output(StorageJPX.PriceHistoryMonthCSV).
		build();

	public static void main(String[] args) {
		callUpdate();
	}

	@Override
	public void update() {
		this.gracePeriod = Duration.ofHours(20);

		var stockList = StorageJPX.StockCodeNameJPX.getList();
		stockList.removeIf(o -> !o.isinCode.startsWith("JP"));
		logger.info("stockList {}", stockList.size());

		{
			// delete unknown file
			var validFileSet = stockList.stream().map(o -> loadSaveJSON.getFile(o.stockCode)).collect(Collectors.toSet());
			FileUtil.deleteFile(loadSaveJSON.getDir(), o -> !validFileSet.contains(o));
		}
		{
			// delete unknown file
			var validFileSet = stockList.stream().map(o -> loadSaveCSV.getFile(o.stockCode)).collect(Collectors.toSet());
			FileUtil.deleteFile(loadSaveCSV.getDir(), o -> !validFileSet.contains(o));
		}

		download(stockList);
		update(stockList);
	}

	private static final Storage.LoadSaveDirectoryString      loadSaveJSON = StorageJPX.PriceHistoryMonthJSON;
	private static final Storage.LoadSaveDirectoryList<StockPrice> loadSaveCSV  = StorageJPX.PriceHistoryMonthCSV;

	void download(List<StockCodeName> stockList) {
		var http = HttpUtil.getInstance().withCharset("SHIFT_JIS");

		var list = new ArrayList<StockCodeName>(stockList.size());
		for(var e: stockList) {
			if (needsUpdate(loadSaveJSON.getFile(e.stockCode))) {
				list.add(e);
			}
		}
		logger.info("download  {}", list.size());

		int count = 0;
		for(var e: list) {
			if ((++count % 100) == 1) {
				logger.info("{}  /  {}", count, list.size());
			} else {
//				logger.info("{}  /  {}", count, list.size());
			}
			var stockCode = e.stockCode;

			var url = getURL(stockCode);
			var string = http.downloadStringOrNull(url);
			if (string != null) {
				loadSaveJSON.save(stockCode, string);
				// sanity check
				JSON.unmarshal(PriceHistory.Month.class, string);
			} else {
				logger.warn("download failed  {}", stockCode);
			}
		}
	}
	private static final String URL_TEMPLATE  = "https://quote.jpx.co.jp/jpxhp/chartapi/jcgi/qjsonp.cgi?F=json/ja_stk_hist_m&quote=%s/T";
	private String getURL(String stockCode) {
		return String.format(URL_TEMPLATE, StockCodeJP.toStockCode4(stockCode));
	}

	void update(List<StockCodeName> stockList) {
		var list = new ArrayList<StockCodeName>(stockList.size());
		for(var e: stockList) {
			if (needsUpdate(loadSaveCSV.getFile(e.stockCode))) {
				list.add(e);
			}
		}
		logger.info("update    {}", list.size());

		int count = 0;
		for(var e: list) {
			if ((++count % 100) == 1) {
				logger.info("{}  /  {}", count, list.size());
			} else {
//				logger.info("{}  /  {}", count, list.size());
			}
			var stockCode = e.stockCode;

			var string = loadSaveJSON.load(stockCode);
			if (string != null) {
				var priceList = JSON.unmarshal(PriceHistory.Month.class, string).toPriceHistory();
				loadSaveCSV.save(stockCode, priceList);
			} else {
				logger.warn("load failed  {}", stockCode);
			}
		}

		loadSaveCSV.touch();
	}
}
