package tk.clive.bc;

import java.nio.ByteBuffer;
import java.util.Arrays;

import tk.clive.crypto.Hash;

public class BcTransaction {
	// -------------------------------------------------------------------------
	public static class OutPoint extends Hash {
		// hash
		public final int index;

		//
		public OutPoint(ByteBuffer bb) {
			bb.get(hash);
			index = bb.getInt();
		}
	}

	// -------------------------------------------------------------------------
	public static class TxIn {
		public final OutPoint previousOutput;
		// scriptLength = signatureScript.length;
		public final byte[] signatureScript;
		public final int sequence;

		//
		public TxIn(ByteBuffer bb) {
			previousOutput = new OutPoint(bb);
			signatureScript = Utils.get_VarLenString(bb);
			sequence = bb.getInt();
		}
	}

	// -------------------------------------------------------------------------
	public static class TxOut {
		public long value; // BTC div 100 000 000
		// public int pkScriptLength = pkScript.length
		public byte[] pkScript;

		public TxOut(ByteBuffer bb) {
			value = bb.getLong();
			pkScript = Utils.get_VarLenString(bb);
		}
	}

	// -------------------------------------------------------------------------
	public static class TxWitnessComponent {
		public final byte[] a;

		//
		public TxWitnessComponent(ByteBuffer bb) {
			int length = (int) Utils.load_VarInt(bb);
			a = new byte[length];
			bb.get(a);
		}
	}

	// -------------------------------------------------------------------------
	// -------------------------------------------------------------------------
	// -------------------------------------------------------------------------
	// -------------------------------------------------------------------------
	public final int version;
	// flag = txWitnesses.length == 0 ? 0 : 1;
	// txInpCount = txInps.length;
	public final TxIn[] txInps;
	// txOutCount = txOuts.length;
	public final TxOut[] txOuts;
	public final TxWitnessComponent[] txWitness;
	public final int lockTime;
	// application
	public final int posBeg;
	public final int posEnd;
	public final byte[] hash;

	public BcTransaction(ByteBuffer bb) {
		posBeg = bb.position();
		//
		version = bb.getInt();
		//
		byte flag = 0;
		int txInpCount = (int) Utils.load_VarInt(bb);
		if (txInpCount == 0) {
			flag = bb.get();
			txInpCount = (int) Utils.load_VarInt(bb);
		}
		txInps = new TxIn[txInpCount];
		for (int i = 0; i < txInpCount; i++)
			txInps[i] = new TxIn(bb);
		//
		int txOutCount = (int) Utils.load_VarInt(bb);
		txOuts = new TxOut[txOutCount];
		for (int i = 0; i < txOutCount; i++)
			txOuts[i] = new TxOut(bb);
		//
		if (flag == 0) {
			txWitness = null;
		} else {
			int txWitnessLength = (int) Utils.load_VarInt(bb);
			txWitness = new TxWitnessComponent[txWitnessLength];
			for (int i = 0; i < txWitness.length; i++)
				txWitness[i] = new TxWitnessComponent(bb);
		}

		//
		lockTime = bb.getInt();
		//
		posEnd = bb.position();
		// calc hash
		bb.position(posBeg);
		byte[] data = new byte[posEnd - posBeg];
		bb.get(data);
		hash = Hash.make_sha256_d(data);
	}

	public boolean is_coinbase() {
		if (txInps.length != 1)
			return false;
		return Arrays.equals(Hash.ZERO, txInps[0].previousOutput.hash);
	}
}
