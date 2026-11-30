package yokwe.finance.data.jita;

import yokwe.finance.data.StorageData;
import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.FundInfoJP;
import yokwe.finance.data.type.FundPrice;
import yokwe.finance.data.type.NISAInfo;
import yokwe.util.Storage;

public class StorageJITA {
	public static final Storage storage = StorageData.storage.getStorage("jita");

	// fund-info
	public static final Storage.LoadSaveDirectoryString
		FundInfoPage = new Storage.LoadSaveDirectoryString(storage, "fund-info-page", o -> o + ".json");

	public static final Storage.LoadSaveFileList<FundInfoJP>
		FundInfoJITA = new Storage.LoadSaveFileList<FundInfoJP>(FundInfoJP.class, storage, "fund-info-jita.csv");

	// fund-div-price
	public static final Storage.LoadSaveDirectoryString
		FundDivPrice = new Storage.LoadSaveDirectoryString(storage, "fund-div-price", o -> o + ".csv");

	// fund-div
	public static final Storage.LoadSaveDirectoryList<DailyValue>
		FundDiv = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class, storage, "fund-div", o -> o + ".csv");

	// fund-price
	public static final Storage.LoadSaveDirectoryList<FundPrice>
		FundPrice = new Storage.LoadSaveDirectoryList<FundPrice>(FundPrice.class, storage, "fund-price", o -> o + ".csv");

	// nisa-info
	public static final Storage.LoadSaveFileList<NISAInfo>
		NISAInfo = new Storage.LoadSaveFileList<NISAInfo>(NISAInfo.class, storage, "nisa-info.csv");
	// listed_fund_for_investor
	public static final Storage.LoadSaveFileList<ListedFundForInvestor>
		ListedFundForInvestor = new Storage.LoadSaveFileList<ListedFundForInvestor>(ListedFundForInvestor.class,  storage, "listed-fund-for-investor.csv");
	// unlisted_fund_for_investor
	public static final Storage.LoadSaveFileList<UnlistedFundForInvestor>
		UnlistedFundForInvestor = new Storage.LoadSaveFileList<UnlistedFundForInvestor>(UnlistedFundForInvestor.class,  storage, "unlisted-fund-for-investor.csv");
}
