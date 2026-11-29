package yokwe.finance.brokerage.webull;

import yokwe.finance.brokerage.StorageBrokerage;
import yokwe.finance.data.type.StockCodeNameUS;
import yokwe.util.Storage;

public class StorageWebull {
	public static final Storage storage = StorageBrokerage.storage.getStorage("webull");

	public static final Storage.LoadSaveFileList<StockInfo>
		StockInfoWebull = new Storage.LoadSaveFileList<StockInfo>(StockInfo.class, storage, "stock-info-webull.csv");

	public static final Storage.LoadSaveFileList<StockCodeNameUS>
		TradingStockUSWebull = new Storage.LoadSaveFileList<StockCodeNameUS>(StockCodeNameUS.class, storage, "stock-code-name-webull.csv");
}
