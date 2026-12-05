package yokwe.finance.brokerage.rakuten;

import yokwe.finance.brokerage.StorageBrokerage;
import yokwe.finance.data.type.TradingFund;
import yokwe.finance.data.type.TradingStock;
import yokwe.util.Storage;

public class StorageRakuten {
	static final Storage storage = StorageBrokerage.storage.getStorage("rakuten");

	//
	// public
	//

	public static final Storage.LoadSaveFileList<TradingFund>
		TradingFundJPRakuten = new Storage.LoadSaveFileList<TradingFund>(TradingFund.class, storage, "trading-fund-jp-rakuten.csv");
	public static final Storage.LoadSaveFileList<TradingStock>
		TradingStockUSRakuten = new Storage.LoadSaveFileList<TradingStock>(TradingStock.class, storage, "trading-stock-us-rakuten.csv");

	//
	// package
	//
	static final Storage.LoadSaveFileString
		ReloadScreener = new Storage.LoadSaveFileString(storage, "reloadscreener.json");
	static final Storage.LoadSaveFileString
		ExportCSVUS = new Storage.LoadSaveFileString(storage, "exportcsvus.csv");
	static final Storage.LoadSaveFileString
		ETFD = new Storage.LoadSaveFileString(storage, "etfd.csv");

}
