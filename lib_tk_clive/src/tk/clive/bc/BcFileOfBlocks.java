package tk.clive.bc;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

public class BcFileOfBlocks {
	public final int indxFOB;
	public final int dataSize;
	public final List<BcBlock> listBlocks;

	public BcFileOfBlocks(ByteBuffer bb, int indx) {
		this.indxFOB = indx;
		this.dataSize = bb.array().length;
		//
		listBlocks = new ArrayList<BcBlock>();
		while (bb.position() < dataSize)
			listBlocks.add(new BcBlock(bb));
	}
}
