package test_y1912_html_load;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.google.gson.Gson;

import team.sumus.Sys;

public class test_y1912_html_load {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		Sys.log_time(">> START >>\n");

		Gson g = new Gson();
		try {
			String address = "https://api.blockchair.com/bitcoin/dashboards/block/123457";

			URL url = new URL(address);
			BufferedReader br = new BufferedReader(new InputStreamReader(url.openConnection().getInputStream()));
			String jsonString = "";

			StringBuilder sb = new StringBuilder();
			String s;
			while ((s = br.readLine()) != null) {
				sb.append(s);
			}
			br.close();

			// convert string
			int pos1 = sb.indexOf("\"", 7) + 1;
			int pos2 = sb.indexOf("\"", pos1);
			sb.replace(pos1, pos2, "iden");
			Sys.log("[%d -- %d]\n", pos1, pos2);

			jsonString = sb.toString();
			Sys.log(jsonString + "\n");

			// convert from json
			BtcBlock btcBlock; // = new BtcBlock();
			btcBlock = g.fromJson(jsonString, BtcBlock.class);

			Sys.log("data.iden.block.\n");
			Sys.log("  guessed_miner=%s\n", btcBlock.data.iden.block.guessed_miner);
			Sys.log("  id=%d  hash=%s\n", btcBlock.data.iden.block.id, btcBlock.data.iden.block.hash);
			Sys.log("  date=%s  time=%s\n", btcBlock.data.iden.block.date, btcBlock.data.iden.block.time);
			Sys.log("  size=%d  version=%d\n", btcBlock.data.iden.block.size, btcBlock.data.iden.block.version);
			Sys.log("  transaction_count=%d\n", btcBlock.data.iden.block.transaction_count);
			Sys.log("  input_count=%d  output_count=%d\n", btcBlock.data.iden.block.input_count,
					btcBlock.data.iden.block.output_count);
			Sys.log("  input_total=%d  output_total=%d\n", btcBlock.data.iden.block.input_total,
					btcBlock.data.iden.block.output_total);
			Sys.log("  fee_total=%d  reward=%d\n", btcBlock.data.iden.block.fee_total,
					btcBlock.data.iden.block.reward);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
//	Path dst = Paths.get("", "data.txt"); BufferedWriter bw = Files.newBufferedWriter(dst, StandardCharsets.UTF_8); bw.close(); 			bw.write(s);

	}

}
