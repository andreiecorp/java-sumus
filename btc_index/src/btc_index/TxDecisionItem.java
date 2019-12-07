package btc_index;

import tk.clive.Sys;
import tk.clive.Dynamic.DynaLong;

public class TxDecisionItem {
	final BtxFile owner;

	public final DynaLong outValue;
	public final DynaLong inpValue;

	public TxDecisionItem(BtxFile owner) {
		this.owner = owner;
		outValue = new DynaLong(1);
		inpValue = new DynaLong(1);
	}

	// !NB outValue before inpValue to simplify access

	public void load() throws Exception {
		int outLength = owner.readInt();
		outValue.set_length(outLength);
		for (int i = 0; i < outLength; i++)
			outValue.v[i] = owner.readLong();
		//
		int inpLength = owner.readInt();
		inpValue.set_length(inpLength);
		for (int i = 0; i < inpLength; i++)
			inpValue.v[i] = owner.readLong();
	}

	public void save() throws Exception {
		int outLength = outValue.length;
		owner.writeInt(outLength);
		for (int i = 0; i < outLength; i++)
			owner.writeLong(outValue.v[i]);
		//
		int inpLength = inpValue.length;
		owner.writeInt(inpLength);
		for (int i = 0; i < inpLength; i++)
			owner.writeLong(inpValue.v[i]);
	}

	public void save_noexc() {
		try {
			save();
		} catch (Exception e) {
			Sys.log_fail(e, null);
		}
	}

}
