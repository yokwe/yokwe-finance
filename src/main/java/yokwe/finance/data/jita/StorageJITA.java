package yokwe.finance.data.jita;

import yokwe.finance.data.StorageData;
import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.FundInfoJP;
import yokwe.finance.data.type.FundPrice;
import yokwe.finance.data.type.NISAInfo;
import yokwe.util.Storage;

public class StorageJITA {
	static final Storage storage = StorageData.storage.getStorage("jita");

	//
	// public
	//

	public static final Storage.LoadSaveDirectoryList<DailyValue>
		FundDiv = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class, storage, "fund-div", o -> o + ".csv");
	public static final Storage.LoadSaveDirectoryList<FundPrice>
		FundPrice = new Storage.LoadSaveDirectoryList<FundPrice>(FundPrice.class, storage, "fund-price", o -> o + ".csv");
	public static final Storage.LoadSaveFileList<FundInfoJP>
		FundInfoJITA = new Storage.LoadSaveFileList<FundInfoJP>(FundInfoJP.class, storage, "fund-info-jita.csv");
	public static final Storage.LoadSaveFileList<NISAInfo>
		NISAInfo = new Storage.LoadSaveFileList<NISAInfo>(NISAInfo.class, storage, "nisa-info.csv");

	//
	// package
	//

	static final Storage.LoadSaveFile
		ListedFundForInvestorXLSX = new Storage.LoadSaveFile(storage, "listed-fund-for-investor.xlsx");
	static final Storage.LoadSaveFile
		UnlistedFundForInvestorXLSX = new Storage.LoadSaveFile(storage, "unisted-fund-for-investor.xlsx");
	static final Storage.LoadSaveFileList<ListedFundForInvestor>
		ListedFundForInvestor = new Storage.LoadSaveFileList<ListedFundForInvestor>(ListedFundForInvestor.class,  storage, "listed-fund-for-investor.csv");
	static final Storage.LoadSaveFileList<UnlistedFundForInvestor>
		UnlistedFundForInvestor = new Storage.LoadSaveFileList<UnlistedFundForInvestor>(UnlistedFundForInvestor.class,  storage, "unlisted-fund-for-investor.csv");

	static final Storage.LoadSaveDirectoryString
		FundInfoPage = new Storage.LoadSaveDirectoryString(storage, "fund-info-page", o -> o + ".json");
	static final Storage.LoadSaveDirectoryString
		FundDivPrice = new Storage.LoadSaveDirectoryString(storage, "fund-div-price", o -> o + ".csv");
}
