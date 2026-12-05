package yokwe.finance.data.nyse;

import yokwe.finance.data.StorageData;
import yokwe.finance.data.type.StockCodeNameUS;
import yokwe.util.Storage;

public class StorageNYSE {
	static final Storage storage = StorageData.storage.getStorage("nyse");

	//
	// public
	//

	public static final Storage.LoadSaveFileList<StockCodeNameUS>
		StockCodeNameNYSE = new Storage.LoadSaveFileList<StockCodeNameUS>(StockCodeNameUS.class, storage, "stock-code-name-nyse.csv");

	//
	// package
	//

	static final Storage.LoadSaveFileList<Filter>
		Filter = new Storage.LoadSaveFileList<Filter>(Filter.class,  storage, "filter.csv");
}
