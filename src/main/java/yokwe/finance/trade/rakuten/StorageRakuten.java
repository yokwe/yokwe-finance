package yokwe.finance.trade.rakuten;

import yokwe.finance.trade.StorageTrade;
import yokwe.finance.trade.type.Trade;
import yokwe.util.Storage;

public class StorageRakuten {
	public static final Storage storage = StorageTrade.storage.getStorage("rakuten");

	public static final Storage.LoadSaveFileList<Trade>
		TradeRakuten = new Storage.LoadSaveFileList<Trade>(Trade.class, storage, "trade-rakuten.csv");

	public static final Storage.LoadSaveFileList<Trade>
		TradeHistoryRakuten = new Storage.LoadSaveFileList<Trade>(Trade.class, storage, "trade-hisory-rakuten.csv");
}
