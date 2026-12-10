package yokwe.finance.fund.jp;

import yokwe.finance.data.jita.StorageJITA;
import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.FundInfoJP;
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
	public static final Storage.LoadSaveFileList<NISAInfo>
		NISAInfo = StorageJITA.NISAInfo;

	public static final Storage.LoadSaveDirectoryList<DailyValue>
		FundDiv = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class, storage, "fund-div", o -> o + ".csv");
	public static final Storage.LoadSaveDirectoryList<DailyValue>
		FundPrice = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class, storage, "fund-price", o -> o + ".csv");
	public static final Storage.LoadSaveDirectoryList<DailyValue>
		FundNAV = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class, storage, "fund-nav", o -> o + ".csv");
	public static final Storage.LoadSaveDirectoryList<DailyValue>
		FundUnit = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class, storage, "fund-unit", o -> o + ".csv");
}
