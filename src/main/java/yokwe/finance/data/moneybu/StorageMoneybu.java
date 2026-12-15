package yokwe.finance.data.moneybu;

import yokwe.finance.data.StorageData;
import yokwe.util.Storage;

public class StorageMoneybu {
	static final Storage storage = StorageData.storage.getStorage("moneybu");

	//
	// public
	//

	public static final Storage.LoadSaveFileList<StockInfoMoneybu>
		StockInfoMoneybu = new Storage.LoadSaveFileList<StockInfoMoneybu>(StockInfoMoneybu.class, storage, "stock-info-moneybu.csv");

	//
	// package
	//
	static final Storage.LoadSaveFileList<StockList>
		StockListMoneybu = new Storage.LoadSaveFileList<StockList>(StockList.class, storage, "stock-list-moneybu.csv");


	static final Storage.LoadSaveFileString
		LIST_0_JSON = new Storage.LoadSaveFileString(storage, "list-0.json");
	// list-1-json
	static final Storage.LoadSaveFileString
		LIST_1_JSON = new Storage.LoadSaveFileString(storage, "list-1.json");

	static final Storage.LoadSaveDirectoryString
		StockInfoJSON = new Storage.LoadSaveDirectoryString(storage, "stock-info-json", o -> o + ".json");

	static final Storage.LoadSaveFileString
		OutputCSV = new Storage.LoadSaveFileString(storage, "output.csv");


}
