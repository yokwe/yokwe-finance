package yokwe.finance.data.nikkei;

import yokwe.finance.data.StorageData;
import yokwe.finance.data.type.FundDivInfo;
import yokwe.util.Storage;

public class StorageNikkei {
	static final Storage storage = StorageData.storage.getStorage("nikkei");

	//
	// public
	//
	public static final Storage.LoadSaveFileList<FundDivInfo>
		FundDivInfo = new Storage.LoadSaveFileList<FundDivInfo>(FundDivInfo.class, storage, "fund-div-info.csv");

	//
	// package
	//
	static final Storage.LoadSaveDirectoryString Webpage =
		new Storage.LoadSaveDirectoryString(storage, "webpage", o -> o + ".html");
}
