package project8;

import java.io.IOException;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;

public class VMTranslator {
	private static HashSet<String> arithCmds = new HashSet<>();
	
	static {
		arithCmds.add("add");
		arithCmds.add("sub");
		arithCmds.add("neg");
		arithCmds.add("eq");
		arithCmds.add("gt");
		arithCmds.add("lt");
		arithCmds.add("and");
		arithCmds.add("or");
		arithCmds.add("not");
	}
	
	public static ArrayList<File> getVMFiles(File directory) {
		File[] files = directory.listFiles();
		ArrayList<File> vmfiles = new ArrayList<>();
		if (files != null) {
			for (File file : files) {
				if (file.getName().endsWith(".vm"))
					vmfiles.add(file);
			}
		}
		return vmfiles;
	}
	
	public static void main(String[] args) throws IOException {
		File filePath = new File(args[0]);
		File fileOut;
		ArrayList<File> files = new ArrayList<>();
		if (args.length != 1)
			throw new IllegalArgumentException("Inaccurate usage. Please enter in the following format:java VMTranslator (directory/filename)");
		else if (filePath.isFile() && !(args[0].endsWith(".vm")))
			throw new IllegalArgumentException("Not the correct type. Please enter a .vm file or a directory containing .vm files.");
		else {
			if (filePath.isFile() && args[0].endsWith("vm")) {
				files.add(filePath);
				fileOut = new File(args[0].substring(0, args[0].length() - 3) + ".asm");
			}
			else {
				// filePath is a directory
				files = getVMFiles(filePath);
				fileOut = new File(filePath + ".asm");
			}
		}
		CodeWriter cw = new CodeWriter(fileOut);
		for (File file : files) {
			Parser parser = new Parser(file);
			cw.get_filename(file.getName());
			while (parser.hasMoreCommands()) {
				parser.advance();
				if (parser.getcommand().equals("pop") || parser.getcommand().equals("push"))
					cw.writePushPop(parser.getcommand(), parser.getarg1(), parser.getarg2());
				else if (arithCmds.contains(parser.getcommand()))
					cw.writeArithmatic(parser.getcommand());
				else if (parser.getcommand().equals("label"))
					cw.writeLabel(parser.getarg1());
				else if (parser.getcommand().equals("goto"))
					cw.writeGoto(parser.getarg1());
				else if (parser.getcommand().equals("if-goto"))
					cw.writeIf(parser.getarg1());
				else if (parser.getcommand().equals("function"))
					cw.writeFunction(parser.getarg1(), parser.getarg2());
				else if (parser.getcommand().equals("call"))
					cw.writeCall(parser.getarg1(), parser.getarg2());
				else if (parser.getcommand().equals("return"))
					cw.writeReturn();
			}
		}
		cw.save_file();
	}
}
