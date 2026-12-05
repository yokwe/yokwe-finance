package yokwe.finance.brokerage.prestia;

import yokwe.finance.brokerage.StorageBrokerage;
import yokwe.finance.data.type.DailyValue;
import yokwe.util.Storage;

public class StoragePrestia {
	static final Storage storage = StorageBrokerage.storage.getStorage("prestia");

	//
	// public
	//

	public static final Storage.LoadSaveFileList<TradingFundPrestia>
		TradingFundPrestia = new Storage.LoadSaveFileList<TradingFundPrestia>(TradingFundPrestia.class, storage, "trading-fund-prestia.csv");
	public static final Storage.LoadSaveDirectoryList<DailyValue>
		FundDiv = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class, storage, "fund-div", o -> o + ".csv");
	public static final Storage.LoadSaveDirectoryList<DailyValue>
		FundPrice = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class, storage, "fund-price", o -> o + ".csv");

	//
	// package
	//
	static final Storage.LoadSaveFileString
		FundListJSON = new Storage.LoadSaveFileString(storage, "fund-list.json");
	static final Storage.LoadSaveDirectoryString
		FundDetailJSON = new Storage.LoadSaveDirectoryString(storage, "fund-detail", o -> o + ".json");
	static final Storage.LoadSaveDirectoryString
		FundDataJSON = new Storage.LoadSaveDirectoryString(storage, "fund-data", o -> o + ".json");

}
