package project7;

import java.util.ArrayList;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.IOException;
import java.util.HashMap;

public class CodeWriter {
	private ArrayList<String> asm_code = new ArrayList<String>();
	private String path;
	private static HashMap<String, String> segments= new HashMap<String, String>();
	private static HashMap<String, String> arith = new HashMap<String, String>();
	private int symbol_index = 0;
	
	static {
		segments.put("local", "LCL");
		segments.put("argument", "ARG");
		segments.put("this", "THIS");
		segments.put("that", "THAT");
		segments.put("temp", "5");
		segments.put("pointer", "3");
	}
	
	static {
		arith.put("not", "!");
		arith.put("neg", "-");
		arith.put("add", "+");
		arith.put("sub", "-");
		arith.put("and", "&");
		arith.put("or", "|");
		arith.put("eq", "JNE");
		arith.put("gt", "JLE");
		arith.put("lt", "JGE");
	}
	
	public CodeWriter(String path) {
		this.path = path;
	}
	
	public void writeArithmatic(String command) {
		if (command.equals("not") || command.equals("neg"))
			asm_code.add("@SP\nA=M-1\nM=" + arith.get(command) + "M\n");
		else if (command.equals("add") || command.equals("and") || command.equals("or"))
			asm_code.add("@SP\nAM=M-1\nD=M\nA=A-1\nM=D"+ arith.get(command) + "M\n");
		else if (command.equals("sub"))
			asm_code.add("@SP\nAM=M-1\nD=M\nA=A-1\nM=M"+ arith.get(command) + "D\n");
		else if (command.equals("eq") || command.equals("gt") || command.equals("lt")) {
			asm_code.add("@SP\nAM=M-1\nD=M\nA=A-1\nD=M-D\nM=0\n@" + command + "_" + symbol_index + "\nD;"
					+ arith.get(command) + "\n@SP\nA=M-1\nM=-1\n(" + command + "_" + symbol_index + ")\n");
			symbol_index++;
		}
	}
	
	public void writePushPop(String command, String segment, int index) {
		if (command.equals("push")) {
			if (segment.equals("local") || segment.equals("argument") || segment.equals("this") || segment.equals("that"))
				asm_code.add("@" + index + "\nD=A\n@" + segments.get(segment) + "\nA=D+M\nD=M\n");
			else if (segment.equals("constant"))
				asm_code.add("@" + index + "\nD=A\n");
			else if (segment.equals("temp") || segment.equals("pointer"))
				asm_code.add("@" + index + "\nD=A\n@" + segments.get(segment) + "\nA=D+A\nD=M\n");
			else if (segment.equals("static"))
				asm_code.add("@" + path.substring(0, path.length() - 3) + index + "\nD=M\n");
			// put the value in D into *SP, then SP++
			asm_code.add("@SP\nA=M\nM=D\n@SP\nM=M+1\n");
		}
		else if (command.equals("pop")) {
			if (segment.equals("local") || segment.equals("argument") || segment.equals("this") || segment.equals("that"))
				asm_code.add("@" + index + "\nD=A\n@" + segments.get(segment) + "\nD=D+M\n@R15\nM=D\n");
			else if (segment.equals("temp") || segment.equals("pointer"))
				asm_code.add("@" + index + "\nD=A\n@" + segments.get(segment) + "\nD=D+A\n@R15\nM=D\n");
			else if (segment.equals("static"))
				asm_code.add("@" + path.substring(0, path.length() - 3) + index + "\nD=A\n@R15\nM=D\n");
			// put the value *SP into M[address], then SP--
			asm_code.add("@SP\nAM=M-1\nD=M\n@R15\nA=M\nM=D\n");
		}
	}
	
	public void save_file() throws IOException {
		try {
			FileWriter fw = new FileWriter(path);
			BufferedWriter bw = new BufferedWriter(fw);
			for (String s : asm_code) {
				bw.write(s);
			}
			bw.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
//	public static void main(String[] args) throws IOException {
//		CodeWriter codewriter = new CodeWriter("SimpleAdd.asm");
//		codewriter.writeArithmatic("not");
//		codewriter.writeArithmatic("neg");
//		codewriter.writeArithmatic("add");
//		codewriter.writeArithmatic("eq");
//		codewriter.writeArithmatic("gt");
//		codewriter.writePushPop("push", "static", 3);
//		codewriter.writePushPop("pop", "temp", 3);
//		codewriter.save_file();
//	}
}
