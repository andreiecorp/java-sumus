package btc_index;

import java.util.Arrays;

import tk.clive.Sys;

public class TxIndexItem {
	public static final int BYTES = Integer.BYTES * 3 + BtxBase.HASH_BYTES + Long.BYTES;

	final BtxFile owner;

	/** Индекс блока, где находится этот элемент (не ключевая информация) */
	public int inxBlock;

	// доступ/поиск к файлам базы

	/** Индекс файла, где находится эта транзакция */
	public int inxBtcFile;

	/** Позиция в файле, где начинается эта транзакция */
	public int posBtcFile;

	/** Хеш указываемого элемента */
	final byte[] hash = new byte[BtxBase.HASH_BYTES];

	// доступ/поиск к файлу решения

	/** Позиция в файле, где начинается эта транзакция */
	public long posTxDecision;

	// несохраняемая информация

	public TxIndexItem(BtxFile owner) {
		this.owner = owner;
	}

	public boolean equals_hash(byte[] hash) {
		return Arrays.equals(this.hash, hash);
	}

	public long get_outValue(BtxFile decsTran , int outIndex) {
		long v = 0;
		try {
			long sav = decsTran.getFilePointer();
			decsTran.seek(posTxDecision + Integer.BYTES + Long.BYTES * outIndex);
			v = decsTran.readLong();
			decsTran.seek(sav);
		} catch (Exception e) {
			Sys.log_fail(e, null);
		}
		return v;
	}

	// файловый обмен

	public void load(int index) {
		try {
			owner.seek(get_position(index));
			inxBlock = owner.readInt();
			inxBtcFile = owner.readInt();
			posBtcFile = owner.readInt();
			owner.read(hash);
			posTxDecision = owner.readLong();
		} catch (Exception e) {
			Sys.log_fail(e, null);
		}
	}

	public void save(int index) {
		try {
			owner.seek(get_position(index));
			owner.writeInt(inxBlock);
			owner.writeInt(inxBtcFile);
			owner.writeInt(posBtcFile);
			owner.write(hash);
			owner.writeLong(posTxDecision);
		} catch (Exception e) {
			Sys.log_fail(e, null);
		}
	}

	public static long get_position(long index) {
		return index * TxIndexItem.BYTES;
	}

	/**
	 * @param file
	 *            Файл для определения количества элементов.
	 * @return Количество элементов этого типа в указанном файле.
	 */
	public static long get_count(BtxFile file) {
		try {
			return (int) (file.length() / TxIndexItem.BYTES);
		} catch (Exception e) {
			Sys.log_fail(e, null);
			return -1; // unreachable
		}
	}

	/**
	 * @return Количество элементов этого типа в файле - владельце этого элемента.
	 */
	public long get_count() {
		return get_count(owner);
	}

}
