package yokwe.finance.data.fund.jp;

import yokwe.finance.data.fund.StorageFund;
import yokwe.finance.data.provider.jita.StorageJITA;
import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.FundInfoJP;
import yokwe.finance.data.type.NISAInfo;
import yokwe.util.Storage;

public class StorageFundJP {
	public static final Storage storage = StorageFund.storage.getStorage("jp");

	// fund-info
	public static final Storage.LoadSaveFileList<FundInfoJP>
		FundInfo = StorageJITA.FundInfoJITA;

	// fund-div
	public static final Storage.LoadSaveDirectoryList<DailyValue>
		FundDiv = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class, storage, "fund-div", o -> o + ".csv");

	// fund-price
	public static final Storage.LoadSaveDirectoryList<DailyValue>
		FundPrice = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class, storage, "fund-price", o -> o + ".csv");

	// fund-nav
	public static final Storage.LoadSaveDirectoryList<DailyValue>
		FundNAV = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class, storage, "fund-nav", o -> o + ".csv");

	// nisa-info
	public static final Storage.LoadSaveFileList<NISAInfo>
		NISAInfo = StorageJITA.NISAInfo;

}
