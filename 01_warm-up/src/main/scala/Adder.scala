// ADS I Class Project
// Chisel Introduction
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 18/10/2022 by Tobias Jauch (@tojauch)

package adder

import chisel3._
import chisel3.util._


/** 
  * Half Adder Class 
  * 
  * Your task is to implement a basic half adder as presented in the lecture.
  * Each signal should only be one bit wide (inputs and outputs).
  * There should be no delay between input and output signals, we want to have
  * a combinational behaviour of the component.
  */
class HalfAdder extends Module{
  
  val io = IO(new Bundle {
    /* 
     * TODO: Define IO ports of a half adder as presented in the lecture
     */
     val a = Input(UInt (1.W))        //unsigned integer with 1 bit width
     val b = Input(UInt (1.W))
     val s = Output(UInt (1.W))
     val co = Output(UInt (1.W))
     
    })

  /* 
   * TODO: Describe output behaviour based on the input values
   */
  
  io.s := io.a ^ io.b //sum is the XOR of a and b
  io.co := io.a & io.b //carry out is the AND of a and b

}

/** 
  * Full Adder Class 
  * 
  * Your task is to implement a basic full adder. The component's behaviour should 
  * match the characteristics presented in the lecture. In addition, you are only allowed 
  * to use two half adders (use the class that you already implemented) and basic logic 
  * operators (AND, OR, ...).
  * Each signal should only be one bit wide (inputs and outputs).
  * There should be no delay between input and output signals, we want to have
  * a combinational behaviour of the component.
  */
class FullAdder extends Module{

  val io = IO(new Bundle {
    /* 
     * TODO: Define IO ports of a half adder as presented in the lecture
     */
    val a = Input(UInt (1.W)) 
    val b = Input(UInt (1.W))
    val ci = Input(UInt (1.W))
    val s = Output(UInt (1.W))
    val co = Output(UInt (1.W)) 
    })

  /* 
   * TODO: Instanciate the two half adders you want to use based on your HalfAdder class
   */
  val halfAdder1 = Module(new HalfAdder())
  val halfAdder2 = Module(new HalfAdder())

  //input mapping to the half adders
  halfAdder1.io.a := io.a
  halfAdder1.io.b := io.b

  halfAdder2.io.a := halfAdder1.io.s
  halfAdder2.io.b := io.ci

  //output mapping from the half adders to the full adder
  io.s := halfAdder2.io.s
  io.co := halfAdder1.io.co | halfAdder2.io.co  //carry from either is the output carry



  /* 
   * TODO: Describe output behaviour based on the input values and the internal signals
   */

}

/** 
  * 4-bit Adder class 
  * 
  * Your task is to implement a 4-bit ripple-carry-adder. The component's behaviour should 
  * match the characteristics presented in the lecture.  Remember: An n-bit adder can be 
  * build using one half adder and n-1 full adders.
  * The inputs and the result should all be 4-bit wide, the carry-out only needs one bit.
  * There should be no delay between input and output signals, we want to have
  * a combinational behaviour of the component.
  */
class FourBitAdder extends Module{

  val io = IO(new Bundle {
    /* 
     * TODO: Define IO ports of a 4-bit ripple-carry-adder as presented in the lecture
     */
    val a = Input(UInt (4.W))
    val b = Input(UInt (4.W))
    val s = Output(UInt (4.W))
    val co = Output(UInt (1.W))
    })

  /* 
   * TODO: Instanciate the full adders and one half adderbased on the previously defined classes
   */
  // val halfAdder = Module(new HalfAdder())
  // val fullAdder1 = Module(new FullAdder())
  // val fullAdder2 = Module(new FullAdder())
  // val fullAdder3 = Module(new FullAdder())


  // halfAdder.io.a := io.a(0) //least significant bit
  // halfAdder.io.b := io.b(0)
  // fullAdder1.io.b := io.b(1)
  // fullAdder1.io.a := io.a(1)
  // fullAdder1.io.ci := halfAdder.io.co
  // fullAdder2.io.b := io.b(2)
  // fullAdder2.io.a := io.a(2)
  // fullAdder2.io.ci := fullAdder1.io.co
  // fullAdder3.io.b := io.b(3)
  // fullAdder3.io.a := io.a(3)
  // fullAdder3.io.ci := fullAdder2.io.co

  // /* 
  //  * TODO: Describe output behaviour based on the input values and the internal 
  //  */

  
  // // io.s(0) := halfAdder.io.s
  // // io.s(1) := fullAdder1.io.s
  // // io.s(2) := fullAdder2.io.s
  // // io.s(3) := fullAdder3.io.s  

  // io.s := Cat(fullAdder3.io.s, fullAdder2.io.s, fullAdder1.io.s, halfAdder.io.s)  
  // io.co := fullAdder3.io.co



val halfAdder  = Module(new HalfAdder)
val fullAdder  = Seq.fill(3)(Module(new FullAdder))

halfAdder.io.a := io.a(0)
halfAdder.io.b := io.b(0)

var carry = halfAdder.io.co
for (i <- 0 until 3) {
  fullAdder(i).io.a  := io.a(i + 1)
  fullAdder(i).io.b  := io.b(i + 1)
  fullAdder(i).io.ci := carry
  carry = fullAdder(i).io.co
}

io.s  := Cat(fullAdder(2).io.s, fullAdder(1).io.s, fullAdder(0).io.s, halfAdder.io.s)
io.co := carry


}
