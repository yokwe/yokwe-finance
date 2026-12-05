package yokwe.finance.data.jreit;

import java.util.function.Function;

import yokwe.finance.data.StorageData;
import yokwe.finance.data.type.DailyValue;
import yokwe.util.Storage;

public class StorageJREIT {
	static final Storage storage = StorageData.storage.getStorage("jreit");

	//
	// public
	//

	public static final Storage.LoadSaveDirectoryList<DailyValue>
		JREITDiv = new Storage.LoadSaveDirectoryList<DailyValue>(DailyValue.class, storage, "jreit-div", o -> o + ".csv");
	public static final Storage.LoadSaveFileList<JREITInfo>
		JREITInfo = new Storage.LoadSaveFileList<JREITInfo>(JREITInfo.class, storage, "jreit-info.csv");

	//
	// package
	//

	static final Storage.LoadSaveDirectoryString Page =
		new Storage.LoadSaveDirectoryString(storage, "page", Function.identity());
}
