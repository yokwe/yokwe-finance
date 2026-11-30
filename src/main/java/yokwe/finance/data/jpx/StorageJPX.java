package yokwe.finance.data.jpx;

import yokwe.finance.data.StorageData;
import yokwe.finance.data.type.CodeName;
import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.StockPrice;
import yokwe.finance.data.type.StockTradeJP;
import yokwe.finance.data.type.StockValueJP;
import yokwe.util.Storage;

public class StorageJPX {
	public static final Storage storage = StorageData.storage.getStorage("jpx");

	// stock price
	public static final Storage.LoadSaveDirectoryList<StockPrice>
		StockPriceOHLCV = new Storage.LoadSaveDirectoryList<StockPrice>(StockPrice.class, storage, "stock-price-ohlcv", o -> o + ".csv");

	// stock div
	public static final Storage.LoadSaveDirectoryList<DailyValue>
		StockDiv = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class, storage, "stock-div", o -> o + ".csv");

	// stock kessan JSON
	public static final Storage.LoadSaveDirectoryString
		KessanJSON = new Storage.LoadSaveDirectoryString(storage, "kessan-json",  o -> o + ".json");

	// stock list JSON
	public static final Storage.LoadSaveDirectoryString
		StockListJSON = new Storage.LoadSaveDirectoryString(storage, "stock-list-json", o -> o + ".json");
	// stock list
	public static final Storage.LoadSaveFileList<CodeName>
		StockListJPX = new Storage.LoadSaveFileList<CodeName>(CodeName.class, storage, "stock-list-jpx.csv");

	// stock detail JSON
	public static final Storage.LoadSaveDirectoryString
		StockDetailJSON = new Storage.LoadSaveDirectoryString(storage, "stock-detail-json",  o -> o + ".json");

	// stock intra JSON
	public static final Storage.LoadSaveDirectoryString
		StockIntraJSON = new Storage.LoadSaveDirectoryString(storage, "stock-intra-json",  o -> o + ".json");

	// stock trade
	public static final Storage.LoadSaveFileList<StockTradeJP>
		StockTradeJPX = new Storage.LoadSaveFileList<StockTradeJP>(StockTradeJP.class, storage, "stock-trade-jpx.csv");

	// stock code name
	public static final Storage.LoadSaveFileList<StockCodeName>
		StockCodeNameJPX = new Storage.LoadSaveFileList<StockCodeName>(StockCodeName.class, storage, "stock-code-name-jpx.csv");

	// stock value
	public static final Storage.LoadSaveFileList<StockValueJP>
		StockValueJPX = new Storage.LoadSaveFileList<StockValueJP>(StockValueJP.class, storage, "stock-value-jpx.csv");

	// etf
	public static final Storage.LoadSaveFileList<CodeName>
		ETF = new Storage.LoadSaveFileList<>(CodeName.class,  storage, "etf.csv");
	// etn
	public static final Storage.LoadSaveFileList<CodeName>
		ETN = new Storage.LoadSaveFileList<>(CodeName.class,  storage, "etn.csv");
	// infra fund
	public static final Storage.LoadSaveFileList<CodeName>
		Infra = new Storage.LoadSaveFileList<>(CodeName.class,  storage, "infra.csv");
	// reit
	public static final Storage.LoadSaveFileList<CodeName>
		REIT = new Storage.LoadSaveFileList<>(CodeName.class,  storage, "reit.csv");

	// market maker
	public static final Storage.LoadSaveFileBinary
		MarketMakerXLSX = new Storage.LoadSaveFileBinary(storage, "market-maker.xlsx");
	public static final Storage.LoadSaveFileList<MarketMaker>
		MarketMakerCSV = new Storage.LoadSaveFileList<>(MarketMaker.class,  storage, "market-maker.csv");

	// price history day
	public static final Storage.LoadSaveDirectoryString
		PriceHistoryDayJSON = new Storage.LoadSaveDirectoryString(storage, "price-history-day-json",  o -> o + ".json");
	public static final Storage.LoadSaveDirectoryList<StockPrice>
		PriceHistoryDayCSV = new Storage.LoadSaveDirectoryList<StockPrice>(StockPrice.class, storage, "price-history-day", o -> o + ".csv");
	// price history week
	public static final Storage.LoadSaveDirectoryString
		PriceHistoryWeekJSON = new Storage.LoadSaveDirectoryString(storage, "price-history-week-json",  o -> o + ".json");
	public static final Storage.LoadSaveDirectoryList<StockPrice>
		PriceHistoryWeekCSV = new Storage.LoadSaveDirectoryList<StockPrice>(StockPrice.class, storage, "price-history-week", o -> o + ".csv");
	// price history month
	public static final Storage.LoadSaveDirectoryString
		PriceHistoryMonthJSON = new Storage.LoadSaveDirectoryString(storage, "price-history-month-json",  o -> o + ".json");
	public static final Storage.LoadSaveDirectoryList<StockPrice>
		PriceHistoryMonthCSV = new Storage.LoadSaveDirectoryList<StockPrice>(StockPrice.class, storage, "price-history-month", o -> o + ".csv");

}
