package yokwe.finance.trade;

import yokwe.finance.StorageFinance;
import yokwe.util.Storage;

public class StorageTrade {
	public static final Storage storage = StorageFinance.storage.getStorage("trade");

	// trade ods file
	public static final Storage.LoadSaveFile TradeODS =
		new Storage.LoadSaveFileString(storage, "Trade.ods");
}
