package project8;

import java.util.ArrayList;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.IOException;
import java.util.HashMap;
import java.io.File;

public class CodeWriter {
	private ArrayList<String> asm_code = new ArrayList<String>();
	private File file;
	private String rFileName;
	private static HashMap<String, String> segments= new HashMap<String, String>();
	private static HashMap<String, String> arith = new HashMap<String, String>();
	private int symbol_index = 0;
	private int ret_index = 0;
	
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
	
	public CodeWriter(File file) {
		this.file = file;
		asm_code.add("@261\nD=A\n@SP\nM=D\n"); // init SP
		asm_code.add("@Sys.init\n0;JMP\n"); // goto Sys.init, not equal to writeCall("Sys.init", 0), because there is no need to record it.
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
				asm_code.add("@" + rFileName + index + "\nD=M\n");
			// put the value in D into *SP, then SP++
			asm_code.add("@SP\nA=M\nM=D\n@SP\nM=M+1\n");
		}
		else if (command.equals("pop")) {
			if (segment.equals("local") || segment.equals("argument") || segment.equals("this") || segment.equals("that"))
				asm_code.add("@" + index + "\nD=A\n@" + segments.get(segment) + "\nD=D+M\n@R15\nM=D\n");
			else if (segment.equals("temp") || segment.equals("pointer"))
				asm_code.add("@" + index + "\nD=A\n@" + segments.get(segment) + "\nD=D+A\n@R15\nM=D\n");
			else if (segment.equals("static"))
				asm_code.add("@" + rFileName + index + "\nD=A\n@R15\nM=D\n");
			// put the value *SP into M[address], then SP--
			asm_code.add("@SP\nAM=M-1\nD=M\n@R15\nA=M\nM=D\n");
		}
	}
	
	public void writeLabel(String label) {
		asm_code.add("(" + label + ")\n");
	}
	
	public void writeGoto(String label) {
		asm_code.add("@" + label + "\n0;JMP\n");
	}
	
	public void writeIf(String label) {
		asm_code.add("@SP\nAM=M-1\nD=M\n@" + label + "\nD;JNE\n");
	}
	
	public void writeFunction(String functionName, int nVars) {
		 asm_code.add("(" + functionName + ")\n");
		 for (int i = 0; i < nVars; i++) {
			 writePushPop("push", "constant", 0);
		 }
	}
	
	public void writeCall(String functionName, int nArgs) {
		asm_code.add("@" + functionName + "$ret." + ret_index + "\nD=A\n");
		asm_code.add("@SP\nA=M\nM=D\n@SP\nM=M+1\n");//push retAddress
		asm_code.add("@LCL\nD=M\n@SP\nA=M\nM=D\n@SP\nM=M+1\n");//push LCL
		asm_code.add("@ARG\nD=M\n@SP\nA=M\nM=D\n@SP\nM=M+1\n");//push ARG
		asm_code.add("@THIS\nD=M\n@SP\nA=M\nM=D\n@SP\nM=M+1\n");//push THIS
		asm_code.add("@THAT\nD=M\n@SP\nA=M\nM=D\n@SP\nM=M+1\n");//push THAT
		int ARG_index = nArgs + 5;
		asm_code.add("@" + ARG_index + "\nD=A\n@SP\nD=M-D\n@ARG\nM=D\n");//reset ARG
		asm_code.add("@SP\nD=M\n@LCL\nM=D\n");//reset LCL
		asm_code.add("@" + functionName + "\n0;JMP\n(" + functionName + "$ret." + ret_index + ")\n");
		ret_index++;
	}
	
	public void writeReturn() {
		asm_code.add("@LCL\nD=M\n@R15\nM=D\n"); //save LCL
		asm_code.add("@5\nD=A\n@R15\nA=M-D\nD=M\n@R14\nM=D\n"); //save retAddr, when nArgs=0, retAddr will be covered by the argument!!!
		asm_code.add("@SP\nA=M-1\nD=M\n@ARG\nA=M\nM=D\n"); //return one argument
		asm_code.add("@ARG\nD=M\n@SP\nM=D+1\n"); //SP=ARG+1
		asm_code.add("@R15\nA=M-1\nD=M\n@THAT\nM=D\n"); //return THAT
		asm_code.add("@2\nD=A\n@R15\nA=M-D\nD=M\n@THIS\nM=D\n"); //return THIS
		asm_code.add("@3\nD=A\n@R15\nA=M-D\nD=M\n@ARG\nM=D\n"); //return ARG
		asm_code.add("@4\nD=A\n@R15\nA=M-D\nD=M\n@LCL\nM=D\n"); //return LCL
		asm_code.add("@R14\nA=M\n0;JMP\n"); //return to retAddr
	}
	
	public void save_file() throws IOException {
		try {
			FileWriter fw = new FileWriter(file);
			BufferedWriter bw = new BufferedWriter(fw);
			for (String s : asm_code) {
				bw.write(s);
			}
			bw.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public void get_filename(String rfilename) {
		rFileName = rfilename.substring(0, rfilename.length() - 2);
	}
	
//	public static void main(String[] args) throws IOException {
//		File file = new File("D:\\Synspace\\BaiduSyncdisk\\Nand2Tetris\\07\\BasicTest.txt");
//		CodeWriter codewriter = new CodeWriter(file);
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
