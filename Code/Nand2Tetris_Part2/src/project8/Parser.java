package project8;

import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.File;

public class Parser {
	private ArrayList<String> vm_code = new ArrayList<String>();
	private String command;
	private String arg1;
	private int arg2;
	private int currentLine = -1;
	
	public Parser(File file) throws IOException {
		// 预处理，删除WhiteSpace和注释
		FileReader fr = new FileReader(file);
		BufferedReader br = new BufferedReader(fr);
		String line = null;
		while ((line = br.readLine()) != null) {
			int offset = line.indexOf("//");
			String _line;
			if (offset == -1)
				_line = line.strip();
			else {
				_line = line.substring(0, offset).strip();
			}
			if ((_line == "") || (_line == null))//这里必须加上""，原理未知
				continue;
			vm_code.add(_line);
		}
		br.close();
	}
	
	public boolean hasMoreCommands() {
		if (currentLine < vm_code.size()-1)
			return true;
		else
			return false;
	}
	
	public void advance() {
		currentLine++;
		String currentCommands[] = vm_code.get(currentLine).split(" ");
		if (currentCommands.length == 1)
			command = currentCommands[0];
		else if (currentCommands.length == 2) {
			command = currentCommands[0];
			arg1 = currentCommands[1];
		}
		else {
			command = currentCommands[0];
			arg1 = currentCommands[1];
			arg2 = Integer.parseInt(currentCommands[2]);
		}
	}
	
	public String getcommand() {
		return command;
	}
	
	public String getarg1() {
		return arg1;
	}
	
	public int getarg2() {
		return arg2;
	}
	
//	public static void main(String[] args) throws IOException{
//		File file = new File("D:\\Synspace\\BaiduSyncdisk\\Nand2Tetris\\08\\BasicLoop\\BasicLoop.vm");
//		Parser parser = new Parser(file);
//		System.out.println(parser.vm_code.size());
//		for (String s : parser.vm_code) {
//			System.out.println(s);
//		}
//		while (parser.hasMoreCommands()) {
//			parser.advance();
//			System.out.println(parser.command + parser.arg1 + parser.arg2);
//		}
//	}
}
