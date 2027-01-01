package yokwe.finance.report.stats.list;

import java.util.List;

import yokwe.finance.data.type.DailyValue;

public class DailyValueList extends ObjectList<DailyValue> {
	public DailyValueList(DailyValue[] that) {
		super(that);
	}
	public DailyValueList(List<DailyValue> that) {
		super(that.toArray(DailyValue[]::new));
	}

	public DailyValueList(DailyValue[] that, int fromIndex, int toIndex) {
		super(that, fromIndex, toIndex);
	}

	public DailyValueList subList(int fromIndex, int toIndex) {
		var offset = this.fromIndex;
		return new DailyValueList(array, offset + fromIndex, offset + toIndex);
	}
	public DailyValueList subList(IndexRange indexRange) {
		return subList(indexRange.fromIndex(), indexRange.toIndex());
	}
}
