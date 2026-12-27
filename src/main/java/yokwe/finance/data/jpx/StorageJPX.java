package yokwe.finance.data.jpx;

import yokwe.finance.data.StorageData;
import yokwe.finance.data.type.CodeName;
import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.StockPriceDay;
import yokwe.finance.data.type.StockPriceIntra;
import yokwe.util.Storage;

public class StorageJPX {
	static final Storage storage = StorageData.storage.getStorage("jpx");

	//
	// public
	//
	public static final Storage.LoadSaveFileList<StockInfoJPX>
		StockInfoJPX = new Storage.LoadSaveFileList<StockInfoJPX>(StockInfoJPX.class, storage, "stock-info-jpx.csv");

	public static final Storage.LoadSaveDirectoryList<DailyValue>
		StockDiv = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class, storage, "stock-div", o -> o + ".csv");

	public static final Storage.LoadSaveDirectoryList<StockPriceIntra>
		PriceHistoryIntraCSV = new Storage.LoadSaveDirectoryList<StockPriceIntra>(StockPriceIntra.class, storage, "price-history-intra", o -> o + ".csv");
	public static final Storage.LoadSaveDirectoryList<StockPriceDay>
		PriceHistoryDayCSV = new Storage.LoadSaveDirectoryList<StockPriceDay>(StockPriceDay.class, storage, "price-history-day", o -> o + ".csv");
	public static final Storage.LoadSaveDirectoryList<StockPriceDay>
		PriceHistoryMonthCSV = new Storage.LoadSaveDirectoryList<StockPriceDay>(StockPriceDay.class, storage, "price-history-month", o -> o + ".csv");
	public static final Storage.LoadSaveDirectoryList<StockPriceDay>
		PriceHistoryWeekCSV = new Storage.LoadSaveDirectoryList<StockPriceDay>(StockPriceDay.class, storage, "price-history-week", o -> o + ".csv");

	public static final Storage.LoadSaveFileList<MarketMaker>
		MarketMakerCSV = new Storage.LoadSaveFileList<>(MarketMaker.class,  storage, "market-maker.csv");


	//
	// package
	//

	static final Storage.LoadSaveFileList<CodeName>
		ETF = new Storage.LoadSaveFileList<>(CodeName.class,  storage, "etf.csv");
	static final Storage.LoadSaveFileList<CodeName>
		ETN = new Storage.LoadSaveFileList<>(CodeName.class,  storage, "etn.csv");
	static final Storage.LoadSaveFileList<CodeName>
		Infra = new Storage.LoadSaveFileList<>(CodeName.class,  storage, "infra.csv");
	static final Storage.LoadSaveFileList<CodeName>
		REIT = new Storage.LoadSaveFileList<>(CodeName.class,  storage, "reit.csv");

	static final Storage.LoadSaveFileBinary
		MarketMakerXLSX = new Storage.LoadSaveFileBinary(storage, "market-maker.xlsx");

	static final Storage.LoadSaveFileList<StockTradeJPX>
		StockTradeJPX = new Storage.LoadSaveFileList<StockTradeJPX>(StockTradeJPX.class, storage, "stock-trade-jpx.csv");

	static final Storage.LoadSaveFileList<CodeName>
		StockCodeName = new Storage.LoadSaveFileList<CodeName>(CodeName.class, storage, "stock-code-name.csv");

	static final Storage.LoadSaveDirectoryString
		KessanJSON = new Storage.LoadSaveDirectoryString(storage, "kessan-json",  o -> o + ".json");
	static final Storage.LoadSaveDirectoryString
		StockListJSON = new Storage.LoadSaveDirectoryString(storage, "stock-list-json", o -> o + ".json");
	static final Storage.LoadSaveDirectoryString
		StockDetailJSON = new Storage.LoadSaveDirectoryString(storage, "stock-detail-json",  o -> o + ".json");

	static final Storage.LoadSaveDirectoryString
		PriceHistoryIntraJSON = new Storage.LoadSaveDirectoryString(storage, "price-history-intra-json",  o -> o + ".json");
	static final Storage.LoadSaveDirectoryString
		PriceHistoryDayJSON = new Storage.LoadSaveDirectoryString(storage, "price-history-day-json",  o -> o + ".json");
	static final Storage.LoadSaveDirectoryString
		PriceHistoryWeekJSON = new Storage.LoadSaveDirectoryString(storage, "price-history-week-json",  o -> o + ".json");
	static final Storage.LoadSaveDirectoryString
		PriceHistoryMonthJSON = new Storage.LoadSaveDirectoryString(storage, "price-history-month-json",  o -> o + ".json");

}
