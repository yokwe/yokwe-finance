package yokwe.finance.trade.nikko;

import yokwe.finance.trade.StorageTrade;
import yokwe.finance.trade.type.Trade;
import yokwe.util.Storage;

public class StorageNikko {
	public static final Storage storage = StorageTrade.storage.getStorage("nikko");

	public static final Storage.LoadSaveFileList<Trade>
		TradeNikko = new Storage.LoadSaveFileList<Trade>(Trade.class, storage, "trade-nikko.csv");

	public static final Storage.LoadSaveFileList<Trade>
		TradeHistoryNikko = new Storage.LoadSaveFileList<Trade>(Trade.class, storage, "trade-history-nikko.csv");
}
