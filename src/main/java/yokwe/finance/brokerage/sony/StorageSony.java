package yokwe.finance.brokerage.sony;

import yokwe.finance.brokerage.StorageBrokerage;
import yokwe.finance.data.type.TradingFund;
import yokwe.util.Storage;

public class StorageSony {
	public static final Storage storage = StorageBrokerage.storage.getStorage("sony");

	// trading-fund-sony
	public static final Storage.LoadSaveFileList<TradingFund> TradingFundJPSony =
		new Storage.LoadSaveFileList<TradingFund>(TradingFund.class, storage, "trading-fund-jp-sony.csv");

	// fund-list.json
	public static final Storage.LoadSaveFileString FundListJSON =
		new Storage.LoadSaveFileString(storage, "fund-list.json");
}
