package yokwe.finance.brokerage.click;

import yokwe.finance.brokerage.StorageBrokerage;
import yokwe.finance.data.type.TradingFund;
import yokwe.util.Storage;
import yokwe.util.Storage.LoadSaveFileList;

public class StorageClick {
	static final Storage storage = StorageBrokerage.storage.getStorage("click");

	//
	// public
	//

	public static final Storage.LoadSaveFileList<TradingFund>
		TradingFundJPClick = new Storage.LoadSaveFileList<TradingFund>(TradingFund.class, storage, "trading-fund-jp-click.csv");

	//
	// package
	//

	static final LoadSaveFileList<UpdateTradingFundJP.FundList>
		FundListJSON = new Storage.LoadSaveFileList<UpdateTradingFundJP.FundList>(UpdateTradingFundJP.FundList.class, storage, "fund-list.json");
}
