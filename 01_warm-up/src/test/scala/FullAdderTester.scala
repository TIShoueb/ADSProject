// ADS I Class Project
// Chisel Introduction
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 18/10/2022 by Tobias Jauch (@tojauch)

package adder

import chisel3._
import chiseltest._
import org.scalatest.flatspec.AnyFlatSpec


/** 
  * Full adder tester
  * Use the truth table from the exercise sheet to test all possible input combinations and the corresponding results exhaustively
  */
class FullAdderTester extends AnyFlatSpec with ChiselScalatestTester {

  "FullAdder" should "work" in {
    test(new FullAdder).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>

          /*dut.io.a.poke(...)
           *dut.io.b.poke(...)
           *dut.io.ci.poke(...)
           *dut.io.s.expect(...)
           *dut.io.co.expect(...)
           *...
           *TODO: Insert your test cases
           */
          for (a <- 0 to 1; b <- 0 to 1; ci <- 0 to 1) {    // a b ci all 1 bit, so 0,1 is the possible range
              dut.io.a.poke(a.U)
              dut.io.b.poke(b.U)
              dut.io.ci.poke(ci.U)
              dut.io.s.expect((a ^ b ^ ci).U) // sum is XOR of a, b and carry in
              dut.io.co.expect(((a & b) | (b & ci) | (a & ci)).U) // carry out is OR of all AND combinations
            }

        }
    } 
}

