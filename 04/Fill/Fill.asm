// This file is part of www.nand2tetris.org
// and the book "The Elements of Computing Systems"
// by Nisan and Schocken, MIT Press.
// File name: projects/4/Fill.asm

// Runs an infinite loop that listens to the keyboard input. 
// When a key is pressed (any key), the program blackens the screen,
// i.e. writes "black" in every pixel. When no key is pressed, 
// the screen should be cleared.
   
   @SCREEN 
   D=A 
   @8191
   D=D+A 
   @endaddr
   M=D // compute the end address
   
   (KEYBOARD)
   @SCREEN
   D=A
   @addr
   M=D // addr=16384
       // screen's base address
   @KBD
   D=M
   @WHITE
   D;JEQ // if no key is pressed, then make screen white 
   @BLACK 
   0;JMP // else make screen black 

   (WHITE)
   @addr 
   D=M
   @endaddr
   D=D-M 
   @KEYBOARD
   D;JGT // if addr>=endaddr then goto KEYBOARD

   @addr
   A=M
   M=0 // RAM[addr]=0000000000000000

   @addr
   M=M+1 // addr=addr+1
   @WHITE
   0;JMP // goto WHITE

   (BLACK)
   @addr 
   D=M
   @endaddr
   D=D-M 
   @KEYBOARD
   D;JGT // if addr>=endaddr then goto KEYBOARD

   @addr
   A=M
   M=-1 // RAM[addr]=1111111111111111

   @addr
   M=M+1 // addr=addr+1
   @BLACK
   0;JMP // goto BLACK