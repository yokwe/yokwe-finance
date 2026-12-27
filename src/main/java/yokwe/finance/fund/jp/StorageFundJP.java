package yokwe.finance.fund.jp;

import yokwe.finance.data.jita.StorageJITA;
import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.FundInfoJP;
import yokwe.finance.data.type.FundPrice;
import yokwe.finance.data.type.NISAInfo;
import yokwe.finance.fund.StorageFund;
import yokwe.util.Storage;

public class StorageFundJP {
	static final Storage storage = StorageFund.storage.getStorage("jp");

	//
	// public
	//

	public static final Storage.LoadSaveFileList<FundInfoJP>
		FundInfo = StorageJITA.FundInfoJITA;

	public static final Storage.LoadSaveDirectoryList<DailyValue>
		FundDiv = StorageJITA.FundDiv;

	public static final Storage.LoadSaveDirectoryList<FundPrice>
		FundPrice = StorageJITA.FundPrice;

	public static final Storage.LoadSaveFileList<NISAInfo>
		NISAInfo = StorageJITA.NISAInfo;
}
