package project7;

import java.io.IOException;

public class VMTranslator {
	private static String filename = "SimpleAdd";
	
	public static void main(String[] args) throws IOException{
		Parser parser = new Parser(filename + ".vm");
		CodeWriter cw = new CodeWriter(filename + ".asm");
		while (parser.hasMoreCommands()) {
			parser.advance();
			if (parser.getcommand().equals("pop") || parser.getcommand().equals("push"))
				cw.writePushPop(parser.getcommand(), parser.getarg1(), parser.getarg2());
			else
				cw.writeArithmatic(parser.getcommand());
		}
		cw.save_file();
	}
}
