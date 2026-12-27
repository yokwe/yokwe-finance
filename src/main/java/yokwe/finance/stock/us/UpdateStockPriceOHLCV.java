package yokwe.finance.stock.us;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import yokwe.finance.data.nyse.Quotes;
import yokwe.finance.data.nyse.Quotes.QuoteHistory;
import yokwe.finance.data.type.StockPriceDay;
import yokwe.util.FileUtil;
import yokwe.util.Makefile;
import yokwe.util.json.JSON;
import yokwe.util.update.UpdateBase;

public class UpdateStockPriceOHLCV extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	protected static Makefile MAKEFILE = Makefile.builder().
		input(StorageStockUS.StockInfoUS, StorageStockUS.Quotes).
		output(StorageStockUS.StockPriceOHLCV).
		build();

	public static void main(String[] args) throws IOException {
		callUpdate();
	}

	@Override
	public void update() {
		var stockInfoList = StorageStockUS.StockInfoUS.getList();
		logger.info("stockInfoList  {}", stockInfoList.size());

		// delete unknonwn
		{
			logger.info("delete unknown");
			Set<String> validNameSet = stockInfoList.stream().map(o -> o.stockCode).collect(Collectors.toSet());
			StorageStockUS.StockPriceOHLCV.deleteUnknownFile(validNameSet, false);
		}

		int count = 0;
		for(var stockInfo: stockInfoList) {
			var symbol = stockInfo.stockCode;

			if ((++count % 1000) == 1) {
				logger.info("{}  /  {}", count - 1, stockInfoList.size());
			} else {
//				logger.info("{}  /  {}", count - 1, stockInfoList.size());
			}

			var file = StorageStockUS.Quotes.getFile(symbol);
			if (!file.exists()) {
				logger.info("no file  {}", file.getPath());
				continue;
			}

			var string = FileUtil.read().file(file);
			var quotes = JSON.unmarshal(Quotes.class, string);
			var quoteHistory= quotes.quoteHistory;

			if (quoteHistory == null) {
				logger.warn("quoteHistory is null {}  {}", symbol, stockInfo.name);
				continue;
			}

//			if (!symbol.equals(quoteHistory.symbol)) {
//				logger.warn("symbol not eauals {}  {}", symbol, quoteHistory.symbol);
//				continue;
//			}

			var ohlcvList = Arrays.stream(quoteHistory.historyList).map(o -> toOHLCV(o)).collect(Collectors.toList());
			StorageStockUS.StockPriceOHLCV.save(symbol, ohlcvList);
		}

		StorageStockUS.StockPriceOHLCV.touch();
	}

	private StockPriceDay toOHLCV(QuoteHistory.History history) {
		LocalDate  date   = LocalDate.parse(history.date, HISTORY_DATE);
		BigDecimal open   = new BigDecimal(history.open);
		BigDecimal high   = new BigDecimal(history.high);
		BigDecimal low    = new BigDecimal(history.low);
		BigDecimal close  = new BigDecimal(history.close);
		long       volume = Long.parseLong(history.volume);
		return new StockPriceDay(date, open, high, low, close, volume);
	}
	private static DateTimeFormatter HISTORY_DATE = DateTimeFormatter.ofPattern("yyyy/MM/dd"); // 2021/07/14

}
